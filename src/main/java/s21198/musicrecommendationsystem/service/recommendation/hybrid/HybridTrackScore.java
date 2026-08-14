package s21198.musicrecommendationsystem.service.recommendation.hybrid;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import s21198.musicrecommendationsystem.model.Track;
import s21198.musicrecommendationsystem.service.recommendation.ScoredTrack;

@Getter
@RequiredArgsConstructor
public class HybridTrackScore {

    private final Track track;
    private double score = 0.0;

    void addScore(double scoreToAdd) {
        this.score += scoreToAdd;
    }

    ScoredTrack toScoredTrack() {
        return new ScoredTrack(track, score);
    }
}