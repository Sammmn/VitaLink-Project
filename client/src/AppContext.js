import { createContext, useContext } from 'react'

const defaultContext = {
  page: 'login',
  role: null,
  navigate: () => {},
  login: async () => false,
  register: async () => false,
  logout: () => {},
  updateUser: () => {},
  user: { name: '', email: '' },
  appointments: [],
  loadingAppointments: false,
  refreshAppointments: async () => {},
  preselectedBooking: null,
  setPreselectedBooking: () => {},
  activeConsultation: null,
  setActiveConsultation: () => {},
}

export const AppContext = createContext(defaultContext)

export const useApp = () => useContext(AppContext)