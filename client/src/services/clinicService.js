import { apiFetch } from './api'

const SPECIALTY_STYLES = [
  { match: 'cardio', iconKey: 'heart', color: '#ef4444' },
  { match: 'dermato', iconKey: 'activity', color: '#8b5cf6' },
  { match: 'ortop', iconKey: 'bone', color: '#f59e0b' },
  { match: 'pediat', iconKey: 'baby', color: '#10b981' },
  { match: 'neuro', iconKey: 'brain', color: '#3b82f6' },
  { match: 'oftalmo', iconKey: 'eye', color: '#06b6d4' },
  { match: 'gineco', iconKey: 'stethoscope', color: '#ec4899' },
]

function getSpecialtyVisual(nome = '') {
  const lower = nome.toLowerCase()
  const found = SPECIALTY_STYLES.find((s) => lower.includes(s.match))
  return found || { iconKey: 'stethoscope', color: '#0e9f8e' }
}

function normalizeSpecialty(dto) {
  const visual = getSpecialtyVisual(dto.nome)
  return {
    id: dto.id,
    name: dto.nome,
    count: dto.totalMedicos ?? 0,
    iconKey: visual.iconKey,
    color: visual.color,
  }
}

function normalizeDoctor(dto) {
  const specialties = Array.isArray(dto.especialidades)
    ? dto.especialidades.map((e) => (typeof e === 'string' ? e : e.nome))
    : []
  return {
    id: dto.id,
    name: dto.nome,
    email: dto.email || '',
    phone: dto.telefone || '',
    crm: dto.registroProfissional || 'CRM não informado',
    specialty: specialties[0] || 'Clínica Geral',
    specialties,
    rating: dto.avaliacao ?? 4.8,
    location: dto.localizacao || 'Atendimento Presencial',
    bio: dto.biografia || '',
    consultationFee: dto.valorConsulta ?? null,
    status: 'active',
  }
}

function formatDateBR(dateISO) {
  if (!dateISO) return ''
  const [y, m, d] = dateISO.split('-')
  return `${d}/${m}/${y}`
}

function normalizeAppointment(dto) {
  const [dateISO = '', rawTime = ''] = (dto.inicio || '').split('T')
  const time = rawTime.slice(0, 5)
  const rawStatus = dto.status || 'AGENDADA'

  const statusMap = {
    AGENDADA: 'scheduled',
    REALIZADA: 'completed',
    CANCELADA: 'cancelled',
  }

  return {
    id: dto.id,
    doctorId: dto.profissionalId,
    doctor: dto.profissionalNome || 'Médico',
    patientId: dto.pacienteId,
    patient: dto.pacienteNome || 'Paciente',
    specialty: 'Consulta Médica',
    dateISO,
    date: formatDateBR(dateISO),
    time,
    rawStatus,
    status: statusMap[rawStatus] || 'scheduled',
    diagnosis: dto.diagnostico || '',
    prescription: dto.prescricao || '',
    notes: dto.observacoes || '',
  }
}

export async function listarEspecialidades() {
  const data = await apiFetch('/api/especialidades')
  return Array.isArray(data) ? data.map(normalizeSpecialty) : []
}

export async function cadastrarEspecialidade(nome) {
  const created = await apiFetch('/api/especialidades', {
    method: 'POST',
    body: JSON.stringify({ nome: nome.trim() }),
  })
  return normalizeSpecialty(created)
}

export async function listarTodosMedicos() {
  const data = await apiFetch('/medicos/lista/todos')
  return Array.isArray(data) ? data.map(normalizeDoctor) : []
}

export async function listarMedicosPorEspecialidade(especialidadeId) {
  const data = await apiFetch(`/medicos/lista/especialidade/${especialidadeId}`)
  return Array.isArray(data) ? data.map(normalizeDoctor) : []
}

export async function cadastrarMedico({
  nome,
  cpf,
  email,
  senha,
  telefone,
  registroProfissional,
  biografia,
  valorConsulta,
  especialidades,
}) {
  const created = await apiFetch('/medicos', {
    method: 'POST',
    body: JSON.stringify({
      nome: nome.trim(),
      cpf: cpf?.trim() || null,
      email: email.trim(),
      senha,
      telefone: telefone?.trim() || null,
      registroProfissional: registroProfissional?.trim() || null,
      biografia: biografia?.trim() || null,
      valorConsulta: valorConsulta ? Number(valorConsulta) : null,
      especialidades: Array.isArray(especialidades) ? especialidades.map(Number) : [],
    }),
  })
  return normalizeDoctor(created)
}

export async function buscarHorariosDisponiveis(medicoId, dataISO) {
  const data = await apiFetch(`/api/agendas/medico/${medicoId}/data/${dataISO}`)
  const horarios = Array.isArray(data?.horarios) ? data.horarios : []
  return horarios.map((h) => ({
    id: h.id,
    time: (h.horario || '').slice(0, 5),
    available: Boolean(h.disponivel),
  }))
}

export async function criarHorarioAgenda({ profissionalId, data, horario }) {
  const horarioFormatado = horario.length === 5 ? `${horario}:00` : horario
  return apiFetch('/api/agendas', {
    method: 'POST',
    body: JSON.stringify({
      profissionalId: profissionalId ?? null,
      data,
      horario: horarioFormatado,
    }),
  })
}

export async function atualizarHorarioAgenda(agendaId, { data, horario, disponivel }) {
  const horarioFormatado = horario.length === 5 ? `${horario}:00` : horario
  return apiFetch(`/api/agendas/${agendaId}`, {
    method: 'PUT',
    body: JSON.stringify({
      data,
      horario: horarioFormatado,
      disponivel,
    }),
  })
}

export async function agendarConsulta({ profissionalId, data, horario }) {
  const created = await apiFetch('/consultas', {
    method: 'POST',
    body: JSON.stringify({
      profissionalId,
      data,
      horario,
    }),
  })
  return normalizeAppointment(created)
}

export async function listarHistoricoConsultas() {
  const data = await apiFetch('/consultas/historico')
  return Array.isArray(data) ? data.map(normalizeAppointment) : []
}

export async function obterAgendaProfissional(profissionalId, dataISO) {
  const query = new URLSearchParams({ profissionalId: String(profissionalId) })
  if (dataISO) query.set('data', dataISO)
  const data = await apiFetch(`/consultas/agenda?${query.toString()}`)
  return Array.isArray(data) ? data.map(normalizeAppointment) : []
}

export async function registrarAtendimento(consultaId, profissionalId, { diagnostico, prescricao, observacoes }) {
  const query = new URLSearchParams({ profissionalId: String(profissionalId) })
  const updated = await apiFetch(`/consultas/${consultaId}/realizar?${query.toString()}`, {
    method: 'PATCH',
    body: JSON.stringify({
      diagnostico: diagnostico.trim(),
      prescricao: prescricao?.trim() || null,
      observacoes: observacoes?.trim() || null,
    }),
  })
  return normalizeAppointment(updated)
}

function normalizePatient(dto) {
  return {
    id: dto.id,
    name: dto.nome,
    cpf: dto.cpf || '',
    email: dto.email || '',
    phone: dto.telefone || '',
    status: 'active',
  }
}

export async function listarTodosPacientes() {
  const data = await apiFetch('/pacientes')
  return Array.isArray(data) ? data.map(normalizePatient) : []
}

export async function cadastrarPaciente({ nome, cpf, email, senha, telefone }) {
  const created = await apiFetch('/pacientes', {
    method: 'POST',
    body: JSON.stringify({
      nome: nome.trim(),
      cpf: cpf?.trim() || null,
      email: email.trim(),
      senha,
      telefone: telefone?.trim() || null,
    }),
  })
  return normalizePatient(created)
}

export async function atualizarPaciente(id, { nome, cpf, email, telefone, senha }) {
  const body = {
    nome: nome.trim(),
    cpf: cpf?.trim() || null,
    email: email.trim(),
    telefone: telefone?.trim() || null,
  }
  if (senha && senha.trim()) {
    body.senha = senha
  }
  const updated = await apiFetch(`/pacientes/${id}`, {
    method: 'PUT',
    body: JSON.stringify(body),
  })
  return normalizePatient(updated)
}

export async function removerPaciente(id) {
  await apiFetch(`/pacientes/${id}`, {
    method: 'DELETE',
  })
}

export async function cancelarConsulta(consultaId) {
  const updated = await apiFetch(`/consultas/${consultaId}/cancelar`, {
    method: 'PATCH',
  })
  return normalizeAppointment(updated)
}