package s21198.musicrecommendationsystem.service.recommendation.hybrid;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import s21198.musicrecommendationsystem.model.AppUser;
import s21198.musicrecommendationsystem.model.DatasetUser;
import s21198.musicrecommendationsystem.model.Track;
import s21198.musicrecommendationsystem.model.UserTrackInteraction;
import s21198.musicrecommendationsystem.service.evaluation.DatasetRecommendationAlgorithm;
import s21198.musicrecommendationsystem.service.evaluation.EvaluationRequest;
import s21198.musicrecommendationsystem.service.recommendation.RecommendationAlgorithm;
import s21198.musicrecommendationsystem.service.recommendation.RecommendationAlgorithmType;
import s21198.musicrecommendationsystem.service.recommendation.RecommendationRequest;
import s21198.musicrecommendationsystem.service.recommendation.ScoredTrack;
import s21198.musicrecommendationsystem.service.recommendation.collaborative.CollaborativeRecommendationService;
import s21198.musicrecommendationsystem.service.recommendation.contentbased.ContentBasedRecommendationService;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class HybridRecommendationService implements RecommendationAlgorithm, DatasetRecommendationAlgorithm {

    private static final double CONTENT_BASED_WEIGHT = 0.1;
    private static final double COLLABORATIVE_WEIGHT = 0.9;
    private static final int HYBRID_CANDIDATE_MULTIPLIER = 5;

    private final ContentBasedRecommendationService contentBasedRecommendationService;
    private final CollaborativeRecommendationService collaborativeRecommendationService;

    @Override
    public RecommendationAlgorithmType getType() {
        return RecommendationAlgorithmType.HYBRID;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ScoredTrack> recommend(AppUser user, RecommendationRequest request) {
        int finalLimit = request.getLimit();
        int candidateLimit = calculateCandidateLimit(finalLimit);

        RecommendationRequest candidateRequest = copyRecommendationRequestWithLimit(
                request,
                candidateLimit
        );

        List<ScoredTrack> contentBasedRecommendations =
                contentBasedRecommendationService.recommend(user, candidateRequest);

        List<ScoredTrack> collaborativeRecommendations =
                collaborativeRecommendationService.recommend(user, candidateRequest);

        return combineRecommendations(
                contentBasedRecommendations,
                collaborativeRecommendations,
                finalLimit
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<ScoredTrack> recommend(
            DatasetUser datasetUser,
            List<UserTrackInteraction> trainInteractions,
            EvaluationRequest request
    ) {
        int finalLimit = request.getLimit();
        int candidateLimit = calculateCandidateLimit(finalLimit);

        EvaluationRequest candidateRequest = copyEvaluationRequestWithLimit(
                request,
                candidateLimit
        );

        List<ScoredTrack> contentBasedRecommendations =
                contentBasedRecommendationService.recommend(
                        datasetUser,
                        trainInteractions,
                        candidateRequest
                );

        List<ScoredTrack> collaborativeRecommendations =
                collaborativeRecommendationService.recommend(
                        datasetUser,
                        trainInteractions,
                        candidateRequest
                );

        return combineRecommendations(
                contentBasedRecommendations,
                collaborativeRecommendations,
                finalLimit
        );
    }

    private List<ScoredTrack> combineRecommendations(
            List<ScoredTrack> contentBasedRecommendations,
            List<ScoredTrack> collaborativeRecommendations,
            int limit
    ) {
        if (limit <= 0) {
            return List.of();
        }

        if (contentBasedRecommendations.isEmpty() && collaborativeRecommendations.isEmpty()) {
            return List.of();
        }

        if (contentBasedRecommendations.isEmpty()) {
            return normalizeSingleAlgorithmResults(
                    collaborativeRecommendations,
                    limit
            );
        }

        if (collaborativeRecommendations.isEmpty()) {
            return normalizeSingleAlgorithmResults(
                    contentBasedRecommendations,
                    limit
            );
        }

        Map<Integer, HybridTrackScore> hybridScores = new HashMap<>();

        addWeightedScores(
                contentBasedRecommendations,
                CONTENT_BASED_WEIGHT,
                hybridScores
        );

        addWeightedScores(
                collaborativeRecommendations,
                COLLABORATIVE_WEIGHT,
                hybridScores
        );

        return buildFinalRecommendations(hybridScores, limit);
    }

    private void addWeightedScores(
            List<ScoredTrack> recommendations,
            double weight,
            Map<Integer, HybridTrackScore> hybridScores
    ) {
        double maxScore = findMaxScore(recommendations);

        for (ScoredTrack scoredTrack : recommendations) {
            Track track = scoredTrack.getTrack();

            if (track == null) {
                continue;
            }

            double normalizedScore = normalizeScore(
                    scoredTrack.getScore(),
                    maxScore
            );

            double weightedScore = normalizedScore * weight;

            hybridScores.computeIfAbsent(
                    track.getId(),
                    ignored -> new HybridTrackScore(track)
            ).addScore(weightedScore);
        }
    }

    private List<ScoredTrack> normalizeSingleAlgorithmResults(
            List<ScoredTrack> recommendations,
            int limit
    ) {
        double maxScore = findMaxScore(recommendations);

        return recommendations.stream()
                .map(scoredTrack -> new ScoredTrack(
                        scoredTrack.getTrack(),
                        normalizeScore(scoredTrack.getScore(), maxScore)
                ))
                .filter(scoredTrack -> scoredTrack.getTrack() != null)
                .filter(scoredTrack -> scoredTrack.getScore() > 0.0)
                .sorted(Comparator.comparingDouble(ScoredTrack::getScore).reversed())
                .limit(limit)
                .toList();
    }

    private List<ScoredTrack> buildFinalRecommendations(
            Map<Integer, HybridTrackScore> hybridScores,
            int limit
    ) {
        return hybridScores.values()
                .stream()
                .map(HybridTrackScore::toScoredTrack)
                .filter(scoredTrack -> scoredTrack.getScore() > 0.0)
                .sorted(Comparator.comparingDouble(ScoredTrack::getScore).reversed())
                .limit(limit)
                .toList();
    }

    private double findMaxScore(List<ScoredTrack> recommendations) {
        return recommendations.stream()
                .mapToDouble(ScoredTrack::getScore)
                .max()
                .orElse(0.0);
    }

    private double normalizeScore(double score, double maxScore) {
        if (maxScore <= 0.0) {
            return 0.0;
        }

        return score / maxScore;
    }

    private int calculateCandidateLimit(int finalLimit) {
        return finalLimit * HYBRID_CANDIDATE_MULTIPLIER;
    }

    private RecommendationRequest copyRecommendationRequestWithLimit(
            RecommendationRequest request,
            int limit
    ) {
        return new RecommendationRequest(
                request.getGenreIds(),
                limit
        );
    }

    private EvaluationRequest copyEvaluationRequestWithLimit(
            EvaluationRequest request,
            int limit
    ) {
        return EvaluationRequest.builder()
                .genreIds(request.getGenreIds())
                .limit(limit)
                .maxUsers(request.getMaxUsers())
                .minInteractions(request.getMinInteractions())
                .trainRatio(request.getTrainRatio())
                .build();
    }
}