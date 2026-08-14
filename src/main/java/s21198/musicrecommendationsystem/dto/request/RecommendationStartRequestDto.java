package s21198.musicrecommendationsystem.dto.request;

import lombok.Getter;
import lombok.Setter;
import s21198.musicrecommendationsystem.service.recommendation.RecommendationAlgorithmType;

import java.util.List;

@Getter
@Setter
public class RecommendationStartRequestDto {

    private RecommendationAlgorithmType algorithmType;

    private List<Integer> genreIds;
}
