package s21198.musicrecommendationsystem.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import s21198.musicrecommendationsystem.model.Recommendation;

public interface RecommendationRepository extends JpaRepository<Recommendation, Integer> {
}
