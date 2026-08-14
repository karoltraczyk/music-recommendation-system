import TrackRatingCard from '../components/TrackRatingCard'

function TrackRatingPage({ tracks, ratings, onRate, onGenerate, error, info, isLoading }) {
  const ratedCount = Object.keys(ratings).length

  return (
    <section className="flow-section">
      <div className="section-heading">
        <h1>Oceń utwory</h1>
        <p>
          Oceniono {ratedCount} z {tracks.length} utworów. Możesz poprawić ocenę przed wysłaniem
          formularza.
        </p>
      </div>

      {info && <p className="form-info">{info}</p>}
      {error && <p className="form-error">{error}</p>}

      <ul className="track-list">
        {tracks.map((track) => (
          <TrackRatingCard
            key={track.id}
            track={track}
            rating={ratings[track.id]}
            onRate={onRate}
          />
        ))}
      </ul>

      <div className="form-actions">
        <button
          type="button"
          disabled={isLoading || ratedCount < tracks.length}
          onClick={onGenerate}
        >
          {isLoading ? 'Generowanie...' : 'Wygeneruj playlistę'}
        </button>
      </div>
    </section>
  )
}

export default TrackRatingPage
