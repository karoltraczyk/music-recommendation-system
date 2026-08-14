function TrackCard({ track }) {
  const title = track.name || track.title

  return (
    <li className="track-card">
      <div className="track-card-header">
        <strong className="track-title">{title}</strong>
        <span className="track-artist">{track.artist}</span>
      </div>

      {track.previewUrl ? (
        <audio className="track-audio" controls src={track.previewUrl} preload="none" />
      ) : (
        <p className="audio-placeholder">Brak podglądu audio</p>
      )}
    </li>
  )
}

export default TrackCard
