import api from '../api/api'

export const getMyPlaylists = () =>
    api.get('/api/playlists')

export const savePlaylist = ({ playlistName, trackIds }) =>
  api.post('/api/playlists', { playlistName, trackIds })
