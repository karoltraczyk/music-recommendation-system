package s21198.musicrecommendationsystem.service.recommendation.contentbased;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import s21198.musicrecommendationsystem.model.AppUser;
import s21198.musicrecommendationsystem.model.DatasetUser;
import s21198.musicrecommendationsystem.model.Track;
import s21198.musicrecommendationsystem.model.UserRating;
import s21198.musicrecommendationsystem.model.UserTrackInteraction;
import s21198.musicrecommendationsystem.repository.TrackRepository;
import s21198.musicrecommendationsystem.repository.UserRatingRepository;
import s21198.musicrecommendationsystem.service.evaluation.DatasetRecommendationAlgorithm;
import s21198.musicrecommendationsystem.service.evaluation.EvaluationRequest;
import s21198.musicrecommendationsystem.service.recommendation.RecommendationAlgorithm;
import s21198.musicrecommendationsystem.service.recommendation.RecommendationAlgorithmType;
import s21198.musicrecommendationsystem.service.recommendation.RecommendationRequest;
import s21198.musicrecommendationsystem.service.recommendation.ScoredTrack;
import s21198.musicrecommendationsystem.service.recommendation.similarity.CosineSimilarityService;

import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ContentBasedRecommendationService implements RecommendationAlgorithm, DatasetRecommendationAlgorithm {

    private static final int POSITIVE_RATING_THRESHOLD = 4;

    private final UserRatingRepository userRatingRepository;
    private final TrackRepository trackRepository;
    private final UserProfileService userProfileService;
    private final TrackVectorService trackVectorService;
    private final CosineSimilarityService cosineSimilarityService;

    @Override
    public RecommendationAlgorithmType getType() {
        return RecommendationAlgorithmType.CONTENT_BASED;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ScoredTrack> recommend(AppUser user, RecommendationRequest request) {
        List<UserRating> positiveRatings = userRatingRepository.findPositiveRatingsByUserAndGenres(
                user.getId(),
                request.getGenreIds(),
                POSITIVE_RATING_THRESHOLD
        );

        Map<String, Double> userProfile = userProfileService.buildUserProfile(positiveRatings);

        List<Integer> ratedTrackIds = userRatingRepository.findByAppUserId(user.getId())
                .stream()
                .map(rating -> rating.getTrack().getId())
                .toList();

        return recommendFromProfile(
                userProfile,
                ratedTrackIds,
                request.getGenreIds(),
                request.getLimit()
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<ScoredTrack> recommend(DatasetUser datasetUser, List<UserTrackInteraction> trainInteractions, EvaluationRequest request) {
        if (trainInteractions == null || trainInteractions.isEmpty()) {
            return List.of();
        }

        Map<String, Double> userProfile = userProfileService.buildUserProfileFromInteractions(trainInteractions);

        List<Integer> trainTrackIds = trainInteractions.stream()
                .map(interaction -> interaction.getTrack().getId())
                .toList();

        return recommendFromProfile(
                userProfile,
                trainTrackIds,
                request.getGenreIds(),
                request.getLimit()
        );
    }

    private List<ScoredTrack> recommendFromProfile(
            Map<String, Double> userProfile,
            Collection<Integer> excludedTrackIds,
            List<Integer> genreIds,
            int limit
    ) {
        if (userProfile == null || userProfile.isEmpty()) {
            return List.of();
        }

        Collection<Integer> safeExcludedTrackIds = excludedTrackIds == null || excludedTrackIds.isEmpty()
                ? List.of(-1)
                : excludedTrackIds;

        List<Track> candidates;

        if (genreIds == null || genreIds.isEmpty()) {
            candidates = trackRepository.findCandidateTracksExcludingIds(
                    safeExcludedTrackIds
            );
        } else {
            candidates = trackRepository.findCandidateTracksByGenresExcludingIds(
                    genreIds,
                    safeExcludedTrackIds
            );
        }

        return candidates.stream()
                .map(track -> new ScoredTrack(
                        track,
                        cosineSimilarityService.cosineSimilarity(
                                userProfile,
                                trackVectorService.buildTrackVector(track)
                        )
                ))
                .filter(scoredTrack -> scoredTrack.getScore() > 0.0)
                .sorted(Comparator.comparingDouble(ScoredTrack::getScore).reversed())
                .limit(limit)
                .toList();
    }

}