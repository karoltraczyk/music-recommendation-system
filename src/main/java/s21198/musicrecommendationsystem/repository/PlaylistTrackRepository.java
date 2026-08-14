package s21198.musicrecommendationsystem.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import s21198.musicrecommendationsystem.model.Playlist;
import s21198.musicrecommendationsystem.model.PlaylistTrack;

import java.util.List;

public interface PlaylistTrackRepository extends JpaRepository<PlaylistTrack, Integer> {
    List<PlaylistTrack> findByPlaylistOrderByPositionAsc(Playlist playlist);
}
