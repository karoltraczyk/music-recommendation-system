import api from '../api/api'

export const getGenres = () =>
    api.get('/api/genres')
