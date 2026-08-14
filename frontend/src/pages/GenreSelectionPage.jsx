import GenreSelector from '../components/GenreSelector'

function GenreSelectionPage({ genres, selectedGenres, toggleGenre, onNext, error, isLoading }) {
  const isGenreListEmpty = !genres.length

  return (
    <section className="flow-section">
      <div className="section-heading">
        <h1>Wybierz gatunki</h1>
        <p>Wybierz od jednego do trzech gatunków.</p>
      </div>

      {error && <p className="form-error">{error}</p>}

      {isGenreListEmpty ? (
        <p className="form-info">Ładowanie gatunków...</p>
      ) : (
        <GenreSelector genres={genres} selectedGenres={selectedGenres} onToggle={toggleGenre} />
      )}

      <div className="form-actions">
        <button type="button" onClick={onNext} disabled={isLoading || isGenreListEmpty}>
          {isLoading ? 'Pobieranie...' : 'Dalej'}
        </button>
      </div>
    </section>
  )
}

export default GenreSelectionPage
