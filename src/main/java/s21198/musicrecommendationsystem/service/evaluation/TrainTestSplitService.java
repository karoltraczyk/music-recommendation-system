package s21198.musicrecommendationsystem.service.evaluation;

import org.springframework.stereotype.Service;
import s21198.musicrecommendationsystem.model.UserTrackInteraction;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

@Service
public class TrainTestSplitService {

    public TrainTestSplit split(List<UserTrackInteraction> interactions, double trainRatio, long seed) {
        if (interactions == null || interactions.size() < 2) {
            return new TrainTestSplit(List.of(), List.of());
        }

        List<UserTrackInteraction> shuffledInteractions = new ArrayList<>(interactions);
        Collections.shuffle(shuffledInteractions, new Random(seed));

        int trainSize = (int) Math.floor(shuffledInteractions.size() * trainRatio);

        if (trainSize <= 0) {
            trainSize = 1;
        }

        if (trainSize >= shuffledInteractions.size()) {
            trainSize = shuffledInteractions.size() - 1;
        }

        List<UserTrackInteraction> trainInteractions = shuffledInteractions.subList(
                0,
                trainSize
        );

        List<UserTrackInteraction> testInteractions = shuffledInteractions.subList(
                trainSize,
                shuffledInteractions.size()
        );

        return new TrainTestSplit(
                List.copyOf(trainInteractions),
                List.copyOf(testInteractions)
        );
    }
}