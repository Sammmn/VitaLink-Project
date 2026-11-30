import { useEffect, useRef, useState } from 'react'
import { useApp } from '../AppContext'
import { Card, Btn, Avatar, Modal, PageHeader, EmptyState } from '../components/ui'
import { useToast } from '../components/useToast'
import {
  buscarHorariosDisponiveis,
  listarEspecialidades,
  listarMedicosPorEspecialidade,
} from '../services/clinicService'
import {
  Heart,
  Activity,
  Bone,
  Baby,
  Brain,
  Eye,
  Stethoscope,
  Clock,
  MapPin,
  Star,
  ChevronRight,
  ArrowLeft,
} from 'lucide-react'

function renderSpecialtyIcon(iconKey, size = 22) {
  const icons = {
    heart: <Heart size={size} />,
    activity: <Activity size={size} />,
    bone: <Bone size={size} />,
    baby: <Baby size={size} />,
    brain: <Brain size={size} />,
    eye: <Eye size={size} />,
    stethoscope: <Stethoscope size={size} />,
  }
  return icons[iconKey] || <Stethoscope size={size} />
}

export function PatientDoctorListPage() {
  const { navigate, setPreselectedBooking } = useApp()
  const { show, ToastEl } = useToast()

  const showRef = useRef(show)
  useEffect(() => {
    showRef.current = show
  }, [show])

  const [specialties, setSpecialties] = useState([])
  const [loadingSpecialties, setLoadingSpecialties] = useState(true)
  const [selectedSpecialty, setSelectedSpecialty] = useState(null)

  const [doctors, setDoctors] = useState([])
  const [loadingDoctors, setLoadingDoctors] = useState(false)

  const [selectedDoctor, setSelectedDoctor] = useState(null)
  const [showDoctorModal, setShowDoctorModal] = useState(false)
  const [todaySlots, setTodaySlots] = useState([])
  const [loadingSlots, setLoadingSlots] = useState(false)

  useEffect(() => {
    let active = true
    listarEspecialidades()
      .then((list) => {
        if (active) setSpecialties(list)
      })
      .catch((err) => {
        // 3. Usa showRef.current em vez de show() direto
        if (active) showRef.current(err.message || 'Erro ao carregar especialidades.', 'error')
      })
      .finally(() => {
        if (active) setLoadingSpecialties(false)
      })
    return () => {
      active = false
    }
  }, [])

  const handleSpecialtySelect = async (specialty) => {
    setSelectedSpecialty(specialty)
    setSelectedDoctor(null)
    setLoadingDoctors(true)
    try {
      const list = await listarMedicosPorEspecialidade(specialty.id)
      setDoctors(list)
    } catch (err) {
      setDoctors([])
      show(err.message || 'Erro ao carregar médicos da especialidade.', 'error')
    } finally {
      setLoadingDoctors(false)
    }
  }

  const handleDoctorSelect = async (doctor) => {
    setSelectedDoctor(doctor)
    setShowDoctorModal(true)
    setTodaySlots([])
    setLoadingSlots(true)

    const todayISO = new Date().toISOString().split('T')[0]
    try {
      const slots = await buscarHorariosDisponiveis(doctor.id, todayISO)
      setTodaySlots(slots)
    } catch {
      setTodaySlots([])
    } finally {
      setLoadingSlots(false)
    }
  }

  const handleScheduleRedirect = () => {
    if (!selectedDoctor) return
    setPreselectedBooking({
      specialty: selectedSpecialty,
      doctor: selectedDoctor,
    })
    setShowDoctorModal(false)
    navigate('patient-schedule')
  }

  return (
    <div className="max-w-6xl mx-auto">
      {ToastEl}

      <PageHeader
        title="Médicos e Especialidades"
        subtitle="Encontre o especialista ideal para o seu atendimento"
      />

      <div className="mb-8">
        <h2 className="font-semibold text-gray-900 mb-4" style={{ fontFamily: 'Plus Jakarta Sans, sans-serif' }}>
          Escolha uma especialidade
        </h2>

        {loadingSpecialties ? (
          <p className="text-sm text-gray-500">Carregando especialidades...</p>
        ) : specialties.length === 0 ? (
          <EmptyState
            icon={<Stethoscope size={32} />}
            title="Nenhuma especialidade cadastrada"
            description="Ainda não existem especialidades registradas no banco de dados."
          />
        ) : (
          <div className="grid grid-cols-2 sm:grid-cols-4 xl:grid-cols-8 gap-3">
            {specialties.map((specialty) => (
              <button
                key={specialty.id}
                onClick={() => handleSpecialtySelect(specialty)}
                className={`flex flex-col items-center gap-2 p-4 rounded-2xl border-2 transition-all ${
                  selectedSpecialty?.id === specialty.id
                    ? 'border-accent bg-accent/5 shadow-md'
                    : 'border-gray-200 bg-white hover:border-accent hover:shadow-sm'
                }`}
              >
                <div
                  className="w-12 h-12 rounded-xl flex items-center justify-center"
                  style={{ background: `${specialty.color}15`, color: specialty.color }}
                >
                  {renderSpecialtyIcon(specialty.iconKey)}
                </div>

                <span className="text-xs font-semibold text-gray-800 text-center">{specialty.name}</span>
                <span className="text-xs text-gray-400">
                  {specialty.count} {specialty.count === 1 ? 'médico' : 'médicos'}
                </span>
              </button>
            ))}
          </div>
        )}
      </div>

      {selectedSpecialty ? (
        <div>
          <div className="flex items-center gap-3 mb-6">
            <button
              onClick={() => {
                setSelectedSpecialty(null)
                setSelectedDoctor(null)
                setDoctors([])
              }}
              className="p-2 hover:bg-gray-100 rounded-lg text-gray-500 transition"
            >
              <ArrowLeft size={18} />
            </button>

            <div>
              <h2 className="font-semibold text-gray-900" style={{ fontFamily: 'Plus Jakarta Sans, sans-serif' }}>
                Médicos - {selectedSpecialty.name}
              </h2>
              <p className="text-sm text-gray-500">
                {loadingDoctors
                  ? 'Buscando médicos...'
                  : `${doctors.length} ${doctors.length === 1 ? 'médico disponível' : 'médicos disponíveis'}`}
              </p>
            </div>
          </div>

          {loadingDoctors ? (
            <p className="text-sm text-gray-500">Carregando profissionais...</p>
          ) : doctors.length === 0 ? (
            <EmptyState
              icon={<Stethoscope size={32} />}
              title="Nenhum médico encontrado"
              description="Não há médicos disponíveis nessa especialidade no momento."
            />
          ) : (
            <div className="grid md:grid-cols-2 xl:grid-cols-3 gap-4">
              {doctors.map((doctor) => (
                <Card key={doctor.id} className="p-5 hover:shadow-md transition-all">
                  <div className="flex items-start gap-3 mb-4">
                    <Avatar name={doctor.name} size="lg" />
                    <div className="flex-1 min-w-0">
                      <p className="font-bold text-gray-900 text-sm">{doctor.name}</p>
                      <p className="text-xs text-gray-500 mb-1">{doctor.specialties.join(', ') || doctor.specialty}</p>
                      <div className="flex items-center gap-1">
                        <Star size={12} className="text-amber-400 fill-amber-400" />
                        <span className="text-xs font-semibold text-gray-700">{doctor.rating}</span>
                      </div>
                    </div>
                  </div>

                  <div className="space-y-2 mb-4 pb-4 border-b border-gray-100">
                    {doctor.consultationFee != null && (
                      <div className="flex items-center gap-2 text-xs text-gray-600">
                        <Clock size={12} /> Consulta: R$ {Number(doctor.consultationFee).toFixed(2).replace('.', ',')}
                      </div>
                    )}
                    <div className="flex items-center gap-2 text-xs text-gray-600">
                      <MapPin size={12} /> {doctor.location}
                    </div>
                  </div>

                  <p className="text-xs text-gray-500 mb-4">{doctor.crm}</p>

                  <Btn
                    onClick={() => handleDoctorSelect(doctor)}
                    variant="primary"
                    size="sm"
                    className="w-full justify-center"
                    icon={<ChevronRight size={14} />}
                  >
                    Ver detalhes
                  </Btn>
                </Card>
              ))}
            </div>
          )}
        </div>
      ) : (
        <EmptyState
          icon={<Stethoscope size={32} />}
          title="Selecione uma especialidade"
          description="Clique em uma especialidade para visualizar os médicos disponíveis."
        />
      )}

      <Modal
        open={showDoctorModal}
        onClose={() => {
          setShowDoctorModal(false)
          setSelectedDoctor(null)
        }}
        title="Detalhes do Médico"
        size="md"
      >
        {selectedDoctor && (
          <div className="space-y-5">
            <div className="flex items-start gap-4 pb-5 border-b border-gray-100">
              <Avatar name={selectedDoctor.name} size="xl" />
              <div className="flex-1">
                <p className="font-bold text-gray-900 text-lg" style={{ fontFamily: 'Plus Jakarta Sans, sans-serif' }}>
                  {selectedDoctor.name}
                </p>
                <p className="text-gray-600 text-sm">
                  {selectedDoctor.specialties.join(', ') || selectedDoctor.specialty}
                </p>

                <div className="flex items-center gap-2 mt-2">
                  <div className="flex items-center gap-1">
                    {[1, 2, 3, 4, 5].map((starIndex) => (
                      <Star
                        key={starIndex}
                        size={14}
                        className={
                          starIndex <= Math.floor(selectedDoctor.rating)
                            ? 'text-amber-400 fill-amber-400'
                            : 'text-gray-300'
                        }
                      />
                    ))}
                  </div>
                  <span className="text-sm font-semibold text-gray-700">{selectedDoctor.rating}</span>
                </div>
              </div>
            </div>

            <div className="space-y-3">
              {[
                { label: 'CRM', value: selectedDoctor.crm },
                { label: 'Localização', value: selectedDoctor.location },
                ...(selectedDoctor.consultationFee != null
                  ? [
                      {
                        label: 'Valor da consulta',
                        value: `R$ ${Number(selectedDoctor.consultationFee).toFixed(2).replace('.', ',')}`,
                      },
                    ]
                  : []),
              ].map((item) => (
                <div key={item.label} className="flex justify-between items-center text-sm">
                  <span className="text-gray-600">{item.label}</span>
                  <span className="font-medium text-gray-900">{item.value}</span>
                </div>
              ))}
              {selectedDoctor.bio && (
                <p className="text-xs text-gray-600 bg-gray-50 p-3 rounded-xl">{selectedDoctor.bio}</p>
              )}
            </div>

            <div>
              <h4 className="text-sm font-semibold text-gray-900 mb-3">Horários de hoje</h4>
              {loadingSlots ? (
                <p className="text-xs text-gray-400">Consultando agenda...</p>
              ) : todaySlots.length === 0 ? (
                <p className="text-xs text-gray-500">Sem horários configurados para hoje. Escolha outra data ao agendar.</p>
              ) : (
                <div className="grid grid-cols-4 gap-2">
                  {todaySlots.slice(0, 8).map((slot) => (
                    <div
                      key={slot.time}
                      className={`py-2 px-2 rounded-lg text-xs font-medium text-center ${
                        slot.available
                          ? 'bg-success-light text-success border border-success'
                          : 'bg-gray-100 text-gray-400 line-through'
                      }`}
                    >
                      {slot.time}
                    </div>
                  ))}
                </div>
              )}
            </div>

            <div className="flex gap-3 pt-3">
              <Btn
                onClick={() => {
                  setShowDoctorModal(false)
                  setSelectedDoctor(null)
                }}
                variant="outline"
                size="sm"
                className="flex-1 justify-center"
              >
                Fechar
              </Btn>

              <Btn
                onClick={handleScheduleRedirect}
                variant="accent"
                size="sm"
                className="flex-1 justify-center"
                icon={<Clock size={14} />}
              >
                Agendar consulta
              </Btn>
            </div>
          </div>
        )}
      </Modal>
    </div>
  )
}