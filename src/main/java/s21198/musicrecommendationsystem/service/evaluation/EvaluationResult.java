package s21198.musicrecommendationsystem.service.evaluation;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

@Getter
@AllArgsConstructor
public class EvaluationResult {

    private int limit;

    private int evaluatedUsersCount;

    private double trainRatio;

    private List<AlgorithmEvaluationResult> algorithmResults;
}