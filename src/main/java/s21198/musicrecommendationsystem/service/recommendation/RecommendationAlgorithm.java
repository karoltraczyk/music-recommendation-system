package s21198.musicrecommendationsystem.service.recommendation;

import s21198.musicrecommendationsystem.model.AppUser;

import java.util.List;

public interface RecommendationAlgorithm {

    RecommendationAlgorithmType getType();

    List<ScoredTrack> recommend(AppUser user, RecommendationRequest request);
}
