import api from '../api/api'

export const getMyRatings = () =>
    api.get('/api/ratings')

export const saveRatings = (ratings) =>
    api.post('/api/ratings', ratings)

export const updateRating = (ratingId, rating) =>
    api.put(`/api/ratings/${ratingId}`, { rating })
