import { NavLink, useNavigate } from 'react-router-dom'
import { clearSession } from '../services/authService'

const NAV_ITEMS = [
  { label: 'Panel główny', to: '/dashboard' },
  { label: 'Uzyskaj rekomendacje', to: '/recommendations' },
  { label: 'Twoje playlisty', to: '/playlists' },
  { label: 'Poprzednio oceniane utwory', to: '/ratings' },
]

function Navbar() {
  const navigate = useNavigate()

  const handleLogout = () => {
    clearSession()
    navigate('/login', { replace: true })
  }

  return (
    <nav className="top-nav" aria-label="Główna nawigacja">
      <div className="top-nav-links">
        {NAV_ITEMS.map((item) => (
          <NavLink key={item.to} to={item.to} className="top-nav-link">
            {item.label}
          </NavLink>
        ))}
      </div>

      <button type="button" className="logout-button" onClick={handleLogout}>
        Wyloguj
      </button>
    </nav>
  )
}

export default Navbar
