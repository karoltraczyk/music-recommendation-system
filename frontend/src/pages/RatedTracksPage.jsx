import { useEffect, useState } from 'react'
import { getApiErrorMessage } from '../api/api'
import Navbar from '../components/Navbar'
import RatingCard from '../components/RatingCard'
import { getMyRatings, updateRating } from '../services/ratingService'
import { uniqueRatingsByTrackId } from '../utils/tracks'

function RatedTracksPage() {
  const [ratings, setRatings] = useState([])
  const [message, setMessage] = useState('')
  const [error, setError] = useState('')
  const [isLoading, setIsLoading] = useState(true)
  const [updatingId, setUpdatingId] = useState(null)

  useEffect(() => {
    getMyRatings()
      .then((response) => setRatings(uniqueRatingsByTrackId(response.data)))
      .catch((requestError) => {
        setError(getApiErrorMessage(requestError, 'Nie udało się pobrać ocen.'))
      })
      .finally(() => setIsLoading(false))
  }, [])

  const handleChange = async (ratingId, rating) => {
    setMessage('')
    setError('')
    setUpdatingId(ratingId)

    try {
      await updateRating(ratingId, rating)
      setRatings((previous) =>
        previous.map((item) => (item.ratingId === ratingId ? { ...item, rating } : item))
      )
      setMessage('Ocena została zaktualizowana.')
    } catch (requestError) {
      setError(getApiErrorMessage(requestError, 'Nie udało się zaktualizować oceny.'))
    } finally {
      setUpdatingId(null)
    }
  }

  return (
    <main className="app-shell panel-shell">
      <Navbar />
      <section className="panel-card">
        <div className="section-heading">
          <h1>Poprzednio oceniane utwory</h1>
          <p>Przeglądaj historię ocen i aktualizuj wybrane wartości.</p>
        </div>

        {isLoading && <p className="form-info">Ładowanie ocen...</p>}
        {message && <p className="form-info">{message}</p>}
        {error && <p className="form-error">{error}</p>}
        {!isLoading && !error && !ratings.length && (
          <p className="empty-state">Nie masz jeszcze ocenionych utworów.</p>
        )}

        {!!ratings.length && (
          <ul className="track-list">
            {ratings.map((item) => (
              <RatingCard
                key={item.trackId}
                rating={item}
                onChange={handleChange}
                isUpdating={updatingId === item.ratingId}
              />
            ))}
          </ul>
        )}
      </section>
    </main>
  )
}

export default RatedTracksPage
