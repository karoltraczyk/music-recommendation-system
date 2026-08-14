import PlaylistPreview from '../components/PlaylistPreview'

function GeneratedPlaylistPage({playlist, playlistName, setPlaylistName,
                                   onSave,  saveError, saveInfo, isSaving,}) {
  const hasTracks = Boolean(playlist.tracks.length)

  return (
    <section className="flow-section">
      <div className="section-heading">
        <h1>Wygenerowana playlista</h1>
        <p>Sprawdź propozycję utworów i zapisz playlistę pod wybraną nazwą.</p>
      </div>

      {saveInfo && <p className="form-info">{saveInfo}</p>}
      {saveError && <p className="form-error">{saveError}</p>}
      {!hasTracks && (
        <p className="form-info">
          Backend nie zwrócił rekomendowanych utworów dla wybranych kryteriów.
        </p>
      )}

      <div className="form-field">
        <label htmlFor="playlist-name">Nazwa playlisty</label>
        <input
          id="playlist-name"
          type="text"
          value={playlistName}
          onChange={(event) => setPlaylistName(event.target.value)}
          required
        />
      </div>

      <PlaylistPreview playlist={{ ...playlist, name: playlistName }} />

      <div className="form-actions">
        <button
          type="button"
          onClick={onSave}
          disabled={isSaving || !playlistName.trim() || !hasTracks}
        >
          {isSaving ? 'Zapisywanie...' : 'Zapisz playlistę'}
        </button>
      </div>
    </section>
  )
}

export default GeneratedPlaylistPage
