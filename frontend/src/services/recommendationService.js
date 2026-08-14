import api from '../api/api'

export const startRecommendation = ({ algorithmType, genreIds }) =>
  api.post('/api/recommendations/start', { algorithmType, genreIds })
