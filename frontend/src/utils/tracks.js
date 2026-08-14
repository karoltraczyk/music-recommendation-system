export const uniqueByTrackId = (tracks = []) => {
  const uniqueTracks = new Map()

  tracks.forEach((track) => {
    if (track?.id != null && !uniqueTracks.has(track.id)) {
      uniqueTracks.set(track.id, track)
    }
  })

  return [...uniqueTracks.values()]
}

export const uniqueRatingsByTrackId = (ratings = []) => {
  const uniqueRatings = new Map()

  ratings.forEach((rating) => {
    if (rating?.trackId != null && !uniqueRatings.has(rating.trackId)) {
      uniqueRatings.set(rating.trackId, rating)
    }
  })

  return [...uniqueRatings.values()]
}
