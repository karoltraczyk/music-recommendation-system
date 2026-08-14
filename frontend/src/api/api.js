import axios from 'axios'

const api = axios.create({ baseURL: 'http://localhost:8080' })

let unauthorizedHandler = null

export const setUnauthorizedHandler = (handler) => {
  unauthorizedHandler = handler
}

export const getApiErrorMessage = (error, fallbackMessage) => {
  const responseMessage = error?.response?.data?.message

  if (typeof responseMessage === 'string' && responseMessage.trim()) {
    return responseMessage
  }

  return fallbackMessage
}

api.interceptors.request.use((config) => {
  const token = localStorage.getItem('authToken')

  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }

  return config
})

api.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error?.response?.status === 401) {
      const hadToken = Boolean(localStorage.getItem('authToken'))
      localStorage.removeItem('authToken')
      localStorage.removeItem('userEmail')

      if (hadToken && typeof unauthorizedHandler === 'function') {
        unauthorizedHandler('Sesja wygasła. Zaloguj się ponownie.')
      }
    }

    return Promise.reject(error)
  },
)

export default api
