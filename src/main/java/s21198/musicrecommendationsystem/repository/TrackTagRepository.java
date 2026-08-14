package s21198.musicrecommendationsystem.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import s21198.musicrecommendationsystem.model.Tag;
import s21198.musicrecommendationsystem.model.Track;
import s21198.musicrecommendationsystem.model.TrackTag;

public interface TrackTagRepository extends JpaRepository<TrackTag, Integer> {
    boolean existsByTrackAndTag(Track track, Tag tag);
}
