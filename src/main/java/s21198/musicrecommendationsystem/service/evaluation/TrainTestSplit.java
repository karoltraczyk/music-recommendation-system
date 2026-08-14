package s21198.musicrecommendationsystem.service.evaluation;

import lombok.AllArgsConstructor;
import lombok.Getter;
import s21198.musicrecommendationsystem.model.UserTrackInteraction;

import java.util.List;

@Getter
@AllArgsConstructor
public class TrainTestSplit {

    private List<UserTrackInteraction> trainInteractions;
    private List<UserTrackInteraction> testInteractions;
}