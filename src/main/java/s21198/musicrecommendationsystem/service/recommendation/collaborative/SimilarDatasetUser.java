package s21198.musicrecommendationsystem.service.recommendation.collaborative;

import lombok.AllArgsConstructor;
import lombok.Getter;


@Getter
@AllArgsConstructor
public class SimilarDatasetUser {

    private Integer datasetUserId;
    private double similarity;
}
