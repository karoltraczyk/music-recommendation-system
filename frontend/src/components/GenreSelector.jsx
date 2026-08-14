function GenreSelector({ genres, selectedGenres, onToggle }) {
  return (
    <ul className="genre-list" aria-label="Lista gatunków muzycznych">
      {genres.map((genre) => {
        const inputId = `genre-${genre.id}`

        return (
          <li key={genre.id} className="genre-item">
            <label className="genre-option" htmlFor={inputId}>
              <span className="genre-name">{genre.name}</span>
              <input
                id={inputId}
                className="genre-checkbox"
                type="checkbox"
                checked={selectedGenres.includes(genre.id)}
                onChange={() => onToggle(genre.id)}
              />
            </label>
          </li>
        )
      })}
    </ul>
  )
}

export default GenreSelector
