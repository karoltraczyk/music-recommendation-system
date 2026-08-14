package s21198.musicrecommendationsystem.service.evaluation;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import s21198.musicrecommendationsystem.model.DatasetUser;
import s21198.musicrecommendationsystem.model.UserTrackInteraction;
import s21198.musicrecommendationsystem.repository.DatasetUserRepository;
import s21198.musicrecommendationsystem.repository.UserTrackInteractionRepository;
import s21198.musicrecommendationsystem.service.recommendation.RecommendationAlgorithmType;
import s21198.musicrecommendationsystem.service.recommendation.ScoredTrack;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DatasetEvaluationService {

    private final DatasetUserRepository datasetUserRepository;
    private final UserTrackInteractionRepository userTrackInteractionRepository;
    private final TrainTestSplitService trainTestSplitService;
    private final RecommendationMetricsService recommendationMetricsService;
    private final List<DatasetRecommendationAlgorithm> datasetRecommendationAlgorithms;

    @Transactional(readOnly = true)
    public EvaluationResult evaluate(EvaluationRequest request) {
        List<Integer> datasetUserIds = userTrackInteractionRepository
                .findDatasetUserIdsWithMinimumInteractions(request.getMinInteractions())
                .stream()
                .limit(request.getMaxUsers())
                .toList();

        Map<RecommendationAlgorithmType, MetricsAccumulator> accumulators = new EnumMap<>(
                RecommendationAlgorithmType.class
        );

        for (DatasetRecommendationAlgorithm algorithm : datasetRecommendationAlgorithms) {
            accumulators.put(algorithm.getType(), new MetricsAccumulator());
        }

        int evaluatedUsersCount = 0;

        for (Integer datasetUserId : datasetUserIds) {
            DatasetUser datasetUser = datasetUserRepository.findById(datasetUserId)
                    .orElse(null);

            if (datasetUser == null) {
                continue;
            }

            List<UserTrackInteraction> interactions = loadInteractionsForEvaluation(
                    datasetUserId,
                    request
            );

            if (interactions.size() < request.getMinInteractions()) {
                continue;
            }

            TrainTestSplit split = trainTestSplitService.split(interactions, request.getTrainRatio(), datasetUserId);

            if (split.getTrainInteractions().isEmpty() || split.getTestInteractions().isEmpty()) {
                continue;
            }

            Set<Integer> relevantTrackIds = split.getTestInteractions()
                    .stream()
                    .map(interaction -> interaction.getTrack().getId())
                    .collect(Collectors.toSet());

            if (relevantTrackIds.isEmpty()) {
                continue;
            }

            for (DatasetRecommendationAlgorithm algorithm : datasetRecommendationAlgorithms) {
                List<ScoredTrack> recommendations = algorithm.recommend(
                        datasetUser,
                        split.getTrainInteractions(),
                        request
                );

                double precision = recommendationMetricsService.precisionAtK(
                        recommendations,
                        relevantTrackIds,
                        request.getLimit()
                );

                double recall = recommendationMetricsService.recallAtK(
                        recommendations,
                        relevantTrackIds,
                        request.getLimit()
                );

                double ndcg = recommendationMetricsService.ndcgAtK(
                        recommendations,
                        relevantTrackIds,
                        request.getLimit()
                );

                accumulators.get(algorithm.getType()).addResult(
                        precision,
                        recall,
                        ndcg
                );
            }

            evaluatedUsersCount++;
        }

        List<AlgorithmEvaluationResult> algorithmResults = new ArrayList<>();

        for (Map.Entry<RecommendationAlgorithmType, MetricsAccumulator> entry : accumulators.entrySet()) {
            RecommendationAlgorithmType algorithmType = entry.getKey();
            MetricsAccumulator accumulator = entry.getValue();

            algorithmResults.add(new AlgorithmEvaluationResult(
                    algorithmType,
                    accumulator.getAveragePrecision(),
                    accumulator.getAverageRecall(),
                    accumulator.getAverageNdcg(),
                    accumulator.getCount()
            ));
        }

        return new EvaluationResult(
                request.getLimit(),
                evaluatedUsersCount,
                request.getTrainRatio(),
                algorithmResults
        );
    }

    private List<UserTrackInteraction> loadInteractionsForEvaluation(Integer datasetUserId, EvaluationRequest request) {
        if (request.getGenreIds() == null || request.getGenreIds().isEmpty()) {
            return userTrackInteractionRepository.findByDatasetUserIdWithTrack(datasetUserId);
        }

        return userTrackInteractionRepository.findByDatasetUserIdAndGenresWithTrack(datasetUserId, request.getGenreIds());
    }

    private static class MetricsAccumulator {

        private double precisionSum = 0.0;
        private double recallSum = 0.0;
        private double ndcgSum = 0.0;
        private int count = 0;

        private void addResult(double precision, double recall, double ndcg) {
            precisionSum += precision;
            recallSum += recall;
            ndcgSum += ndcg;
            count++;
        }

        private double getAveragePrecision() {
            if (count == 0) {
                return 0.0;
            }

            return precisionSum / count;
        }

        private double getAverageRecall() {
            if (count == 0) {
                return 0.0;
            }

            return recallSum / count;
        }

        private double getAverageNdcg() {
            if (count == 0) {
                return 0.0;
            }

            return ndcgSum / count;
        }

        private int getCount() {
            return count;
        }
    }
}