import { useEffect, useMemo, useRef, useState } from 'react'
import { useApp } from '../AppContext'
import {
  obterAgendaProfissional,
  registrarAtendimento,
  buscarHorariosDisponiveis,
  criarHorarioAgenda,
  atualizarHorarioAgenda,
} from '../services/clinicService'
import { Card, Btn, Badge, Avatar, Input, Modal, StatCard, EmptyState, PageHeader } from '../components/ui'
import { useToast } from '../components/useToast'
import { Calendar, Clock, ChevronRight, CheckCircle, X, Bell, AlertCircle, Edit3, Save, Plus } from 'lucide-react'

const statusConfig = {
  completed: { label: 'Realizado', badge: 'success', dot: 'bg-success' },
  scheduled: { label: 'Agendado', badge: 'primary', dot: 'bg-primary' },
  cancelled: { label: 'Cancelado', badge: 'danger', dot: 'bg-danger' },
}

function getWeekDays() {
  const now = new Date()
  const dayOfWeek = now.getDay() // 0 = Dom, 1 = Seg ...
  const diffToMonday = dayOfWeek === 0 ? -6 : 1 - dayOfWeek
  const monday = new Date(now)
  monday.setDate(now.getDate() + diffToMonday)

  const names = ['Seg', 'Ter', 'Qua', 'Qui', 'Sex']
  const todayISO = now.toISOString().split('T')[0]

  return names.map((name, idx) => {
    const d = new Date(monday)
    d.setDate(monday.getDate() + idx)
    const iso = d.toISOString().split('T')[0]
    const dayNum = String(d.getDate()).padStart(2, '0')
    return {
      iso,
      label: iso === todayISO ? `${name} ${dayNum} (Hoje)` : `${name} ${dayNum}`,
      isToday: iso === todayISO,
    }
  })
}

// ── Doctor Dashboard ──────────────────────────────────────────────────────────
export function DoctorDashboard() {
  const { navigate, user, setActiveConsultation } = useApp()
  const todayISO = useMemo(() => new Date().toISOString().split('T')[0], [])
  const todayLabel = new Date().toLocaleDateString('pt-BR', { weekday: 'long', day: 'numeric', month: 'long' })

  const [todayAppointments, setTodayAppointments] = useState([])
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    if (!user?.id) return
    let active = true
    obterAgendaProfissional(user.id, todayISO)
      .then((list) => {
        if (active) setTodayAppointments(list.sort((a, b) => a.time.localeCompare(b.time)))
      })
      .catch(() => {
        if (active) setTodayAppointments([])
      })
      .finally(() => {
        if (active) setLoading(false)
      })
    return () => {
      active = false
    }
  }, [user?.id, todayISO])

  const scheduled = todayAppointments.filter((a) => a.status === 'scheduled').length
  const completed = todayAppointments.filter((a) => a.status === 'completed').length
  const nextConsultation = todayAppointments.find((a) => a.status === 'scheduled')

  const openConsultation = (apt) => {
    setActiveConsultation(apt)
    navigate('doctor-consultations')
  }

  return (
    <div className="max-w-4xl mx-auto">
      <PageHeader
        title={`Bom dia, ${user.name.split(' ').slice(0, 2).join(' ')}`}
        subtitle={todayLabel.charAt(0).toUpperCase() + todayLabel.slice(1)}
        actions={
          <Btn
            onClick={() => openConsultation(nextConsultation || null)}
            variant="accent"
            icon={<Edit3 size={16} />}
          >
            Registrar Atendimento
          </Btn>
        }
      />

      {/* Stats */}
      <div className="grid grid-cols-2 lg:grid-cols-3 gap-4 mb-6">
        <StatCard
          label="Consultas Hoje"
          value={todayAppointments.filter((a) => a.status !== 'cancelled').length}
          icon={<Calendar size={20} />}
          color="primary"
        />
        <StatCard label="Realizadas" value={completed} icon={<CheckCircle size={20} />} color="success" />
        <StatCard label="Agendadas" value={scheduled} icon={<Clock size={20} />} color="warning" />
      </div>

      {/* Next patient banner */}
      {nextConsultation && (
        <div
          className="rounded-2xl p-5 mb-6 flex items-center justify-between gap-4"
          style={{ background: 'linear-gradient(135deg, #0e9f8e 0%, #1a3a6b 100%)' }}
        >
          <div className="flex items-center gap-4">
            <div className="w-3 h-3 bg-white rounded-full animate-pulse" />
            <div>
              <p className="text-white/70 text-sm">Próximo atendimento</p>
              <p className="text-white font-bold text-lg" style={{ fontFamily: 'Plus Jakarta Sans, sans-serif' }}>
                {nextConsultation.patient} · {nextConsultation.time}
              </p>
              <p className="text-white/70 text-sm">{nextConsultation.date}</p>
            </div>
          </div>
          <Btn
            onClick={() => openConsultation(nextConsultation)}
            variant="outline"
            size="sm"
            className="border-white/30 text-white hover:bg-white/10 flex-shrink-0"
          >
            Ir ao Registro
          </Btn>
        </div>
      )}

      <div className="grid lg:grid-cols-3 gap-6">
        {/* Today's schedule */}
        <div className="lg:col-span-2">
          <div className="flex items-center justify-between mb-3">
            <h3 className="font-bold text-gray-900" style={{ fontFamily: 'Plus Jakarta Sans, sans-serif' }}>
              Agenda de Hoje
            </h3>
            <Btn
              onClick={() => navigate('doctor-schedule')}
              variant="ghost"
              size="sm"
              icon={<ChevronRight size={14} />}
            >
              Ver completo
            </Btn>
          </div>
          <div className="space-y-2">
            {loading && <p className="text-sm text-gray-500">Carregando agenda...</p>}
            {!loading && todayAppointments.length === 0 && (
              <EmptyState
                icon={<Calendar size={32} />}
                title="Sem consultas hoje"
                description="Nenhuma consulta agendada para a data de hoje."
              />
            )}
            {todayAppointments.map((apt) => {
              const cfg = statusConfig[apt.status] || statusConfig.scheduled
              return (
                <Card
                  key={apt.id}
                  className="p-4 cursor-pointer hover:shadow-md transition-all"
                  onClick={() => openConsultation(apt)}
                >
                  <div className="flex items-center gap-3">
                    <div className="text-right w-12 flex-shrink-0">
                      <p className="text-sm font-bold text-gray-900">{apt.time}</p>
                    </div>
                    <div className={`w-2 h-2 rounded-full flex-shrink-0 ${cfg.dot}`} />
                    <div className="flex-1 min-w-0">
                      <p className="font-semibold text-gray-900 text-sm">{apt.patient}</p>
                      <p className="text-xs text-gray-500">{apt.date}</p>
                    </div>
                    <Badge variant={cfg.badge}>{cfg.label}</Badge>
                  </div>
                </Card>
              )
            })}
          </div>
        </div>

        {/* Quick stats */}
        <div className="space-y-4">
          <Card className="p-5">
            <h3 className="font-semibold text-gray-900 mb-3" style={{ fontFamily: 'Plus Jakarta Sans, sans-serif' }}>
              Próximos Pacientes
            </h3>
            <div className="space-y-3">
              {todayAppointments
                .filter((a) => a.status === 'scheduled')
                .slice(0, 3)
                .map((apt) => (
                  <div key={apt.id} className="flex items-center gap-3">
                    <Avatar name={apt.patient} size="sm" />
                    <div className="flex-1 min-w-0">
                      <p className="text-sm font-medium text-gray-900 truncate">{apt.patient}</p>
                      <p className="text-xs text-gray-400">{apt.time}</p>
                    </div>
                    <Badge variant="warning">Ag.</Badge>
                  </div>
                ))}
              {todayAppointments.filter((a) => a.status === 'scheduled').length === 0 && (
                <p className="text-xs text-gray-400">Nenhum paciente aguardando.</p>
              )}
            </div>
          </Card>
          <Card className="p-5">
            <h3 className="font-semibold text-gray-900 mb-3" style={{ fontFamily: 'Plus Jakarta Sans, sans-serif' }}>
              Ações Rápidas
            </h3>
            <div className="space-y-2">
              {[
                { label: 'Ver Agenda Completa', page: 'doctor-schedule', icon: <Calendar size={16} /> },
                { label: 'Configurar Horários', page: 'doctor-availability', icon: <Clock size={16} /> },
              ].map((item) => (
                <button
                  key={item.page}
                  onClick={() => navigate(item.page)}
                  className="w-full flex items-center gap-3 p-3 hover:bg-gray-50 rounded-xl transition text-sm text-gray-700 font-medium group"
                >
                  <span className="text-primary">{item.icon}</span>
                  {item.label}
                  <ChevronRight size={14} className="ml-auto text-gray-300 group-hover:translate-x-0.5 transition" />
                </button>
              ))}
            </div>
          </Card>
        </div>
      </div>
    </div>
  )
}

// ── Doctor Schedule ───────────────────────────────────────────────────────────
export function DoctorSchedulePage() {
  const { navigate, user, setActiveConsultation } = useApp()
  const { show, ToastEl } = useToast()

  const showRef = useRef(show)
  useEffect(() => {
    showRef.current = show
  }, [show])

  const weekDays = useMemo(() => getWeekDays(), [])
  const initialDayIdx = Math.max(
    0,
    weekDays.findIndex((d) => d.isToday),
  )

  const [activeDay, setActiveDay] = useState(initialDayIdx)
  const [appointments, setAppointments] = useState([])
  const [loading, setLoading] = useState(true)
  const [selectedApt, setSelectedApt] = useState(null)

  const currentDay = weekDays[activeDay] || weekDays[0]

  const handleSelectDay = (index) => {
    if (index === activeDay) return
    setActiveDay(index)
    setLoading(true)
  }

  useEffect(() => {
    if (!user?.id || !currentDay?.iso) return
    let active = true
    obterAgendaProfissional(user.id, currentDay.iso)
      .then((list) => {
        if (active) setAppointments(list.sort((a, b) => a.time.localeCompare(b.time)))
      })
      .catch((err) => {
        if (active) {
          setAppointments([])
          showRef.current(err.message || 'Erro ao carregar agenda.', 'error')
        }
      })
      .finally(() => {
        if (active) setLoading(false)
      })
    return () => {
      active = false
    }
  }, [user?.id, currentDay?.iso])

  return (
    <div className="max-w-4xl mx-auto">
      {ToastEl}
      <PageHeader title="Agenda Médica" subtitle="Visão semanal dos atendimentos" />

      {/* Day selector */}
      <div className="flex gap-2 mb-6 overflow-x-auto pb-2">
        {weekDays.map((day, i) => (
          <button
            key={day.iso}
            onClick={() => handleSelectDay(i)}
            className={`flex-shrink-0 px-5 py-3 rounded-xl text-sm font-semibold transition-all ${
              activeDay === i
                ? 'text-white shadow-md'
                : 'bg-white border border-gray-200 text-gray-600 hover:border-primary hover:text-primary'
            }`}
            style={activeDay === i ? { background: '#1a3a6b' } : {}}
          >
            {day.label}
          </button>
        ))}
      </div>

      {/* Legend */}
      <div className="flex flex-wrap gap-4 mb-5 text-xs text-gray-500">
        {Object.entries(statusConfig).map(([k, v]) => (
          <span key={k} className="flex items-center gap-1.5">
            <div className={`w-2.5 h-2.5 rounded-full ${v.dot}`} />
            {v.label}
          </span>
        ))}
      </div>

      <div className="grid gap-2">
        {loading && <p className="text-sm text-gray-500">Carregando atendimentos do dia...</p>}
        {!loading && appointments.length === 0 && (
          <EmptyState
            icon={<Calendar size={32} />}
            title="Nenhum agendamento neste dia"
            description="Não há pacientes agendados para a data selecionada."
          />
        )}
        {!loading &&
          appointments.map((apt) => {
            const cfg = statusConfig[apt.status] || statusConfig.scheduled
            return (
              <Card
                key={apt.id}
                className="p-4 transition-all cursor-pointer hover:shadow-md"
                onClick={() => setSelectedApt(apt)}
              >
                <div className="flex items-center gap-4">
                  <div className="w-16 text-right flex-shrink-0">
                    <p className="text-sm font-bold text-gray-900">{apt.time}</p>
                  </div>
                  <div className={`w-3 h-3 rounded-full flex-shrink-0 ${cfg.dot}`} />
                  <div className="flex-1 min-w-0">
                    <div className="flex items-center justify-between gap-3">
                      <div>
                        <p className="font-semibold text-gray-900">{apt.patient}</p>
                        <p className="text-sm text-gray-500">{apt.date}</p>
                      </div>
                      <Badge variant={cfg.badge}>{cfg.label}</Badge>
                    </div>
                  </div>
                </div>
              </Card>
            )
          })}
      </div>

      <Modal open={!!selectedApt} onClose={() => setSelectedApt(null)} title="Detalhes do Agendamento" size="sm">
        {selectedApt && (
          <div>
            <div className="flex items-center gap-3 mb-4">
              <Avatar name={selectedApt.patient} size="lg" />
              <div>
                <p className="font-bold text-gray-900">{selectedApt.patient}</p>
                <p className="text-sm text-gray-500">{selectedApt.date}</p>
              </div>
            </div>
            <div className="space-y-2 mb-4 text-sm">
              <div className="flex justify-between">
                <span className="text-gray-500">Horário</span>
                <span className="font-medium">{selectedApt.time}</span>
              </div>
              <div className="flex justify-between">
                <span className="text-gray-500">Status</span>
                <Badge variant={(statusConfig[selectedApt.status] || statusConfig.scheduled).badge}>
                  {(statusConfig[selectedApt.status] || statusConfig.scheduled).label}
                </Badge>
              </div>
            </div>
            {selectedApt.status === 'scheduled' && (
              <div className="flex gap-2">
                <Btn
                  variant="accent"
                  size="sm"
                  className="flex-1 justify-center"
                  icon={<Edit3 size={14} />}
                  onClick={() => {
                    setActiveConsultation(selectedApt)
                    setSelectedApt(null)
                    navigate('doctor-consultations')
                  }}
                >
                  Registrar
                </Btn>
                <Btn
                  variant="danger"
                  size="sm"
                  icon={<X size={14} />}
                  onClick={() => {
                    setSelectedApt(null)
                    show('Endpoint de cancelamento ainda não disponível no backend.', 'info')
                  }}
                >
                  Cancelar
                </Btn>
              </div>
            )}
          </div>
        )}
      </Modal>
    </div>
  )
}

// ── Doctor Consultations (Register) ──────────────────────────────────────────
export function DoctorConsultationsPage() {
  const { user, appointments, activeConsultation, setActiveConsultation, refreshAppointments } = useApp()
  const { show, ToastEl } = useToast()

  const scheduledList = appointments.filter((a) => a.status === 'scheduled')
  const current = activeConsultation || scheduledList[0] || null

  const patientHistory = current?.patientId
    ? appointments.filter((a) => a.patientId === current.patientId && a.id !== current.id)
    : []

  return (
    <div className="max-w-3xl mx-auto">
      {ToastEl}
      <PageHeader title="Registro de Atendimento" subtitle="Documente o atendimento em curso" />

      {!current ? (
        <EmptyState
          icon={<Edit3 size={32} />}
          title="Nenhum atendimento selecionado"
          description="Selecione uma consulta agendada na sua Agenda para registrar o prontuário."
        />
      ) : (
        <ConsultationEditor
          key={current.id}
          current={current}
          userId={user.id}
          patientHistory={patientHistory}
          onSaved={async (updated) => {
            setActiveConsultation(updated)
            await refreshAppointments()
            show('Atendimento registrado com sucesso!', 'success')
          }}
          onError={(msg) => show(msg, 'error')}
        />
      )}
    </div>
  )
}

function ConsultationEditor({ current, userId, patientHistory, onSaved, onError }) {
  const [form, setForm] = useState({
    diagnosis: current.diagnosis || '',
    prescription: current.prescription || '',
    notes: current.notes || '',
  })
  const [saving, setSaving] = useState(false)
  const [saved, setSaved] = useState(false)

  const set = (k) => (e) => setForm((f) => ({ ...f, [k]: e.target.value }))

  const save = async () => {
    if (!form.diagnosis.trim()) {
      onError('O diagnóstico é obrigatório.')
      return
    }
    setSaving(true)
    try {
      const updated = await registrarAtendimento(current.id, userId, {
        diagnostico: form.diagnosis,
        prescricao: form.prescription,
        observacoes: form.notes,
      })
      setSaved(true)
      await onSaved(updated)
    } catch (err) {
      onError(err.message || 'Erro ao registrar atendimento.')
    } finally {
      setSaving(false)
    }
  }

  return (
    <>
      <div
        className="rounded-2xl p-5 mb-6 text-white"
        style={{ background: 'linear-gradient(135deg, #1a3a6b, #0e9f8e)' }}
      >
        <div className="flex items-center gap-4">
          <div className="w-12 h-12 rounded-xl bg-white/20 flex items-center justify-center font-bold text-lg">
            {current.patient
              .split(' ')
              .map((n) => n[0])
              .slice(0, 2)
              .join('')}
          </div>
          <div>
            <div className="flex items-center gap-2">
              <div className="w-2 h-2 bg-white rounded-full animate-pulse" />
              <p className="text-white/70 text-sm">
                {current.status === 'completed' ? 'Atendimento finalizado' : 'Em atendimento'}
              </p>
            </div>
            <p className="font-bold text-xl" style={{ fontFamily: 'Plus Jakarta Sans, sans-serif' }}>
              {current.patient}
            </p>
            <p className="text-white/70 text-sm">
              {current.date} · {current.time}
            </p>
          </div>
        </div>
      </div>

      <div className="grid lg:grid-cols-3 gap-6">
        <div className="lg:col-span-2 space-y-4">
          <Card className="p-5">
            <h3 className="font-semibold text-gray-900 mb-4" style={{ fontFamily: 'Plus Jakarta Sans, sans-serif' }}>
              Registro Clínico
            </h3>
            <div className="space-y-4">
              <div>
                <label className="text-sm font-medium text-gray-700 block mb-1.5">Diagnóstico *</label>
                <textarea
                  value={form.diagnosis}
                  onChange={set('diagnosis')}
                  placeholder="CID-10, hipóteses diagnósticas e conclusões..."
                  className="w-full border border-gray-300 rounded-xl px-4 py-3 text-sm text-gray-900 resize-none outline-none focus:ring-2 focus:ring-primary/30 focus:border-primary"
                  rows={3}
                />
              </div>
              <div>
                <label className="text-sm font-medium text-gray-700 block mb-1.5">Prescrição / Conduta</label>
                <textarea
                  value={form.prescription}
                  onChange={set('prescription')}
                  placeholder="Medicamentos, dosagens, orientações e exames solicitados..."
                  className="w-full border border-gray-300 rounded-xl px-4 py-3 text-sm text-gray-900 resize-none outline-none focus:ring-2 focus:ring-primary/30 focus:border-primary"
                  rows={3}
                />
              </div>
              <div>
                <label className="text-sm font-medium text-gray-700 block mb-1.5">Observações internas</label>
                <textarea
                  value={form.notes}
                  onChange={set('notes')}
                  placeholder="Notas privadas..."
                  className="w-full border border-gray-300 rounded-xl px-4 py-3 text-sm text-gray-900 resize-none outline-none focus:ring-2 focus:ring-primary/30 focus:border-primary"
                  rows={2}
                />
              </div>
            </div>
            <div className="flex gap-3 mt-5">
              <Btn onClick={save} variant="accent" icon={<Save size={16} />} loading={saving}>
                Salvar Atendimento
              </Btn>
            </div>
            {saved && (
              <div className="mt-3 flex items-center gap-2 text-success text-sm font-medium">
                <CheckCircle size={16} /> Atendimento salvo com sucesso
              </div>
            )}
          </Card>
        </div>

        {/* History sidebar */}
        <div>
          <h3 className="font-semibold text-gray-900 mb-3" style={{ fontFamily: 'Plus Jakarta Sans, sans-serif' }}>
            Histórico do Paciente
          </h3>
          <div className="space-y-3">
            {patientHistory.length === 0 ? (
              <p className="text-xs text-gray-400">Nenhum atendimento anterior registrado.</p>
            ) : (
              patientHistory.map((h) => (
                <Card key={h.id} className="p-4">
                  <div className="flex items-center gap-2 mb-1">
                    <span className="text-xs text-gray-400">{h.date}</span>
                    <Badge variant="neutral">{h.time}</Badge>
                  </div>
                  <p className="text-sm text-gray-600">{h.diagnosis || h.notes || 'Sem observações.'}</p>
                </Card>
              ))
            )}
          </div>
        </div>
      </div>
    </>
  )
}

// ── Doctor Availability ───────────────────────────────────────────────────────
const AVAILABILITY_TIME_OPTIONS = [
  '07:00', '07:30', '08:00', '08:30', '09:00', '09:30', '10:00', '10:30', '11:00', '11:30',
  '13:00', '13:30', '14:00', '14:30', '15:00', '15:30', '16:00', '16:30', '17:00', '17:30',
]

export function DoctorAvailabilityPage() {
  const { user } = useApp()
  const { show, ToastEl } = useToast()
  const todayISO = useMemo(() => new Date().toISOString().split('T')[0], [])

  const showRef = useRef(show)
  useEffect(() => {
    showRef.current = show
  }, [show])

  const [selectedDate, setSelectedDate] = useState(todayISO)
  const [slots, setSlots] = useState([])
  const [loading, setLoading] = useState(true)
  const [newTime, setNewTime] = useState('')
  const [adding, setAdding] = useState(false)
  const [togglingId, setTogglingId] = useState(null)
  const [reloadToken, setReloadToken] = useState(0)

  useEffect(() => {
    if (!user?.id || !selectedDate) return
    let active = true
    buscarHorariosDisponiveis(user.id, selectedDate)
      .then((list) => {
        if (active) setSlots(list.sort((a, b) => a.time.localeCompare(b.time)))
      })
      .catch((err) => {
        if (active) {
          setSlots([])
          showRef.current(err.message || 'Erro ao carregar horários.', 'error')
        }
      })
      .finally(() => {
        if (active) setLoading(false)
      })
    return () => {
      active = false
    }
  }, [user?.id, selectedDate, reloadToken])

  const handleSelecionarData = (e) => {
    setSelectedDate(e.target.value)
    setLoading(true)
  }

  const recarregar = () => {
    setLoading(true)
    setReloadToken((t) => t + 1)
  }

  const horariosDisponiveisParaAdicionar = AVAILABILITY_TIME_OPTIONS.filter(
    (t) => !slots.some((s) => s.time === t),
  )

  const handleAdicionar = async () => {
    if (!newTime) {
      show('Selecione um horário para cadastrar.', 'error')
      return
    }
    setAdding(true)
    try {
      await criarHorarioAgenda({ data: selectedDate, horario: newTime })
      show('Horário cadastrado com sucesso!', 'success')
      setNewTime('')
      recarregar()
    } catch (err) {
      show(err.message || 'Erro ao cadastrar horário.', 'error')
    } finally {
      setAdding(false)
    }
  }

  const handleToggleDisponibilidade = async (slot) => {
    setTogglingId(slot.id)
    try {
      await atualizarHorarioAgenda(slot.id, {
        data: selectedDate,
        horario: slot.time,
        disponivel: !slot.available,
      })
      recarregar()
    } catch (err) {
      show(err.message || 'Erro ao atualizar horário.', 'error')
    } finally {
      setTogglingId(null)
    }
  }

  return (
    <div className="max-w-3xl mx-auto">
      {ToastEl}
      <PageHeader
        title="Configurar Disponibilidade"
        subtitle="Cadastre os dias e horários em que você atende"
      />

      <Card className="p-5 mb-6">
        <div className="flex flex-wrap items-end gap-4">
          <div>
            <label className="text-sm font-medium text-gray-700 block mb-1.5">Data</label>
            <input
              type="date"
              min={todayISO}
              value={selectedDate}
              onChange={handleSelecionarData}
              className="border border-gray-300 rounded-xl px-4 py-2.5 text-sm text-gray-900 outline-none focus:ring-2 focus:ring-primary/30 focus:border-primary"
            />
          </div>
          <div>
            <label className="text-sm font-medium text-gray-700 block mb-1.5">Novo horário</label>
            <select
              value={newTime}
              onChange={(e) => setNewTime(e.target.value)}
              className="border border-gray-300 rounded-xl px-4 py-2.5 text-sm text-gray-900 outline-none focus:ring-2 focus:ring-primary/30 focus:border-primary"
            >
              <option value="">Selecione...</option>
              {horariosDisponiveisParaAdicionar.map((t) => (
                <option key={t} value={t}>
                  {t}
                </option>
              ))}
            </select>
          </div>
          <Btn variant="accent" icon={<Plus size={16} />} onClick={handleAdicionar} loading={adding} disabled={!newTime}>
            Adicionar Horário
          </Btn>
        </div>
      </Card>

      <h3 className="font-semibold text-gray-900 mb-3" style={{ fontFamily: 'Plus Jakarta Sans, sans-serif' }}>
        Horários cadastrados nesta data
      </h3>

      {loading && <p className="text-sm text-gray-500">Carregando horários...</p>}
      {!loading && slots.length === 0 && (
        <EmptyState
          icon={<Clock size={32} />}
          title="Nenhum horário cadastrado"
          description="Adicione um horário acima para começar a atender nesta data."
        />
      )}
      {!loading && slots.length > 0 && (
        <div className="grid sm:grid-cols-2 gap-3">
          {slots.map((slot) => (
            <Card key={slot.id} className="p-4 flex items-center justify-between gap-3">
              <div className="flex items-center gap-3">
                <div className={`w-2.5 h-2.5 rounded-full ${slot.available ? 'bg-success' : 'bg-gray-300'}`} />
                <span className="font-semibold text-gray-900">{slot.time}</span>
                <Badge variant={slot.available ? 'success' : 'neutral'}>
                  {slot.available ? 'Disponível' : 'Indisponível'}
                </Badge>
              </div>
              <Btn
                size="sm"
                variant="outline"
                onClick={() => handleToggleDisponibilidade(slot)}
                loading={togglingId === slot.id}
              >
                {slot.available ? 'Bloquear' : 'Reabrir'}
              </Btn>
            </Card>
          ))}
        </div>
      )}
    </div>
  )
}

// ── Doctor Notifications ──────────────────────────────────────────────────────
export function DoctorNotificationsPage() {
  const notifications = [
    {
      id: 1,
      title: 'Novo agendamento',
      message: 'Carla Mendonça agendou uma consulta para hoje às 10:00.',
      time: 'há 1 hora',
      read: false,
      type: 'info',
    },
    {
      id: 2,
      title: 'Cancelamento de consulta',
      message: 'Vitor Almeida cancelou a consulta das 14:00 de hoje.',
      time: 'há 2 horas',
      read: false,
      type: 'danger',
    },
    {
      id: 3,
      title: 'Resultado de exame recebido',
      message: 'O laudo do eletrocardiograma de Eduardo Lima está disponível.',
      time: 'há 1 dia',
      read: true,
      type: 'success',
    },
    {
      id: 4,
      title: 'Lembrete administrativo',
      message: 'Reunião de equipe médica hoje às 17:30 na sala de reuniões.',
      time: 'há 1 dia',
      read: true,
      type: 'warning',
    },
  ]

  return (
    <div className="max-w-2xl mx-auto">
      <PageHeader title="Notificações" subtitle={`${notifications.filter((n) => !n.read).length} não lidas`} />
      <div className="space-y-2">
        {notifications.map((n) => (
          <Card key={n.id} className={`p-4 ${!n.read ? 'border-l-4 border-l-accent' : ''}`}>
            <div className="flex gap-3">
              <div
                className={`w-8 h-8 rounded-xl flex items-center justify-center flex-shrink-0 ${n.type === 'success' ? 'bg-success-light' : n.type === 'danger' ? 'bg-danger-light' : n.type === 'warning' ? 'bg-warning-light' : 'bg-info-light'}`}
              >
                {n.type === 'success' ? (
                  <CheckCircle size={16} className="text-success" />
                ) : n.type === 'danger' ? (
                  <X size={16} className="text-danger" />
                ) : n.type === 'warning' ? (
                  <AlertCircle size={16} className="text-warning" />
                ) : (
                  <Bell size={16} className="text-info" />
                )}
              </div>
              <div className="flex-1">
                <div className="flex items-center justify-between">
                  <p className={`text-sm font-semibold ${n.read ? 'text-gray-600' : 'text-gray-900'}`}>{n.title}</p>
                  {!n.read && <div className="w-2 h-2 bg-accent rounded-full" />}
                </div>
                <p className="text-sm text-gray-500 mt-0.5">{n.message}</p>
                <p className="text-xs text-gray-400 mt-1">{n.time}</p>
              </div>
            </div>
          </Card>
        ))}
      </div>
    </div>
  )
}

// ── Doctor Profile ─────────────────────────────────────────────────────────────
export function DoctorProfilePage() {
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
    show('Perfil atualizado!', 'success')
  }
  const cancelEdit = () => {
    setForm({ name: user.name, phone: user.phone || '' })
    setEditing(false)
  }

  return (
    <div className="max-w-2xl mx-auto">
      {ToastEl}
      <PageHeader
        title="Meu Perfil"
        subtitle="Suas informações profissionais"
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
            <Btn size="sm" variant="outline" icon={<Edit3 size={14} />} onClick={() => setEditing(true)}>
              Editar
            </Btn>
          )
        }
      />
      <Card className="p-6 mb-4">
        <div className="flex items-center gap-5 mb-5 pb-5 border-b border-gray-100">
          <div
            className="w-20 h-20 rounded-2xl flex items-center justify-center text-white text-2xl font-bold"
            style={{ background: '#1a3a6b' }}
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
            <p className="text-gray-500">{user.specialty || 'Profissional de Saúde'}</p>
            <div className="flex gap-2 mt-1">
              {user.crm && <Badge variant="primary">{user.crm}</Badge>}
              <Badge variant="success">Ativo</Badge>
            </div>
          </div>
        </div>
        <div className="grid sm:grid-cols-2 gap-4">
          <Input
            label="Nome completo"
            value={form.name}
            onChange={(e) => setForm((f) => ({ ...f, name: e.target.value }))}
            disabled={!editing}
          />
          <Input label="CRM" value={user.crm || ''} disabled />
          <Input label="E-mail" value={user.email} disabled />
          <Input
            label="Telefone"
            value={form.phone}
            onChange={(e) => setForm((f) => ({ ...f, phone: e.target.value }))}
            disabled={!editing}
          />
          <Input label="Especialidade" value={user.specialty || ''} disabled />
        </div>
      </Card>
    </div>
  )
}