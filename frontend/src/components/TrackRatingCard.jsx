const RATING_OPTIONS = [1, 2, 3, 4, 5]

function TrackRatingCard({ track, rating, onRate }) {
  const selectId = `rating-${track.id}`

  return (
    <li className="track-card track-rating-card">
      <div className="track-card-header">
        <strong className="track-title">{track.name}</strong>
        <span className="track-artist">{track.artist}</span>
      </div>

      {track.previewUrl ? (
        <audio className="track-audio" controls src={track.previewUrl} preload="none" />
      ) : (
        <p className="audio-placeholder">Brak podglądu audio</p>
      )}

      <label className="rating-field" htmlFor={selectId}>
        <span>Ocena</span>
        <select
          id={selectId}
          value={rating ?? ''}
          onChange={(event) => onRate(track.id, Number(event.target.value))}
        >
          <option value="">Wybierz</option>
          {RATING_OPTIONS.map((score) => (
            <option key={score} value={score}>
              {score}
            </option>
          ))}
        </select>
      </label>
    </li>
  )
}

export default TrackRatingCard
