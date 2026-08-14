const ALGORITHMS = [
  { label: 'Content-based filtering', value: 'CONTENT_BASED' },
  { label: 'Collaborative filtering', value: 'COLLABORATIVE' },
  { label: 'Hybrid recommendation', value: 'HYBRID' },
]

function RecommendationStartPage({ algorithm, setAlgorithm, onNext }) {
  return (
    <section className="flow-section">
      <div className="section-heading">
        <h1>Uzyskaj rekomendacje</h1>
        <p>Wybierz algorytm, a następnie maksymalnie trzy gatunki muzyczne.</p>
      </div>

      <div className="form-field">
        <label htmlFor="algorithm">Algorytm rekomendacji</label>
        <select
          id="algorithm"
          value={algorithm}
          onChange={(event) => setAlgorithm(event.target.value)}
        >
          {ALGORITHMS.map((item) => (
            <option key={item.value} value={item.value}>
              {item.label}
            </option>
          ))}
        </select>
      </div>

      <div className="form-actions">
        <button type="button" onClick={onNext}>
          Wybierz gatunki
        </button>
      </div>
    </section>
  )
}

export default RecommendationStartPage
