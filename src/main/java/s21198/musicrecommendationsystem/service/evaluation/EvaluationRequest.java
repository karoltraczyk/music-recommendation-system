package s21198.musicrecommendationsystem.service.evaluation;

import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
@Builder
public class EvaluationRequest {

    private List<Integer> genreIds;

    @Builder.Default
    private int limit = 10;

    @Builder.Default
    private int maxUsers = 100;

    @Builder.Default
    private int minInteractions = 20;

    @Builder.Default
    private double trainRatio = 0.8;
}