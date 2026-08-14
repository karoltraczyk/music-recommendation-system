package s21198.musicrecommendationsystem.service.recommendation.contentbased;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import s21198.musicrecommendationsystem.model.Track;
import s21198.musicrecommendationsystem.model.UserRating;
import s21198.musicrecommendationsystem.model.UserTrackInteraction;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class UserProfileService {

    private final TrackVectorService trackVectorService;

    private static final int MIN_PLAY_COUNT_FOR_PROFILE = 2;
    private static final int MIN_PROFILE_INTERACTIONS = 3;

    public Map<String, Double> buildUserProfile(List<UserRating> positiveRatings) {
        Map<String, Double> profile = new HashMap<>();

        double totalWeight = 0.0;

        for (UserRating rating : positiveRatings) {
            Track track = rating.getTrack();

            double ratingWeight = rating.getRating();
            totalWeight += ratingWeight;

            Map<String, Double> trackVector = trackVectorService.buildTrackVector(track);

            for (Map.Entry<String, Double> entry : trackVector.entrySet()) {
                String feature = entry.getKey();
                Double value = entry.getValue();

                profile.merge(feature, value * ratingWeight, Double::sum);
            }
        }

        if (totalWeight > 0) {
            final double normalizationWeight = totalWeight;

            profile.replaceAll((feature, value) -> value / normalizationWeight);
        }

        return profile;
    }

    public Map<String, Double> buildUserProfileFromInteractions(List<UserTrackInteraction> trainInteractions) {
        List<UserTrackInteraction> strongerInteractions = trainInteractions.stream()
                .filter(interaction -> interaction.getPlayCount() != null)
                .filter(interaction -> interaction.getPlayCount() >= MIN_PLAY_COUNT_FOR_PROFILE)
                .toList();

        List<UserTrackInteraction> profileInteractions = strongerInteractions.size() >= MIN_PROFILE_INTERACTIONS
                ? strongerInteractions
                : trainInteractions;

        Map<String, Double> profile = new HashMap<>();
        double totalWeight = 0.0;

        for (UserTrackInteraction interaction : profileInteractions) {
            Track track = interaction.getTrack();

            if (track == null) {
                continue;
            }

            double weight = calculatePlayCountWeight(interaction.getPlayCount());
            Map<String, Double> trackVector = trackVectorService.buildTrackVector(track);

            for (Map.Entry<String, Double> entry : trackVector.entrySet()) {
                profile.merge(
                        entry.getKey(),
                        entry.getValue() * weight,
                        Double::sum
                );
            }

            totalWeight += weight;
        }

        if (totalWeight <= 0.0) {
            return Map.of();
        }

        for (Map.Entry<String, Double> entry : profile.entrySet()) {
            profile.put(entry.getKey(), entry.getValue() / totalWeight);
        }

        return profile;
    }

    private double calculatePlayCountWeight(Integer playCount) {
        if (playCount == null || playCount <= 0) {
            return 1.0;
        }

        return 1.0 + Math.log1p(playCount);
    }
}
