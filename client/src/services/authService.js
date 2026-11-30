import { apiFetch, setToken } from './api'

const CARGO_TO_ROLE = {
  PACIENTE: 'patient',
  PROFISSIONAL: 'doctor',
  ADMIN: 'admin',
}

function mapCargoToRole(cargo) {
  const role = CARGO_TO_ROLE[cargo]
  if (!role) {
    throw new Error(`O perfil "${cargo}" ainda não possui painel configurado no sistema.`)
  }
  return role
}

function normalizeUser(dto) {
  return {
    id: dto.id,
    name: dto.nome,
    email: dto.email,
    phone: dto.telefone || '',
    cpf: dto.cpf || '',
    cargo: dto.cargo,
  }
}

export async function loginRequest(email, senha) {
  const auth = await apiFetch('/auth/login', {
    method: 'POST',
    body: JSON.stringify({ email: email.trim(), senha }),
  })

  setToken(auth.token)
  const role = mapCargoToRole(auth.cargo)

  // Busca /auth/me logo após o login para já preencher telefone e CPF no perfil
  try {
    const profile = await apiFetch('/auth/me')
    return { role, user: normalizeUser(profile) }
  } catch {
    return { role, user: normalizeUser(auth) }
  }
}

export async function registerRequest({ name, email, phone, password, cpf }) {
  const payload = {
    nome: name.trim(),
    email: email.trim(),
    senha: password,
    telefone: phone?.trim() || null,
    cpf: cpf?.trim() || null,
  }

  const auth = await apiFetch('/auth/register', {
    method: 'POST',
    body: JSON.stringify(payload),
  })

  setToken(auth.token)
  const role = mapCargoToRole(auth.cargo)

  try {
    const profile = await apiFetch('/auth/me')
    return { role, user: normalizeUser(profile) }
  } catch {
    return { role, user: normalizeUser(auth) }
  }
}

export async function fetchCurrentUser() {
  const profile = await apiFetch('/auth/me')
  return {
    role: mapCargoToRole(profile.cargo),
    user: normalizeUser(profile),
  }
}

export function logoutRequest() {
  setToken(null)
}