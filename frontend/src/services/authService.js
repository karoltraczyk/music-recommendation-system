import api from '../api/api'

export const login = (email, password) =>
    api.post('/auth/login', { email, password })

export const register = (email, password) =>
    api.post('/auth/register', { email, password })

export const saveSession = ({ token, email }) => {
  localStorage.setItem('authToken', token)
  localStorage.setItem('userEmail', email)
}

export const clearSession = () => {
  localStorage.removeItem('authToken')
  localStorage.removeItem('userEmail')
}
