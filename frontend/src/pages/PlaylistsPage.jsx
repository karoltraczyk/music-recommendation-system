import { useEffect, useState } from 'react'
import { getApiErrorMessage } from '../api/api'
import Navbar from '../components/Navbar'
import PlaylistCard from '../components/PlaylistCard'
import TrackCard from '../components/TrackCard'
import { getMyPlaylists } from '../services/playlistService'
import { uniqueByTrackId } from '../utils/tracks'

function PlaylistsPage() {
  const [playlists, setPlaylists] = useState([])
  const [selected, setSelected] = useState(null)
  const [error, setError] = useState('')
  const [isLoading, setIsLoading] = useState(true)

  useEffect(() => {
    getMyPlaylists()
      .then((response) => {
        const uniquePlaylists = response.data.map((playlist) => ({
          ...playlist,
          tracks: uniqueByTrackId(playlist.tracks),
        }))

        setPlaylists(uniquePlaylists)
      })
      .catch((requestError) => {
        setError(getApiErrorMessage(requestError, 'Nie udało się pobrać playlist.'))
      })
      .finally(() => setIsLoading(false))
  }, [])

  return (
    <main className="app-shell panel-shell">
      <Navbar />
      <section className="panel-card">
        <div className="section-heading">
          <h1>Twoje playlisty</h1>
          <p>Wybierz zapisaną playlistę, aby zobaczyć listę utworów.</p>
        </div>

        {isLoading && <p className="form-info">Ładowanie playlist...</p>}
        {error && <p className="form-error">{error}</p>}
        {!isLoading && !error && !playlists.length && (
          <p className="empty-state">Nie masz jeszcze zapisanych playlist.</p>
        )}

        {!!playlists.length && (
          <div className="playlist-grid">
            <aside className="playlist-sidebar" aria-label="Lista playlist">
              <ul className="playlist-list">
                {playlists.map((playlist) => (
                  <li key={playlist.id}>
                    <PlaylistCard playlist={playlist} onOpen={setSelected} />
                  </li>
                ))}
              </ul>
            </aside>

            <section className="playlist-details">
              <h2>{selected ? selected.name : 'Wybierz playlistę'}</h2>
              {selected ? (
                <ul className="track-list">
                  {selected.tracks.map((track) => (
                    <TrackCard key={track.id} track={track} />
                  ))}
                </ul>
              ) : (
                <p className="empty-state">
                  Szczegóły playlisty pojawią się po wybraniu pozycji z listy.
                </p>
              )}
            </section>
          </div>
        )}
      </section>
    </main>
  )
}

export default PlaylistsPage
