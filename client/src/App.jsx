import { useEffect, useState } from 'react'
import { AUTH_PAGES } from './constants'
import { AppContext } from './AppContext'
import Layout from './components/Layout'
import { upcomingAppointments } from './mockData'
import { getToken, setUnauthorizedHandler } from './services/api'
import { fetchCurrentUser, loginRequest, logoutRequest, registerRequest } from './services/authService'

// ── Auth pages ────────────────────────────────────────────────────────────
import { LoginPage, RegisterPage } from './pages/AuthPages'

// ── Patient pages ─────────────────────────────────────────────────────────
import {
  PatientDashboard,
  PatientSchedulePage,
  PatientHistoryPage,
  PatientBudgetsPage,
  PatientDocumentsPage,
  PatientNotificationsPage,
  PatientProfilePage,
} from './pages/PatientPages'

// ── Doctor pages ───────────────────────────────────────────────────────────
import {
  DoctorDashboard,
  DoctorSchedulePage,
  DoctorConsultationsPage,
  DoctorAvailabilityPage,
  DoctorNotificationsPage,
  DoctorProfilePage,
} from './pages/DoctorPages'

// ── Patient Doctor List pages ─────────────────────────────────────────────
import { PatientDoctorListPage } from './pages/PatientDoctorListPage'

// ── Admin pages ──────────────────────────────────────────────────────────
import {
  AdminDashboard,
  AdminDoctorsPage,
  AdminPatientsPage,
  AdminConsultationsPage,
  AdminReportsPage,
  AdminProfilePage,
} from './pages/AdminPages'

// ── Page map ───────────────────────────────────────────────────────────
const PAGE_MAP = {
  // Auth
  login: LoginPage,
  register: RegisterPage,
  // Patient
  'patient-dashboard': PatientDashboard,
  'patient-schedule': PatientSchedulePage,
  'patient-doctors': PatientDoctorListPage,
  'patient-history': PatientHistoryPage,
  'patient-budgets': PatientBudgetsPage,
  'patient-documents': PatientDocumentsPage,
  'patient-notifications': PatientNotificationsPage,
  'patient-profile': PatientProfilePage,
  // Doctor
  'doctor-dashboard': DoctorDashboard,
  'doctor-schedule': DoctorSchedulePage,
  'doctor-consultations': DoctorConsultationsPage,
  'doctor-availability': DoctorAvailabilityPage,
  'doctor-notifications': DoctorNotificationsPage,
  'doctor-profile': DoctorProfilePage,
  // Admin
  'admin-dashboard': AdminDashboard,
  'admin-doctors': AdminDoctorsPage,
  'admin-patients': AdminPatientsPage,
  'admin-consultations': AdminConsultationsPage,
  'admin-reports': AdminReportsPage,
  'admin-profile': AdminProfilePage,
}

// ── App ──────────────────────────────────────────────────────────────
export default function App() {
  const [page, setPage] = useState('login')
  const [role, setRoleState] = useState(null)
  const [user, setUser] = useState(null)
  const [appointments, setAppointments] = useState(upcomingAppointments)
  const [restoringSession, setRestoringSession] = useState(() => Boolean(getToken()))

  const navigate = (p) => {
    setPage(p)
    window.scrollTo(0, 0)
  }

  const startSession = (session) => {
    setUser(session.user)
    setRoleState(session.role)
    setAppointments(upcomingAppointments)
    navigate(`${session.role}-dashboard`)
  }

  const logout = () => {
    logoutRequest()
    setUser(null)
    setRoleState(null)
    setPage('login')
  }

  useEffect(() => {
    setUnauthorizedHandler(logout)

    if (!getToken()) return

    fetchCurrentUser()
      .then((session) => {
        setUser(session.user)
        setRoleState(session.role)
        setPage((current) => (AUTH_PAGES.includes(current) ? `${session.role}-dashboard` : current))
      })
      .catch(() => {
        logoutRequest()
      })
      .finally(() => {
        setRestoringSession(false)
      })
  }, [])

  const login = async (email, password) => {
    const session = await loginRequest(email, password)
    startSession(session)
    return true
  }

  const register = async (data) => {
    const session = await registerRequest(data)
    startSession(session)
    return true
  }

  const addAppointment = (data) => setAppointments((list) => [...list, { ...data, id: Date.now(), status: 'pending' }])

  const cancelAppointment = (id) => setAppointments((list) => list.filter((a) => a.id !== id))

  const updateUser = (changes) => setUser((u) => (u ? { ...u, ...changes } : u))

  if (restoringSession) {
    return (
      <div className="min-h-screen flex items-center justify-center bg-surface text-gray-500 text-sm">
        Carregando sessão...
      </div>
    )
  }

  const isAuth = role !== null && user !== null && !AUTH_PAGES.includes(page)
  const PageComponent = (isAuth || AUTH_PAGES.includes(page) ? PAGE_MAP[page] : LoginPage) || LoginPage

  return (
    <AppContext.Provider
      value={{
        page,
        role,
        navigate,
        login,
        register,
        logout,
        updateUser,
        user: user ?? { name: '', email: '' },
        appointments,
        addAppointment,
        cancelAppointment,
      }}
    >
      {isAuth ? (
        <Layout>
          <PageComponent />
        </Layout>
      ) : (
        <PageComponent />
      )}
    </AppContext.Provider>
  )
}