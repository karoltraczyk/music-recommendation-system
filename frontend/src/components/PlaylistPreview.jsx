import TrackCard from './TrackCard'

function PlaylistPreview({ playlist }) {
  if (!playlist) return null

  return (
    <section className="playlist-preview">
      <h2>{playlist.name}</h2>
      {playlist.algorithm && <p>Algorytm: {playlist.algorithm}</p>}
      <ul className="track-list">
        {playlist.tracks.map((track) => (
          <TrackCard key={track.id} track={track} />
        ))}
      </ul>
    </section>
  )
}

export default PlaylistPreview
