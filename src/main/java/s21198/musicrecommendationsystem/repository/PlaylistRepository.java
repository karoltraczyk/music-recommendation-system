package s21198.musicrecommendationsystem.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import s21198.musicrecommendationsystem.model.AppUser;
import s21198.musicrecommendationsystem.model.Playlist;

import java.util.List;

public interface PlaylistRepository extends JpaRepository<Playlist, Integer> {
    List<Playlist> findByAppUserOrderByCreatedAtDesc(AppUser appUser);
}
