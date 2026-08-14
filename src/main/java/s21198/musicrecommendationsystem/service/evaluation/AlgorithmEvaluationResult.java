package s21198.musicrecommendationsystem.service.evaluation;

import lombok.AllArgsConstructor;
import lombok.Getter;
import s21198.musicrecommendationsystem.service.recommendation.RecommendationAlgorithmType;

@Getter
@AllArgsConstructor
public class AlgorithmEvaluationResult {

    private RecommendationAlgorithmType algorithmType;

    private double precisionAtK;

    private double recallAtK;

    private double ndcgAtK;

    private int evaluatedUsersCount;
}