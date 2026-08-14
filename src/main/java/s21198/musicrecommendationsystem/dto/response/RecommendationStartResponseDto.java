package s21198.musicrecommendationsystem.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

@Getter
@AllArgsConstructor
public class RecommendationStartResponseDto {

    private boolean calibrationRequired;
    private List<TrackSummaryDto> tracks;
}
