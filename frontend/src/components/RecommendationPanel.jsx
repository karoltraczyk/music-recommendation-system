import { useEffect, useState } from 'react'
import { Navigate, Route, Routes, useNavigate } from 'react-router-dom'
import { getApiErrorMessage } from '../api/api'
import GeneratedPlaylistPage from '../pages/GeneratedPlaylistPage'
import GenreSelectionPage from '../pages/GenreSelectionPage'
import RecommendationStartPage from '../pages/RecommendationStartPage'
import TrackRatingPage from '../pages/TrackRatingPage'
import { getGenres } from '../services/genreService'
import { savePlaylist } from '../services/playlistService'
import { startRecommendation } from '../services/recommendationService'
import { saveRatings } from '../services/ratingService'
import { uniqueByTrackId } from '../utils/tracks'
import Navbar from './Navbar'

const MAX_GENRES = 3

function RecommendationPanel() {
  const navigate = useNavigate()
  const [algorithm, setAlgorithm] = useState('CONTENT_BASED')
  const [genres, setGenres] = useState([])
  const [selectedGenres, setSelectedGenres] = useState([])
  const [tracksToRate, setTracksToRate] = useState([])
  const [ratings, setRatings] = useState({})
  const [playlist, setPlaylist] = useState(null)
  const [playlistName, setPlaylistName] = useState('')
  const [error, setError] = useState('')
  const [info, setInfo] = useState('')
  const [isLoading, setIsLoading] = useState(false)
  const [isSaving, setIsSaving] = useState(false)

  useEffect(() => {
    getGenres()
      .then((response) => setGenres(response.data))
      .catch((requestError) => {
        setError(getApiErrorMessage(requestError, 'Nie udało się pobrać gatunków.'))
      })
  }, [])

  const resetMessages = () => {
    setError('')
    setInfo('')
  }

  const toggleGenre = (id) => {
    setSelectedGenres((previousGenres) => {
      if (previousGenres.includes(id)) {
        return previousGenres.filter((genreId) => genreId !== id)
      }
      if (previousGenres.length >= MAX_GENRES) {
        setError(`Możesz wybrać maksymalnie ${MAX_GENRES} gatunki.`)
        return previousGenres
      }
      setError('')
      return [...previousGenres, id]
    })
  }

  const showRecommendationResponse = (responseData) => {
    const tracks = uniqueByTrackId(responseData?.tracks)

    if (responseData?.calibrationRequired) {
      setTracksToRate(tracks)
      setRatings({})
      setInfo(
        tracks.length < 10
          ? `Backend zwrócił ${tracks.length} nowych utworów. Oceń wszystkie dostępne utwory.`
          : ''
      )
      navigate('/recommendations/rating')
      return
    }

    setPlaylist({ algorithm, tracks })
    setPlaylistName(
      `Moja playlista ${algorithm.toLowerCase().replaceAll('_', '-')} ${new Date().toLocaleDateString('pl-PL')}`
    )
    navigate('/recommendations/generated-playlist')
  }

  const requestRecommendations = async () => {
    if (!selectedGenres.length) {
      setError('Wybierz przynajmniej jeden gatunek.')
      return
    }

    resetMessages()
    setIsLoading(true)

    try {
      const response = await startRecommendation({
        algorithmType: algorithm,
        genreIds: selectedGenres,
      })
      showRecommendationResponse(response.data)
    } catch (requestError) {
      setError(getApiErrorMessage(requestError, 'Nie udało się rozpocząć rekomendacji.'))
    } finally {
      setIsLoading(false)
    }
  }

  const handleRate = (trackId, rating) => {
    setRatings((previousRatings) => ({ ...previousRatings, [trackId]: rating }))
  }

  const saveCalibrationAndGenerate = async () => {
    const ratingsPayload = tracksToRate.map((track) => ({
      trackId: track.id,
      rating: ratings[track.id],
    }))

    if (!tracksToRate.length || ratingsPayload.some(({ rating }) => !rating)) {
      setError('Oceń wszystkie wyświetlone utwory przed wygenerowaniem playlisty.')
      return
    }

    resetMessages()
    setIsLoading(true)

    try {
      await saveRatings(ratingsPayload)
      const response = await startRecommendation({
        algorithmType: algorithm,
        genreIds: selectedGenres,
      })

      if (response.data?.calibrationRequired) {
        setTracksToRate(uniqueByTrackId(response.data.tracks))
        setRatings({})
        setError(
          'Do wygenerowania rekomendacji content-based lub hybrydowych potrzebne' +
            ' są co najmniej 3 oceny pozytywne (4 lub 5). Oceń kolejne utwory.'
        )
        return
      }

      showRecommendationResponse(response.data)
    } catch (requestError) {
      setError(
        getApiErrorMessage(requestError, 'Nie udało się zapisać' +
            ' ocen lub wygenerować rekomendacji.')
      )
    } finally {
      setIsLoading(false)
    }
  }

  const saveGeneratedPlaylist = async () => {
    if (!playlistName.trim()) {
      setError('Podaj nazwę playlisty.')
      return
    }

    resetMessages()
    setIsSaving(true)

    try {
      await savePlaylist({
        playlistName: playlistName.trim(),
        trackIds: playlist.tracks.map((track) => track.id),
      })
      setInfo('Playlista została zapisana.')
    } catch (requestError) {
      setError(getApiErrorMessage(requestError, 'Nie udało się zapisać playlisty.'))
    } finally {
      setIsSaving(false)
    }
  }

  return (
    <main className="app-shell panel-shell">
      <Navbar />
      <section className="panel-card">
        <Routes>
          <Route
            path="/"
            element={
              <RecommendationStartPage
                algorithm={algorithm}
                setAlgorithm={setAlgorithm}
                onNext={() => navigate('/recommendations/genres')}
              />
            }
          />
          <Route
            path="/genres"
            element={
              <GenreSelectionPage
                genres={genres}
                selectedGenres={selectedGenres}
                toggleGenre={toggleGenre}
                onNext={requestRecommendations}
                error={error}
                isLoading={isLoading}
              />
            }
          />
          <Route
            path="/rating"
            element={
              tracksToRate.length ? (
                <TrackRatingPage
                  tracks={tracksToRate}
                  ratings={ratings}
                  onRate={handleRate}
                  onGenerate={saveCalibrationAndGenerate}
                  error={error}
                  info={info}
                  isLoading={isLoading}
                />
              ) : (
                <Navigate to="/recommendations" replace />
              )
            }
          />
          <Route
            path="/generated-playlist"
            element={
              playlist ? (
                <GeneratedPlaylistPage
                  playlist={playlist}
                  playlistName={playlistName}
                  setPlaylistName={setPlaylistName}
                  onSave={saveGeneratedPlaylist}
                  saveError={error}
                  saveInfo={info}
                  isSaving={isSaving}
                />
              ) : (
                <Navigate to="/recommendations" replace />
              )
            }
          />
        </Routes>
      </section>
    </main>
  )
}

export default RecommendationPanel
