import { useState } from 'react'
import { useLocation, useNavigate } from 'react-router-dom'
import LoginForm from '../components/LoginForm'
import { login, saveSession } from '../services/authService'

function LoginPage({ sessionMessage }) {
  const location = useLocation()
  const navigate = useNavigate()
  const [credentials, setCredentials] = useState({ email: '', password: '' })
  const [authError, setAuthError] = useState('')
  const [isSubmittingLogin, setIsSubmittingLogin] = useState(false)

  const handleChange = (event) => {
    setCredentials((previous) => ({ ...previous, [event.target.name]: event.target.value }))
  }

  const handleSubmit = async (event) => {
    event.preventDefault()

    if (!credentials.email.trim() || !credentials.password) {
      setAuthError('Wpisz email i hasło.')
      return
    }

    setAuthError('')
    setIsSubmittingLogin(true)

    try {
      const response = await login(credentials.email.trim(), credentials.password)
      const token = response?.data?.token

      if (!token) {
        setAuthError('Backend nie zwrócił tokenu sesji.')
        return
      }

      saveSession({ token, email: credentials.email.trim() })
      navigate('/dashboard', { replace: true })
    } catch {
      setAuthError('Niepoprawny email lub hasło.')
    } finally {
      setIsSubmittingLogin(false)
    }
  }

  return (
    <main className="app-shell">
      <LoginForm
        credentials={credentials}
        authError={authError || sessionMessage}
        infoMessage={location.state?.message}
        isSubmittingLogin={isSubmittingLogin}
        onChange={handleChange}
        onSubmit={handleSubmit}
      />
    </main>
  )
}

export default LoginPage
