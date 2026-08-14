import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { getApiErrorMessage } from '../api/api'
import { register } from '../services/authService'

function RegisterPage() {
  const navigate = useNavigate()
  const [credentials, setCredentials] = useState({ email: '', password: '' })
  const [error, setError] = useState('')
  const [isSubmitting, setIsSubmitting] = useState(false)

  const handleChange = (event) => {
    setCredentials((previous) => ({ ...previous, [event.target.name]: event.target.value }))
  }

  const handleSubmit = async (event) => {
    event.preventDefault()

    if (!credentials.email.trim() || !credentials.password) {
      setError('Podaj adres email i hasło.')
      return
    }

    if (credentials.password.length < 6) {
      setError('Hasło musi mieć co najmniej 6 znaków.')
      return
    }

    setError('')
    setIsSubmitting(true)

    try {
      await register(credentials.email.trim(), credentials.password)
      navigate('/login', {
        replace: true,
        state: { message: 'Konto zostało utworzone. Możesz się zalogować.' },
      })
    } catch (requestError) {
      setError(getApiErrorMessage(requestError, 'Nie udało się utworzyć konta.'))
    } finally {
      setIsSubmitting(false)
    }
  }

  return (
    <main className="app-shell">
      <section className="login-card">
        <h1>Rejestracja</h1>
        <form onSubmit={handleSubmit} className="login-form">
          <label htmlFor="email">Email</label>
          <input
            id="email"
            name="email"
            type="email"
            value={credentials.email}
            onChange={handleChange}
          />
          <label htmlFor="password">Hasło</label>
          <input
            id="password"
            name="password"
            type="password"
            value={credentials.password}
            onChange={handleChange}
          />
          {error && <p className="form-error">{error}</p>}
          <button type="submit" disabled={isSubmitting}>
            {isSubmitting ? 'Tworzenie konta...' : 'Utwórz konto'}
          </button>
        </form>
        <p className="auth-switch">
          Masz już konto? <Link to="/login">Zaloguj się</Link>
        </p>
      </section>
    </main>
  )
}

export default RegisterPage
