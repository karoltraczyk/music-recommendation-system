function PlaylistCard({ playlist, onOpen }) {
  return (
    <button type="button" className="secondary" onClick={() => onOpen(playlist)}>
      {playlist.name}
    </button>
  )
}

export default PlaylistCard
