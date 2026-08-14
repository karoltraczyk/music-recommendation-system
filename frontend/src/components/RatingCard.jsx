const RATING_OPTIONS = [1, 2, 3, 4, 5]

function RatingCard({ rating, onChange, isUpdating }) {
  const selectId = `saved-rating-${rating.ratingId}`

  return (
    <li className="track-card track-rating-card">
      <div className="track-card-header">
        <strong className="track-title">{rating.trackName}</strong>
        <span className="track-artist">{rating.artist}</span>
      </div>

      <p className="track-meta">Oceniono: {new Date(rating.createdAt).toLocaleString('pl-PL')}</p>

      {rating.previewUrl ? (
        <audio className="track-audio" controls src={rating.previewUrl} preload="none" />
      ) : (
        <p className="audio-placeholder">Brak podglądu audio</p>
      )}

      <label className="rating-field" htmlFor={selectId}>
        <span>Ocena</span>
        <select
          id={selectId}
          value={rating.rating}
          onChange={(event) => onChange(rating.ratingId, Number(event.target.value))}
          disabled={isUpdating}
        >
          {RATING_OPTIONS.map((score) => (
            <option key={score} value={score}>
              {score}
            </option>
          ))}
        </select>
      </label>

      {isUpdating && <p className="form-info compact-message">Zapisywanie...</p>}
    </li>
  )
}

export default RatingCard
