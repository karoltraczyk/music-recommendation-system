import { useEffect, useState } from 'react'
import { Navigate, Route, Routes } from 'react-router-dom'
import { setUnauthorizedHandler } from './api/api'
import ProtectedRoute from './components/ProtectedRoute'
import RecommendationPanel from './components/RecommendationPanel'
import DashboardPage from './pages/DashboardPage'
import LoginPage from './pages/LoginPage'
import PlaylistsPage from './pages/PlaylistsPage'
import RatedTracksPage from './pages/RatedTracksPage'
import RegisterPage from './pages/RegisterPage'
import './styles/App.css'

function App() {
  const [sessionMessage, setSessionMessage] = useState('')

  useEffect(() => {
    setUnauthorizedHandler((message) => setSessionMessage(message))
    return () => setUnauthorizedHandler(null)
  }, [])

  return (
    <Routes>
      <Route path="/login" element={<LoginPage sessionMessage={sessionMessage} />} />
      <Route path="/register" element={<RegisterPage />} />
      <Route element={<ProtectedRoute />}>
        <Route path="/dashboard" element={<DashboardPage />} />
        <Route path="/recommendations/*" element={<RecommendationPanel />} />
        <Route path="/playlists" element={<PlaylistsPage />} />
        <Route path="/ratings" element={<RatedTracksPage />} />
      </Route>
      <Route
        path="*"
        element={
          <Navigate to={localStorage.getItem('authToken') ? '/dashboard' : '/login'} replace />
        }
      />
    </Routes>
  )
}

export default App
