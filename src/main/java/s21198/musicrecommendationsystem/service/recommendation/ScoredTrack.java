package s21198.musicrecommendationsystem.service.recommendation;

import lombok.AllArgsConstructor;
import lombok.Getter;
import s21198.musicrecommendationsystem.model.Track;

@Getter
@AllArgsConstructor
public class ScoredTrack {

    private Track track;
    private double score;
}
