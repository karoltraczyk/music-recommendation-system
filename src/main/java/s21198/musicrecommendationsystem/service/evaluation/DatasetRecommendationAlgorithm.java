package s21198.musicrecommendationsystem.service.evaluation;

import s21198.musicrecommendationsystem.model.DatasetUser;
import s21198.musicrecommendationsystem.model.UserTrackInteraction;
import s21198.musicrecommendationsystem.service.recommendation.RecommendationAlgorithmType;
import s21198.musicrecommendationsystem.service.recommendation.ScoredTrack;

import java.util.List;

public interface DatasetRecommendationAlgorithm {

    RecommendationAlgorithmType getType();

    List<ScoredTrack> recommend(
            DatasetUser datasetUser,
            List<UserTrackInteraction> trainInteractions,
            EvaluationRequest request
    );
}