import { Link } from 'react-router-dom'

function LoginForm({ credentials, authError, infoMessage, isSubmittingLogin, onChange, onSubmit }) {
  return (
    <section className="login-card">
      <h1>Logowanie</h1>
      <form onSubmit={onSubmit} className="login-form">
        <label htmlFor="email">Email</label>
        <input id="email" name="email" type="email" value={credentials.email} onChange={onChange} />
        <label htmlFor="password">Hasło</label>
        <input
          id="password"
          name="password"
          type="password"
          value={credentials.password}
          onChange={onChange}
        />
        {infoMessage && <p className="form-info">{infoMessage}</p>}
        {authError && <p className="form-error">{authError}</p>}
        <button type="submit" disabled={isSubmittingLogin}>
          {isSubmittingLogin ? 'Logowanie...' : 'Zaloguj'}
        </button>
      </form>
      <p className="auth-switch">
        Nie masz konta? <Link to="/register">Zarejestruj się</Link>
      </p>
    </section>
  )
}

export default LoginForm
