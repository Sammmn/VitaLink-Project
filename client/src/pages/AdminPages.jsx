import { useEffect, useState } from 'react'
import { useApp } from '../AppContext'
import {
  cadastrarEspecialidade,
  cadastrarMedico,
  listarEspecialidades,
  listarHistoricoConsultas,
  listarTodosMedicos,
  atualizarPaciente,
  cadastrarPaciente,
  listarTodosPacientes,
  removerPaciente,
} from '../services/clinicService'
import { Card, Btn, Badge, Avatar, Input, Modal, StatCard, PageHeader, Tabs, Table, EmptyState } from '../components/ui'
import { useToast } from '../components/useToast'
import { Users, Calendar, Plus, Search, CheckCircle, AlertCircle, Download, Stethoscope, Pencil, Trash2 } from 'lucide-react'
import {
  BarChart,
  Bar,
  PieChart,
  Pie,
  Cell,
  XAxis,
  YAxis,
  CartesianGrid,
  Tooltip,
  ResponsiveContainer,
} from 'recharts'

const statusBadge = {
  active: 'success',
  inactive: 'neutral',
  pending: 'warning',
  new: 'info',
  completed: 'success',
  scheduled: 'primary',
  cancelled: 'danger',
}

const statusLabel = {
  active: 'Ativo',
  inactive: 'Inativo',
  pending: 'Pendente',
  new: 'Novo',
  completed: 'Realizado',
  scheduled: 'Agendado',
  cancelled: 'Cancelado',
}

// ── Admin Dashboard ───────────────────────────────────────────────────────────
export function AdminDashboard() {
  const { user } = useApp()
  const [doctors, setDoctors] = useState([])
  const [specialties, setSpecialties] = useState([])
  const [consultations, setConsultations] = useState([])
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    let active = true
    Promise.allSettled([listarTodosMedicos(), listarEspecialidades(), listarHistoricoConsultas()])
      .then(([docsRes, specsRes, consRes]) => {
        if (!active) return
        if (docsRes.status === 'fulfilled') setDoctors(docsRes.value)
        if (specsRes.status === 'fulfilled') setSpecialties(specsRes.value)
        if (consRes.status === 'fulfilled') setConsultations(consRes.value)
      })
      .finally(() => {
        if (active) setLoading(false)
      })
    return () => {
      active = false
    }
  }, [])

  const todayISO = new Date().toISOString().split('T')[0]
  const todayCount = consultations.filter((c) => c.dateISO === todayISO && c.status !== 'cancelled').length
  const scheduledCount = consultations.filter((c) => c.status === 'scheduled').length

  const specialtyChartData = specialties
    .filter((s) => s.count > 0)
    .map((s) => ({
      name: s.name,
      value: s.count,
      color: s.color,
    }))

  const statusChartData = [
    { name: 'Agendadas', total: consultations.filter((c) => c.status === 'scheduled').length },
    { name: 'Realizadas', total: consultations.filter((c) => c.status === 'completed').length },
    { name: 'Canceladas', total: consultations.filter((c) => c.status === 'cancelled').length },
  ]

  return (
    <div className="max-w-5xl mx-auto">
      <PageHeader title="Painel Administrativo" subtitle={`Olá, ${user.name} — visão geral da clínica`} />

      {/* Stats */}
      <div className="grid grid-cols-2 lg:grid-cols-4 gap-4 mb-6">
        <StatCard label="Médicos Ativos" value={doctors.length} icon={<Stethoscope size={20} />} color="accent" />
        <StatCard label="Especialidades" value={specialties.length} icon={<Users size={20} />} color="primary" />
        <StatCard label="Consultas Hoje" value={todayCount} icon={<Calendar size={20} />} color="success" />
        <StatCard
          label="Agendamentos Ativos"
          value={scheduledCount}
          icon={<AlertCircle size={20} />}
          color="warning"
        />
      </div>

      {/* Charts */}
      <div className="grid lg:grid-cols-3 gap-6 mb-6">
        <Card className="p-5 lg:col-span-2">
          <h3 className="font-semibold text-gray-900 mb-5" style={{ fontFamily: 'Plus Jakarta Sans, sans-serif' }}>
            Consultas por Status
          </h3>
          <ResponsiveContainer width="100%" height={200}>
            <BarChart data={statusChartData} margin={{ top: 0, right: 0, left: -20, bottom: 0 }}>
              <CartesianGrid strokeDasharray="3 3" stroke="#f0f0f0" vertical={false} />
              <XAxis dataKey="name" tick={{ fontSize: 12, fill: '#9ca3af' }} axisLine={false} tickLine={false} />
              <YAxis allowDecimals={false} tick={{ fontSize: 12, fill: '#9ca3af' }} axisLine={false} tickLine={false} />
              <Tooltip contentStyle={{ fontSize: 12, borderRadius: 8, border: '1px solid #e5e7eb' }} />
              <Bar dataKey="total" fill="#1a3a6b" radius={[6, 6, 0, 0]} name="Consultas" />
            </BarChart>
          </ResponsiveContainer>
        </Card>

        <Card className="p-5">
          <h3 className="font-semibold text-gray-900 mb-5" style={{ fontFamily: 'Plus Jakarta Sans, sans-serif' }}>
            Médicos por Especialidade
          </h3>
          {specialtyChartData.length === 0 ? (
            <p className="text-xs text-gray-400 py-12 text-center">Nenhum médico vinculado a especialidades.</p>
          ) : (
            <>
              <ResponsiveContainer width="100%" height={160}>
                <PieChart>
                  <Pie
                    data={specialtyChartData}
                    cx="50%"
                    cy="50%"
                    innerRadius={40}
                    outerRadius={70}
                    paddingAngle={3}
                    dataKey="value"
                  >
                    {specialtyChartData.map((entry, i) => (
                      <Cell key={i} fill={entry.color} />
                    ))}
                  </Pie>
                  <Tooltip contentStyle={{ fontSize: 12, borderRadius: 8 }} />
                </PieChart>
              </ResponsiveContainer>
              <div className="space-y-1.5 mt-2">
                {specialtyChartData.slice(0, 4).map((s) => (
                  <div key={s.name} className="flex items-center justify-between text-xs">
                    <span className="flex items-center gap-1.5">
                      <div className="w-2 h-2 rounded-full" style={{ background: s.color }} />
                      {s.name}
                    </span>
                    <span className="font-medium text-gray-700">{s.value}</span>
                  </div>
                ))}
              </div>
            </>
          )}
        </Card>
      </div>

      {/* Recent consultations */}
      <Card className="p-5">
        <h3 className="font-semibold text-gray-900 mb-4" style={{ fontFamily: 'Plus Jakarta Sans, sans-serif' }}>
          Atendimentos Recentes
        </h3>
        {loading ? (
          <p className="text-sm text-gray-500">Carregando atendimentos...</p>
        ) : consultations.length === 0 ? (
          <p className="text-sm text-gray-400">Nenhuma consulta registrada até o momento.</p>
        ) : (
          <div className="space-y-3">
            {consultations.slice(0, 5).map((c) => (
              <div key={c.id} className="flex items-center gap-3">
                <Avatar name={c.patient} size="sm" />
                <div className="flex-1 min-w-0">
                  <p className="text-sm font-medium text-gray-900 truncate">{c.patient}</p>
                  <p className="text-xs text-gray-400">
                    {c.doctor} · {c.date} às {c.time}
                  </p>
                </div>
                <Badge variant={statusBadge[c.status] || 'primary'}>{statusLabel[c.status] || c.status}</Badge>
              </div>
            ))}
          </div>
        )}
      </Card>
    </div>
  )
}

// ── Admin Doctors ──────────────────────────────────────────────────────────────
export function AdminDoctorsPage() {
  const { show, ToastEl } = useToast()
  const [doctors, setDoctors] = useState([])
  const [specialties, setSpecialties] = useState([])
  const [loading, setLoading] = useState(true)
  const [search, setSearch] = useState('')
  const [selected, setSelected] = useState(null)

  const [showAdd, setShowAdd] = useState(false)
  const [saving, setSaving] = useState(false)
  const emptyForm = {
    name: '',
    cpf: '',
    email: '',
    password: '',
    phone: '',
    crm: '',
    specialtyId: '',
    consultationFee: '',
    bio: '',
  }
  const [newDoc, setNewDoc] = useState(emptyForm)
  const [addError, setAddError] = useState('')

  const [showNewSpecialty, setShowNewSpecialty] = useState(false)
  const [newSpecialtyName, setNewSpecialtyName] = useState('')
  const [savingSpecialty, setSavingSpecialty] = useState(false)

  useEffect(() => {
    let active = true
    Promise.all([listarTodosMedicos(), listarEspecialidades()])
      .then(([docsList, specsList]) => {
        if (!active) return
        setDoctors(docsList)
        setSpecialties(specsList)
      })
      .catch(() => {
        // Mantém lista vazia em caso de falha
      })
      .finally(() => {
        if (active) setLoading(false)
      })
    return () => {
      active = false
    }
  }, [])

  const filtered = doctors.filter(
    (d) =>
      d.name.toLowerCase().includes(search.toLowerCase()) ||
      d.specialty.toLowerCase().includes(search.toLowerCase()) ||
      d.crm.toLowerCase().includes(search.toLowerCase()),
  )

  const addDoctor = async () => {
    if (!newDoc.name.trim() || !/^\S+@\S+\.\S+$/.test(newDoc.email.trim())) {
      setAddError('Informe o nome completo e um e-mail válido.')
      return
    }
    if (newDoc.password.length < 8 || newDoc.password.length > 72) {
      setAddError('A senha deve ter entre 8 e 72 caracteres.')
      return
    }
    if (!newDoc.specialtyId) {
      setAddError('Selecione uma especialidade para o médico.')
      return
    }

    setSaving(true)
    setAddError('')
    try {
      const created = await cadastrarMedico({
        nome: newDoc.name,
        cpf: newDoc.cpf,
        email: newDoc.email,
        senha: newDoc.password,
        telefone: newDoc.phone,
        registroProfissional: newDoc.crm,
        biografia: newDoc.bio,
        valorConsulta: newDoc.consultationFee,
        especialidades: [Number(newDoc.specialtyId)],
      })

      setDoctors((list) => [...list, created])
      setNewDoc(emptyForm)
      setShowAdd(false)
      show('Médico cadastrado com sucesso!', 'success')
    } catch (err) {
      const fieldErrors = err.campos ? Object.values(err.campos).join(' · ') : ''
      setAddError(fieldErrors || err.message || 'Erro ao cadastrar médico.')
    } finally {
      setSaving(false)
    }
  }

  const setNew = (k) => (e) => {
    setNewDoc((f) => ({ ...f, [k]: e.target.value }))
    setAddError('')
  }

  const addSpecialty = async () => {
    if (!newSpecialtyName.trim()) return

    setSavingSpecialty(true)
    try {
      const created = await cadastrarEspecialidade(newSpecialtyName)
      setSpecialties((list) => [...list, created])
      setNewDoc((f) => ({ ...f, specialtyId: String(created.id) }))
      setNewSpecialtyName('')
      setShowNewSpecialty(false)
      show('Especialidade cadastrada com sucesso!', 'success')
    } catch (err) {
      show(err.message || 'Erro ao cadastrar especialidade.', 'error')
    } finally {
      setSavingSpecialty(false)
    }
  }

  return (
    <div className="max-w-5xl mx-auto">
      {ToastEl}
      <PageHeader
        title="Gestão de Médicos"
        subtitle={`${doctors.length} médicos cadastrados`}
        actions={
          <Btn variant="accent" icon={<Plus size={16} />} onClick={() => setShowAdd(true)}>
            Novo Médico
          </Btn>
        }
      />
      <div className="mb-5">
        <Input
          placeholder="Buscar médico, CRM ou especialidade..."
          value={search}
          onChange={(e) => setSearch(e.target.value)}
          prefix={<Search size={16} />}
        />
      </div>

      {loading ? (
        <p className="text-sm text-gray-500">Carregando médicos...</p>
      ) : filtered.length === 0 ? (
        <EmptyState
          icon={<Stethoscope size={32} />}
          title="Nenhum médico encontrado"
          description="Cadastre médicos clicando em Novo Médico."
        />
      ) : (
        <Card>
          <Table
            cols={[
              {
                key: 'name',
                label: 'Médico',
                render: (r) => (
                  <div className="flex items-center gap-3">
                    <Avatar name={r.name} size="sm" />
                    <div>
                      <p className="font-medium text-gray-900">{r.name}</p>
                      <p className="text-xs text-gray-400">{r.crm}</p>
                    </div>
                  </div>
                ),
              },
              { key: 'specialty', label: 'Especialidade' },
              {
                key: 'consultationFee',
                label: 'Valor Consulta',
                render: (r) =>
                  r.consultationFee != null
                    ? `R$ ${Number(r.consultationFee).toFixed(2).replace('.', ',')}`
                    : '—',
              },
              {
                key: 'status',
                label: 'Status',
                render: (r) => <Badge variant={statusBadge[r.status]}>{statusLabel[r.status]}</Badge>,
              },
            ]}
            data={filtered}
            onRowClick={(r) => setSelected(r)}
          />
        </Card>
      )}

      {/* Modal Detalhes */}
      <Modal open={!!selected} onClose={() => setSelected(null)} title="Detalhes do Médico" size="md">
        {selected && (
          <div className="space-y-4">
            <div className="flex items-center gap-3 pb-4 border-b border-gray-100">
              <Avatar name={selected.name} size="lg" />
              <div className="flex-1">
                <p className="font-bold text-gray-900">{selected.name}</p>
                <p className="text-gray-500 text-sm">{selected.specialties.join(', ') || selected.specialty}</p>
              </div>
              <Badge variant={statusBadge[selected.status]}>{statusLabel[selected.status]}</Badge>
            </div>
            {[
              ['CRM', selected.crm],
              ['E-mail', selected.email || '—'],
              ['Telefone', selected.phone || '—'],
              ['Localização', selected.location || '—'],
              [
                'Valor da consulta',
                selected.consultationFee != null
                  ? `R$ ${Number(selected.consultationFee).toFixed(2).replace('.', ',')}`
                  : 'Não informado',
              ],
            ].map(([label, val]) => (
              <div key={label} className="flex justify-between text-sm">
                <span className="text-gray-500">{label}</span>
                <span className="font-medium text-gray-900">{val}</span>
              </div>
            ))}
            {selected.bio && <p className="text-xs text-gray-600 bg-gray-50 p-3 rounded-xl">{selected.bio}</p>}
          </div>
        )}
      </Modal>

      {/* Modal Cadastro */}
      <Modal
        open={showAdd}
        onClose={() => {
          setShowAdd(false)
          setAddError('')
        }}
        title="Cadastrar Novo Médico"
        size="md"
      >
        <div className="space-y-4">
          {addError && (
            <div className="px-4 py-3 bg-danger-light text-danger rounded-lg text-sm font-medium">{addError}</div>
          )}

          <div className="grid grid-cols-2 gap-4">
            <Input
              label="Nome completo *"
              placeholder="Dr. Nome Sobrenome"
              value={newDoc.name}
              onChange={setNew('name')}
            />
            <Input label="CRM" placeholder="CRM-BA 00000" value={newDoc.crm} onChange={setNew('crm')} />
            <Input
              label="E-mail *"
              type="email"
              placeholder="medico@email.com"
              value={newDoc.email}
              onChange={setNew('email')}
            />
            <Input
              label="Senha de acesso *"
              type="password"
              placeholder="Mínimo 8 caracteres"
              value={newDoc.password}
              onChange={setNew('password')}
            />
            <Input label="Telefone" placeholder="(71) 99999-9999" value={newDoc.phone} onChange={setNew('phone')} />
            <Input label="CPF" placeholder="000.000.000-00" value={newDoc.cpf} onChange={setNew('cpf')} />

            <div className="col-span-2">
              <label className="text-xs font-semibold text-gray-600 block mb-1.5">Especialidade *</label>
              <select
                value={newDoc.specialtyId}
                onChange={setNew('specialtyId')}
                className="w-full border border-gray-300 rounded-xl px-3 py-2.5 text-sm bg-white text-gray-900 outline-none focus:ring-2 focus:ring-primary/30 focus:border-primary"
              >
                <option value="">Selecione...</option>
                {specialties.map((s) => (
                  <option key={s.id} value={s.id}>
                    {s.name}
                  </option>
                ))}
              </select>

              {showNewSpecialty ? (
                <div className="flex items-center gap-2 mt-2">
                  <input
                    autoFocus
                    placeholder="Nome da nova especialidade"
                    value={newSpecialtyName}
                    onChange={(e) => setNewSpecialtyName(e.target.value)}
                    className="flex-1 border border-gray-300 rounded-xl px-3 py-2 text-sm text-gray-900 outline-none focus:ring-2 focus:ring-primary/30 focus:border-primary"
                  />
                  <Btn size="sm" variant="accent" loading={savingSpecialty} onClick={addSpecialty}>
                    Adicionar
                  </Btn>
                  <Btn
                    size="sm"
                    variant="outline"
                    onClick={() => {
                      setShowNewSpecialty(false)
                      setNewSpecialtyName('')
                    }}
                  >
                    Cancelar
                  </Btn>
                </div>
              ) : (
                <button
                  type="button"
                  onClick={() => setShowNewSpecialty(true)}
                  className="mt-1.5 text-xs font-semibold text-primary hover:underline"
                >
                  + Nova especialidade
                </button>
              )}
            </div>

            <Input
              label="Valor da consulta (R$)"
              type="number"
              step="0.01"
              min="0.01"
              placeholder="150.00"
              value={newDoc.consultationFee}
              onChange={setNew('consultationFee')}
            />
          </div>

          <div>
            <label className="text-xs font-semibold text-gray-600 block mb-1.5">Biografia</label>
            <textarea
              value={newDoc.bio}
              onChange={setNew('bio')}
              placeholder="Formação acadêmica e experiência clínica..."
              rows={2}
              className="w-full border border-gray-300 rounded-xl px-3 py-2 text-sm text-gray-900 resize-none outline-none focus:ring-2 focus:ring-primary/30 focus:border-primary"
            />
          </div>

          <Btn
            variant="accent"
            className="w-full justify-center"
            icon={<CheckCircle size={16} />}
            loading={saving}
            onClick={addDoctor}
          >
            Cadastrar Médico
          </Btn>
        </div>
      </Modal>
    </div>
  )
}

// ── Admin Patients ─────────────────────────────────────────────────────────────
export function AdminPatientsPage() {
  const { show, ToastEl } = useToast()
  const [patients, setPatients] = useState([])
  const [loading, setLoading] = useState(true)
  const [search, setSearch] = useState('')
  const [selected, setSelected] = useState(null)

  const emptyForm = { name: '', cpf: '', email: '', password: '', phone: '' }
  const [showAdd, setShowAdd] = useState(false)
  const [newPatient, setNewPatient] = useState(emptyForm)
  const [addError, setAddError] = useState('')
  const [saving, setSaving] = useState(false)

  const [editingPatient, setEditingPatient] = useState(null)
  const [editForm, setEditForm] = useState(emptyForm)
  const [editError, setEditError] = useState('')
  const [updating, setUpdating] = useState(false)
  const [deletingId, setDeletingId] = useState(null)

  useEffect(() => {
    let active = true
    listarTodosPacientes()
        .then((list) => {
          if (active) setPatients(list)
        })
        .catch((err) => {
          if (active) show(err.message || 'Erro ao carregar pacientes.', 'error')
        })
        .finally(() => {
          if (active) setLoading(false)
        })
    return () => {
      active = false
    }
  }, [])

  const filtered = patients.filter((p) => {
    const q = search.toLowerCase()
    return (
        p.name.toLowerCase().includes(q) ||
        p.email.toLowerCase().includes(q) ||
        (p.cpf && p.cpf.toLowerCase().includes(q))
    )
  })

  const setNew = (k) => (e) => {
    setNewPatient((f) => ({ ...f, [k]: e.target.value }))
    setAddError('')
  }

  const handleCreate = async () => {
    if (!newPatient.name.trim() || !/^\S+@\S+\.\S+$/.test(newPatient.email.trim())) {
      setAddError('Informe o nome completo e um e-mail válido.')
      return
    }
    if (newPatient.password.length < 8 || newPatient.password.length > 72) {
      setAddError('A senha deve ter entre 8 e 72 caracteres.')
      return
    }

    setSaving(true)
    setAddError('')
    try {
      const created = await cadastrarPaciente({
        nome: newPatient.name,
        cpf: newPatient.cpf,
        email: newPatient.email,
        senha: newPatient.password,
        telefone: newPatient.phone,
      })
      setPatients((list) => [...list, created].sort((a, b) => a.name.localeCompare(b.name)))
      setNewPatient(emptyForm)
      setShowAdd(false)
      show('Paciente cadastrado com sucesso!', 'success')
    } catch (err) {
      const fieldErrors = err.campos ? Object.values(err.campos).join(' · ') : ''
      setAddError(fieldErrors || err.message || 'Erro ao cadastrar paciente.')
    } finally {
      setSaving(false)
    }
  }

  const openEdit = (patient, e) => {
    if (e) e.stopPropagation()
    setEditingPatient(patient)
    setEditForm({
      name: patient.name || '',
      cpf: patient.cpf || '',
      email: patient.email || '',
      password: '',
      phone: patient.phone || '',
    })
    setEditError('')
  }

  const setEdit = (k) => (e) => {
    setEditForm((f) => ({ ...f, [k]: e.target.value }))
    setEditError('')
  }

  const handleUpdate = async () => {
    if (!editForm.name.trim() || !/^\S+@\S+\.\S+$/.test(editForm.email.trim())) {
      setEditError('Informe o nome completo e um e-mail válido.')
      return
    }
    if (editForm.password && (editForm.password.length < 8 || editForm.password.length > 72)) {
      setEditError('A nova senha deve ter entre 8 e 72 caracteres.')
      return
    }

    setUpdating(true)
    setEditError('')
    try {
      const updated = await atualizarPaciente(editingPatient.id, {
        nome: editForm.name,
        cpf: editForm.cpf,
        email: editForm.email,
        telefone: editForm.phone,
        senha: editForm.password,
      })
      setPatients((list) =>
          list.map((p) => (p.id === updated.id ? updated : p)).sort((a, b) => a.name.localeCompare(b.name)),
      )
      setEditingPatient(null)
      show('Paciente atualizado com sucesso!', 'success')
    } catch (err) {
      const fieldErrors = err.campos ? Object.values(err.campos).join(' · ') : ''
      setEditError(fieldErrors || err.message || 'Erro ao atualizar paciente.')
    } finally {
      setUpdating(false)
    }
  }

  const handleDelete = async (patient, e) => {
    if (e) e.stopPropagation()
    if (!window.confirm(`Deseja realmente remover o paciente "${patient.name}"?`)) return

    setDeletingId(patient.id)
    try {
      await removerPaciente(patient.id)
      setPatients((list) => list.filter((p) => p.id !== patient.id))
      if (selected?.id === patient.id) setSelected(null)
      show('Paciente removido com sucesso!', 'success')
    } catch (err) {
      show(err.message || 'Não foi possível remover o paciente.', 'error')
    } finally {
      setDeletingId(null)
    }
  }

  return (
      <div className="max-w-5xl mx-auto">
        {ToastEl}
        <PageHeader
            title="Gestão de Pacientes"
            subtitle={`${patients.length} pacientes cadastrados`}
            actions={
              <Btn variant="accent" icon={<Plus size={16} />} onClick={() => setShowAdd(true)}>
                Novo Paciente
              </Btn>
            }
        />

        <div className="mb-5">
          <Input
              placeholder="Buscar paciente por nome, e-mail ou CPF..."
              value={search}
              onChange={(e) => setSearch(e.target.value)}
              prefix={<Search size={16} />}
          />
        </div>

        {loading ? (
            <p className="text-sm text-gray-500">Carregando pacientes...</p>
        ) : filtered.length === 0 ? (
            <EmptyState
                icon={<Users size={32} />}
                title="Nenhum paciente encontrado"
                description="Cadastre pacientes clicando em Novo Paciente ou ajuste o filtro de busca."
            />
        ) : (
            <Card>
              <Table
                  cols={[
                    {
                      key: 'name',
                      label: 'Paciente',
                      render: (r) => (
                          <div className="flex items-center gap-3">
                            <Avatar name={r.name} size="sm" />
                            <div>
                              <p className="font-medium text-gray-900">{r.name}</p>
                              <p className="text-xs text-gray-400">{r.email}</p>
                            </div>
                          </div>
                      ),
                    },
                    { key: 'cpf', label: 'CPF', render: (r) => r.cpf || '—' },
                    { key: 'phone', label: 'Telefone', render: (r) => r.phone || '—' },
                    {
                      key: 'status',
                      label: 'Status',
                      render: (r) => <Badge variant={statusBadge[r.status]}>{statusLabel[r.status]}</Badge>,
                    },
                    {
                      key: 'actions',
                      label: 'Ações',
                      render: (r) => (
                          <div className="flex items-center gap-2">
                            <Btn size="sm" variant="outline" icon={<Pencil size={14} />} onClick={(e) => openEdit(r, e)}>
                              Editar
                            </Btn>
                            <Btn
                                size="sm"
                                variant="outline"
                                icon={<Trash2 size={14} />}
                                loading={deletingId === r.id}
                                onClick={(e) => handleDelete(r, e)}
                            >
                              Excluir
                            </Btn>
                          </div>
                      ),
                    },
                  ]}
                  data={filtered}
                  onRowClick={(r) => setSelected(r)}
              />
            </Card>
        )}

        {/* Modal Detalhes */}
        <Modal open={!!selected} onClose={() => setSelected(null)} title="Detalhes do Paciente" size="md">
          {selected && (
              <div className="space-y-4">
                <div className="flex items-center gap-3 pb-4 border-b border-gray-100">
                  <Avatar name={selected.name} size="lg" />
                  <div className="flex-1">
                    <p className="font-bold text-gray-900">{selected.name}</p>
                    <p className="text-gray-500 text-sm">{selected.email}</p>
                  </div>
                  <Badge variant={statusBadge[selected.status]}>{statusLabel[selected.status]}</Badge>
                </div>
                {[
                  ['ID', `#${selected.id}`],
                  ['CPF', selected.cpf || 'Não informado'],
                  ['Telefone', selected.phone || 'Não informado'],
                ].map(([label, val]) => (
                    <div key={label} className="flex justify-between text-sm">
                      <span className="text-gray-500">{label}</span>
                      <span className="font-medium text-gray-900">{val}</span>
                    </div>
                ))}
              </div>
          )}
        </Modal>

        {/* Modal Cadastro */}
        <Modal
            open={showAdd}
            onClose={() => {
              setShowAdd(false)
              setAddError('')
            }}
            title="Cadastrar Novo Paciente"
            size="md"
        >
          <div className="space-y-4">
            {addError && (
                <div className="px-4 py-3 bg-danger-light text-danger rounded-lg text-sm font-medium">{addError}</div>
            )}
            <div className="grid grid-cols-2 gap-4">
              <Input
                  label="Nome completo *"
                  placeholder="Nome do paciente"
                  value={newPatient.name}
                  onChange={setNew('name')}
              />
              <Input label="CPF" placeholder="000.000.000-00" value={newPatient.cpf} onChange={setNew('cpf')} />
              <Input
                  label="E-mail *"
                  type="email"
                  placeholder="paciente@email.com"
                  value={newPatient.email}
                  onChange={setNew('email')}
              />
              <Input
                  label="Senha de acesso *"
                  type="password"
                  placeholder="Mínimo 8 caracteres"
                  value={newPatient.password}
                  onChange={setNew('password')}
              />
              <Input
                  label="Telefone"
                  placeholder="(71) 99999-9999"
                  value={newPatient.phone}
                  onChange={setNew('phone')}
              />
            </div>
            <Btn
                variant="accent"
                className="w-full justify-center"
                icon={<CheckCircle size={16} />}
                loading={saving}
                onClick={handleCreate}
            >
              Cadastrar Paciente
            </Btn>
          </div>
        </Modal>

        {/* Modal Edição */}
        <Modal
            open={!!editingPatient}
            onClose={() => {
              setEditingPatient(null)
              setEditError('')
            }}
            title="Editar Paciente"
            size="md"
        >
          <div className="space-y-4">
            {editError && (
                <div className="px-4 py-3 bg-danger-light text-danger rounded-lg text-sm font-medium">{editError}</div>
            )}
            <div className="grid grid-cols-2 gap-4">
              <Input label="Nome completo *" value={editForm.name} onChange={setEdit('name')} />
              <Input label="CPF" placeholder="000.000.000-00" value={editForm.cpf} onChange={setEdit('cpf')} />
              <Input label="E-mail *" type="email" value={editForm.email} onChange={setEdit('email')} />
              <Input label="Telefone" placeholder="(71) 99999-9999" value={editForm.phone} onChange={setEdit('phone')} />
              <div className="col-span-2">
                <Input
                    label="Nova senha (opcional)"
                    type="password"
                    placeholder="Deixe em branco para manter a senha atual"
                    value={editForm.password}
                    onChange={setEdit('password')}
                />
              </div>
            </div>
            <Btn
                variant="accent"
                className="w-full justify-center"
                icon={<CheckCircle size={16} />}
                loading={updating}
                onClick={handleUpdate}
            >
              Salvar Alterações
            </Btn>
          </div>
        </Modal>
      </div>
  )
}

// ── Admin Consultations ────────────────────────────────────────────────────────
export function AdminConsultationsPage() {
  const [consultations, setConsultations] = useState([])
  const [loading, setLoading] = useState(true)
  const [tab, setTab] = useState('all')
  const [search, setSearch] = useState('')

  useEffect(() => {
    let active = true
    listarHistoricoConsultas()
      .then((list) => {
        if (active) setConsultations(list)
      })
      .catch(() => {
        if (active) setConsultations([])
      })
      .finally(() => {
        if (active) setLoading(false)
      })
    return () => {
      active = false
    }
  }, [])

  const filtered = consultations.filter((c) => {
    const q = search.toLowerCase()
    return (
      (tab === 'all' || c.status === tab) && (c.patient.toLowerCase().includes(q) || c.doctor.toLowerCase().includes(q))
    )
  })

  return (
    <div className="max-w-5xl mx-auto">
      <PageHeader title="Gestão de Consultas" subtitle="Visão geral dos agendamentos da clínica" />
      <div className="flex flex-col sm:flex-row gap-3 mb-5">
        <Input
          placeholder="Buscar paciente ou médico..."
          value={search}
          onChange={(e) => setSearch(e.target.value)}
          prefix={<Search size={16} />}
          className="flex-1"
        />
        <Tabs
          tabs={[
            { key: 'all', label: 'Todos', count: consultations.length },
            { key: 'scheduled', label: 'Agendados' },
            { key: 'completed', label: 'Realizados' },
            { key: 'cancelled', label: 'Cancelados' },
          ]}
          active={tab}
          onChange={setTab}
        />
      </div>

      {loading ? (
        <p className="text-sm text-gray-500">Carregando consultas...</p>
      ) : filtered.length === 0 ? (
        <EmptyState
          icon={<Calendar size={32} />}
          title="Nenhuma consulta encontrada"
          description="Não existem consultas registradas para o filtro selecionado."
        />
      ) : (
        <Card>
          <Table
            cols={[
              {
                key: 'patient',
                label: 'Paciente',
                render: (r) => (
                  <div className="flex items-center gap-2">
                    <Avatar name={r.patient} size="sm" />
                    <span className="font-medium text-gray-900">{r.patient}</span>
                  </div>
                ),
              },
              { key: 'doctor', label: 'Médico', render: (r) => <span className="text-gray-700">{r.doctor}</span> },
              {
                key: 'date',
                label: 'Data / Hora',
                render: (r) => (
                  <span className="text-gray-700">
                    {r.date} · {r.time}
                  </span>
                ),
              },
              {
                key: 'status',
                label: 'Status',
                render: (r) => <Badge variant={statusBadge[r.status] || 'primary'}>{statusLabel[r.status]}</Badge>,
              },
            ]}
            data={filtered}
          />
        </Card>
      )}
    </div>
  )
}

// ── Admin Reports ──────────────────────────────────────────────────────────────
export function AdminReportsPage() {
  const { show, ToastEl } = useToast()
  const [doctors, setDoctors] = useState([])
  const [specialties, setSpecialties] = useState([])

  useEffect(() => {
    let active = true
    Promise.allSettled([listarTodosMedicos(), listarEspecialidades()]).then(([docsRes, specsRes]) => {
      if (!active) return
      if (docsRes.status === 'fulfilled') setDoctors(docsRes.value)
      if (specsRes.status === 'fulfilled') setSpecialties(specsRes.value)
    })
    return () => {
      active = false
    }
  }, [])

  const specialtyChartData = specialties
    .filter((s) => s.count > 0)
    .map((s) => ({
      name: s.name,
      value: s.count,
      color: s.color,
    }))

  return (
    <div className="max-w-5xl mx-auto">
      {ToastEl}
      <PageHeader
        title="Relatórios"
        subtitle="Indicadores cadastrais da clínica"
        actions={
          <Btn
            variant="accent"
            icon={<Download size={16} />}
            onClick={() => show('Exportação de relatório em desenvolvimento.', 'info')}
          >
            Exportar PDF
          </Btn>
        }
      />

      <div className="grid grid-cols-2 gap-4 mb-6">
        <Card className="p-5">
          <p className="text-xs text-gray-500 font-medium mb-1">Total de Médicos</p>
          <p className="text-2xl font-bold text-gray-900" style={{ fontFamily: 'Plus Jakarta Sans, sans-serif' }}>
            {doctors.length}
          </p>
        </Card>
        <Card className="p-5">
          <p className="text-xs text-gray-500 font-medium mb-1">Especialidades Ativas</p>
          <p className="text-2xl font-bold text-gray-900" style={{ fontFamily: 'Plus Jakarta Sans, sans-serif' }}>
            {specialties.length}
          </p>
        </Card>
      </div>

      <Card className="p-5">
        <h3 className="font-semibold text-gray-900 mb-4" style={{ fontFamily: 'Plus Jakarta Sans, sans-serif' }}>
          Distribuição de Médicos por Especialidade
        </h3>
        {specialtyChartData.length === 0 ? (
          <p className="text-sm text-gray-400 py-8 text-center">Sem dados suficientes para exibir o gráfico.</p>
        ) : (
          <div className="flex items-center gap-4">
            <ResponsiveContainer width="50%" height={180}>
              <PieChart>
                <Pie
                  data={specialtyChartData}
                  cx="50%"
                  cy="50%"
                  innerRadius={45}
                  outerRadius={75}
                  paddingAngle={3}
                  dataKey="value"
                >
                  {specialtyChartData.map((entry, i) => (
                    <Cell key={i} fill={entry.color} />
                  ))}
                </Pie>
                <Tooltip contentStyle={{ fontSize: 12, borderRadius: 8 }} />
              </PieChart>
            </ResponsiveContainer>
            <div className="flex-1 space-y-2">
              {specialtyChartData.map((s) => (
                <div key={s.name} className="flex items-center justify-between text-sm">
                  <span className="flex items-center gap-2">
                    <div className="w-3 h-3 rounded-full" style={{ background: s.color }} />
                    {s.name}
                  </span>
                  <span className="font-semibold text-gray-800">{s.value}</span>
                </div>
              ))}
            </div>
          </div>
        )}
      </Card>
    </div>
  )
}

// ── Admin Profile ──────────────────────────────────────────────────────────────
export function AdminProfilePage() {
  const { user, updateUser } = useApp()
  const { show, ToastEl } = useToast()
  const [editing, setEditing] = useState(false)
  const [form, setForm] = useState({ name: user.name, phone: user.phone || '' })

  const save = () => {
    if (!form.name.trim()) {
      show('Informe o nome.', 'error')
      return
    }
    updateUser({ name: form.name.trim(), phone: form.phone.trim() })
    setEditing(false)
    show('Perfil atualizado localmente!', 'success')
  }
  const cancelEdit = () => {
    setForm({ name: user.name, phone: user.phone || '' })
    setEditing(false)
  }

  return (
    <div className="max-w-2xl mx-auto">
      {ToastEl}
      <PageHeader
        title="Perfil Administrativo"
        subtitle="Seus dados e configurações de acesso"
        actions={
          editing ? (
            <div className="flex gap-2">
              <Btn size="sm" variant="outline" onClick={cancelEdit}>
                Cancelar
              </Btn>
              <Btn size="sm" variant="accent" onClick={save}>
                Salvar
              </Btn>
            </div>
          ) : (
            <Btn size="sm" variant="outline" onClick={() => setEditing(true)}>
              Editar
            </Btn>
          )
        }
      />
      <Card className="p-6 mb-4">
        <div className="flex items-center gap-5 mb-5 pb-5 border-b border-gray-100">
          <div
            className="w-20 h-20 rounded-2xl flex items-center justify-center text-white text-2xl font-bold"
            style={{ background: '#d97706' }}
          >
            {user.name
              .split(' ')
              .slice(0, 2)
              .map((n) => n[0])
              .join('')}
          </div>
          <div>
            <h2 className="text-xl font-bold text-gray-900" style={{ fontFamily: 'Plus Jakarta Sans, sans-serif' }}>
              {user.name}
            </h2>
            <p className="text-gray-500">Administrador Geral</p>
            <Badge variant="warning">Administrador</Badge>
          </div>
        </div>
        <div className="grid sm:grid-cols-2 gap-4">
          <Input
            label="Nome completo"
            value={form.name}
            onChange={(e) => setForm((f) => ({ ...f, name: e.target.value }))}
            disabled={!editing}
          />
          <Input label="Cargo" value="Administrador Geral" disabled />
          <Input label="E-mail" value={user.email} disabled />
          <Input
            label="Telefone"
            value={form.phone}
            onChange={(e) => setForm((f) => ({ ...f, phone: e.target.value }))}
            disabled={!editing}
          />
        </div>
      </Card>
    </div>
  )
}