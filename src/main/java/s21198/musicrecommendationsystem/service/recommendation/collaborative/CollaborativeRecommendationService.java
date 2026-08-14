package s21198.musicrecommendationsystem.service.recommendation.collaborative;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import s21198.musicrecommendationsystem.model.AppUser;
import s21198.musicrecommendationsystem.model.DatasetUser;
import s21198.musicrecommendationsystem.model.Track;
import s21198.musicrecommendationsystem.model.UserRating;
import s21198.musicrecommendationsystem.model.UserTrackInteraction;
import s21198.musicrecommendationsystem.repository.UserRatingRepository;
import s21198.musicrecommendationsystem.repository.UserTrackInteractionRepository;
import s21198.musicrecommendationsystem.service.evaluation.DatasetRecommendationAlgorithm;
import s21198.musicrecommendationsystem.service.evaluation.EvaluationRequest;
import s21198.musicrecommendationsystem.service.recommendation.RecommendationAlgorithm;
import s21198.musicrecommendationsystem.service.recommendation.RecommendationAlgorithmType;
import s21198.musicrecommendationsystem.service.recommendation.RecommendationRequest;
import s21198.musicrecommendationsystem.service.recommendation.ScoredTrack;
import s21198.musicrecommendationsystem.service.recommendation.similarity.JaccardSimilarityService;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CollaborativeRecommendationService implements RecommendationAlgorithm, DatasetRecommendationAlgorithm {

    private static final int POSITIVE_RATING_THRESHOLD = 4;
    private static final int MIN_POSITIVE_RATINGS = 3;
    private static final int MIN_TRAIN_INTERACTIONS = 3;
    private static final int SIMILAR_USERS_LIMIT = 50;

    private final UserRatingRepository userRatingRepository;
    private final UserTrackInteractionRepository userTrackInteractionRepository;
    private final JaccardSimilarityService jaccardSimilarityService;

    @Override
    public RecommendationAlgorithmType getType() {
        return RecommendationAlgorithmType.COLLABORATIVE;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ScoredTrack> recommend(AppUser user, RecommendationRequest request) {
        List<UserRating> positiveRatings = userRatingRepository.findPositiveRatingsByUser(
                user.getId(),
                POSITIVE_RATING_THRESHOLD
        );

        Set<Integer> positiveRatedTrackIds = extractTrackIdsFromRatings(positiveRatings);

        if (positiveRatedTrackIds.size() < MIN_POSITIVE_RATINGS) {
            return List.of();
        }

        Set<Integer> ratedTrackIds = userRatingRepository.findByAppUserId(user.getId())
                .stream()
                .map(rating -> rating.getTrack().getId())
                .collect(Collectors.toSet());

        List<ScoredTrack> recommendations = recommendFromTrackIds(
                positiveRatedTrackIds,
                ratedTrackIds,
                request.getGenreIds(),
                request.getLimit(),
                null
        );

        if (recommendations.isEmpty()
                && request.getGenreIds() != null
                && !request.getGenreIds().isEmpty()) {

            recommendations = recommendFromTrackIds(
                    positiveRatedTrackIds,
                    ratedTrackIds,
                    null,
                    request.getLimit(),
                    null
            );
        }

        return recommendations;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ScoredTrack> recommend(
            DatasetUser datasetUser,
            List<UserTrackInteraction> trainInteractions,
            EvaluationRequest request
    ) {
        if (trainInteractions == null || trainInteractions.size() < MIN_TRAIN_INTERACTIONS) {
            return List.of();
        }

        Set<Integer> trainTrackIds = extractTrackIdsFromInteractions(trainInteractions);

        return recommendFromTrackIds(
                trainTrackIds,
                trainTrackIds,
                request.getGenreIds(),
                request.getLimit(),
                datasetUser.getId()
        );
    }

    private List<ScoredTrack> recommendFromTrackIds(
            Set<Integer> sourceTrackIds,
            Set<Integer> excludedTrackIds,
            List<Integer> genreIds,
            int limit,
            Integer excludedDatasetUserId
    ) {
        if (sourceTrackIds == null || sourceTrackIds.isEmpty() || limit <= 0) {
            return List.of();
        }

        Set<Integer> safeExcludedTrackIds = excludedTrackIds == null
                ? Set.of()
                : excludedTrackIds;

        List<Integer> candidateDatasetUserIds = findCandidateDatasetUserIds(
                sourceTrackIds,
                genreIds,
                excludedDatasetUserId
        );

        if (candidateDatasetUserIds.isEmpty()) {
            return List.of();
        }

        List<UserTrackInteraction> candidateUserInteractions = findCandidateUserInteractions(
                candidateDatasetUserIds,
                genreIds
        );

        if (candidateUserInteractions.isEmpty()) {
            return List.of();
        }

        Map<Integer, List<UserTrackInteraction>> interactionsByDatasetUser =
                groupInteractionsByDatasetUser(candidateUserInteractions);

        List<SimilarDatasetUser> similarDatasetUsers = findSimilarDatasetUsers(
                sourceTrackIds,
                interactionsByDatasetUser
        );

        if (similarDatasetUsers.isEmpty()) {
            return List.of();
        }

        Map<Integer, CandidateTrackScore> candidateScores = calculateCandidateScores(
                similarDatasetUsers,
                interactionsByDatasetUser,
                safeExcludedTrackIds
        );

        return buildFinalRecommendations(candidateScores, limit);
    }

    private Set<Integer> extractTrackIdsFromRatings(List<UserRating> ratings) {
        return ratings.stream()
                .map(rating -> rating.getTrack().getId())
                .collect(Collectors.toSet());
    }

    private Set<Integer> extractTrackIdsFromInteractions(List<UserTrackInteraction> interactions) {
        return interactions.stream()
                .map(interaction -> interaction.getTrack().getId())
                .collect(Collectors.toSet());
    }

    private List<Integer> findCandidateDatasetUserIds(
            Set<Integer> sourceTrackIds,
            List<Integer> genreIds,
            Integer excludedDatasetUserId
    ) {
        List<Integer> candidateDatasetUserIds;

        if (hasGenreFilter(genreIds)) {
            candidateDatasetUserIds = userTrackInteractionRepository
                    .findDatasetUserIdsByTrackIdsAndGenres(
                            sourceTrackIds,
                            genreIds
                    );
        } else {
            candidateDatasetUserIds = userTrackInteractionRepository
                    .findDatasetUserIdsByTrackIds(sourceTrackIds);
        }

        if (excludedDatasetUserId == null) {
            return candidateDatasetUserIds;
        }

        return candidateDatasetUserIds.stream()
                .filter(datasetUserId -> !excludedDatasetUserId.equals(datasetUserId))
                .toList();
    }

    private List<UserTrackInteraction> findCandidateUserInteractions(
            List<Integer> candidateDatasetUserIds,
            List<Integer> genreIds
    ) {
        if (hasGenreFilter(genreIds)) {
            return userTrackInteractionRepository
                    .findInteractionsByDatasetUserIdsAndGenres(
                            candidateDatasetUserIds,
                            genreIds
                    );
        }

        return userTrackInteractionRepository
                .findInteractionsByDatasetUserIds(candidateDatasetUserIds);
    }

    private Map<Integer, List<UserTrackInteraction>> groupInteractionsByDatasetUser(
            List<UserTrackInteraction> interactions
    ) {
        return interactions.stream()
                .collect(Collectors.groupingBy(
                        interaction -> interaction.getUser().getId()
                ));
    }

    private List<SimilarDatasetUser> findSimilarDatasetUsers(
            Set<Integer> sourceTrackIds,
            Map<Integer, List<UserTrackInteraction>> interactionsByDatasetUser
    ) {
        return interactionsByDatasetUser.entrySet()
                .stream()
                .map(entry -> createSimilarDatasetUser(sourceTrackIds, entry))
                .filter(similarUser -> similarUser.getSimilarity() > 0.0)
                .sorted(Comparator.comparingDouble(SimilarDatasetUser::getSimilarity).reversed())
                .limit(SIMILAR_USERS_LIMIT)
                .toList();
    }

    private SimilarDatasetUser createSimilarDatasetUser(
            Set<Integer> sourceTrackIds,
            Map.Entry<Integer, List<UserTrackInteraction>> entry
    ) {
        Integer datasetUserId = entry.getKey();

        Set<Integer> datasetUserTrackIds = extractTrackIdsFromInteractions(entry.getValue());

        double similarity = jaccardSimilarityService.jaccardSimilarity(
                sourceTrackIds,
                datasetUserTrackIds
        );

        return new SimilarDatasetUser(datasetUserId, similarity);
    }

    private Map<Integer, CandidateTrackScore> calculateCandidateScores(
            List<SimilarDatasetUser> similarDatasetUsers,
            Map<Integer, List<UserTrackInteraction>> interactionsByDatasetUser,
            Set<Integer> excludedTrackIds
    ) {
        Map<Integer, CandidateTrackScore> candidateScores = new HashMap<>();

        for (SimilarDatasetUser similarDatasetUser : similarDatasetUsers) {
            List<UserTrackInteraction> interactions = interactionsByDatasetUser.get(
                    similarDatasetUser.getDatasetUserId()
            );

            if (interactions == null || interactions.isEmpty()) {
                continue;
            }

            addScoresFromUserInteractions(
                    interactions,
                    similarDatasetUser.getSimilarity(),
                    excludedTrackIds,
                    candidateScores
            );
        }

        return candidateScores;
    }

    private void addScoresFromUserInteractions(
            List<UserTrackInteraction> interactions,
            double userSimilarity,
            Set<Integer> excludedTrackIds,
            Map<Integer, CandidateTrackScore> candidateScores
    ) {
        for (UserTrackInteraction interaction : interactions) {
            Track track = interaction.getTrack();

            if (track == null) {
                continue;
            }

            Integer trackId = track.getId();

            if (excludedTrackIds.contains(trackId)) {
                continue;
            }

            double scoreToAdd = userSimilarity * calculatePlayCountWeight(interaction.getPlayCount());

            candidateScores.computeIfAbsent(
                    trackId,
                    ignored -> new CandidateTrackScore(track)
            ).addScore(scoreToAdd);
        }
    }

    private List<ScoredTrack> buildFinalRecommendations(
            Map<Integer, CandidateTrackScore> candidateScores,
            int limit
    ) {
        return candidateScores.values()
                .stream()
                .map(CandidateTrackScore::toScoredTrack)
                .filter(scoredTrack -> scoredTrack.getScore() > 0.0)
                .sorted(Comparator.comparingDouble(ScoredTrack::getScore).reversed())
                .limit(limit)
                .toList();
    }

    private boolean hasGenreFilter(List<Integer> genreIds) {
        return genreIds != null && !genreIds.isEmpty();
    }

    private double calculatePlayCountWeight(Integer playCount) {
        if (playCount == null || playCount <= 0) {
            return 1.0;
        }

        return 1.0 + Math.log1p(playCount);
    }

}