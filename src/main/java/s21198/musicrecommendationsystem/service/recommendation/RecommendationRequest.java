package s21198.musicrecommendationsystem.service.recommendation;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

@Getter
@AllArgsConstructor
public class RecommendationRequest {

    private List<Integer> genreIds;
    private int limit;
}
