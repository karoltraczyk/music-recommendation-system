package s21198.musicrecommendationsystem.service.playlist;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import s21198.musicrecommendationsystem.dto.response.PlaylistResponseDto;
import s21198.musicrecommendationsystem.dto.response.TrackSummaryDto;
import s21198.musicrecommendationsystem.model.AppUser;
import s21198.musicrecommendationsystem.model.Playlist;
import s21198.musicrecommendationsystem.model.PlaylistTrack;
import s21198.musicrecommendationsystem.model.Track;
import s21198.musicrecommendationsystem.repository.AppUserRepository;
import s21198.musicrecommendationsystem.repository.PlaylistRepository;
import s21198.musicrecommendationsystem.repository.PlaylistTrackRepository;
import s21198.musicrecommendationsystem.repository.TrackRepository;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PlaylistService {

    private final PlaylistRepository playlistRepository;
    private final AppUserRepository appUserRepository;
    private final PlaylistTrackRepository playlistTrackRepository;
    private final TrackRepository trackRepository;

    public List<PlaylistResponseDto> getPlaylists(String email) {
        AppUser user = appUserRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Nie znaleziono użytkownika"));

        return playlistRepository.findByAppUserOrderByCreatedAtDesc(user)
                .stream()
                .map(this::mapToPlaylistResponseDto)
                .toList();
    }

    @Transactional
    public void savePlaylist(String email, String playlistName, List<Integer> trackIds) {
        AppUser user = appUserRepository.findByEmail(email).orElseThrow();

        Playlist playlist = new Playlist();
        playlist.setAppUser(user);
        playlist.setName(playlistName);
        playlist.setCreatedAt(Instant.now());

        playlistRepository.save(playlist);

        int position = 1;

        for (Integer trackId : trackIds) {
            Track track = trackRepository.findById(trackId).orElseThrow();

            PlaylistTrack playlistTrack = new PlaylistTrack();
            playlistTrack.setPlaylist(playlist);
            playlistTrack.setTrack(track);
            playlistTrack.setPosition(position++);

            playlistTrackRepository.save(playlistTrack);
        }
    }

    private PlaylistResponseDto mapToPlaylistResponseDto(Playlist playlist) {
        List<TrackSummaryDto> tracks = playlistTrackRepository
                .findByPlaylistOrderByPositionAsc(playlist)
                .stream()
                .map(playlistTrack -> {
                    Track track = playlistTrack.getTrack();

                    return new TrackSummaryDto(
                            track.getId(),
                            track.getName(),
                            track.getArtist(),
                            track.getPreviewUrl()
                    );
                })
                .toList();

        return new PlaylistResponseDto(
                playlist.getId(),
                playlist.getName(),
                playlist.getCreatedAt(),
                tracks
        );
    }
}
