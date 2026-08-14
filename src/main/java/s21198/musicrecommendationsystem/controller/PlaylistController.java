package s21198.musicrecommendationsystem.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import s21198.musicrecommendationsystem.dto.request.SavePlaylistRequestDto;
import s21198.musicrecommendationsystem.dto.response.PlaylistResponseDto;
import s21198.musicrecommendationsystem.service.playlist.PlaylistService;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/playlists")
public class PlaylistController {

    private final PlaylistService playlistService;

    @GetMapping()
    public List<PlaylistResponseDto> getPlaylists(Authentication authentication) {
        return playlistService.getPlaylists(authentication.getName());
    }

    @PostMapping
    public void savePlaylist(
            @RequestBody @Valid SavePlaylistRequestDto request,
            Authentication authentication
    ) {
        playlistService.savePlaylist(
                authentication.getName(),
                request.getPlaylistName(),
                request.getTrackIds()
        );
    }
}
