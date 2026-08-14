package s21198.musicrecommendationsystem.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import s21198.musicrecommendationsystem.model.Genre;
import s21198.musicrecommendationsystem.model.Track;
import s21198.musicrecommendationsystem.model.TrackGenre;

public interface TrackGenreRepository extends JpaRepository<TrackGenre, Integer> {
    boolean existsByTrackAndGenre(Track track, Genre genre);
}
