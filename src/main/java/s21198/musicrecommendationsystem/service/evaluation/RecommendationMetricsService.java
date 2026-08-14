package s21198.musicrecommendationsystem.service.evaluation;

import org.springframework.stereotype.Service;
import s21198.musicrecommendationsystem.service.recommendation.ScoredTrack;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class RecommendationMetricsService {

    public double precisionAtK(List<ScoredTrack> recommendations, Set<Integer> relevantTrackIds, int k) {
        if (recommendations == null || recommendations.isEmpty() || k <= 0) {
            return 0.0;
        }

        List<ScoredTrack> topKRecommendations = recommendations.stream()
                .limit(k)
                .toList();

        if (topKRecommendations.isEmpty()) {
            return 0.0;
        }

        long hits = topKRecommendations.stream()
                .map(scoredTrack -> scoredTrack.getTrack().getId())
                .filter(relevantTrackIds::contains)
                .count();

        return (double) hits / topKRecommendations.size();
    }

    public double recallAtK(List<ScoredTrack> recommendations, Set<Integer> relevantTrackIds, int k) {
        if (
                recommendations == null
                        || recommendations.isEmpty()
                        || relevantTrackIds == null
                        || relevantTrackIds.isEmpty()
                        || k <= 0
        ) {
            return 0.0;
        }

        Set<Integer> recommendedTrackIds = recommendations.stream()
                .limit(k)
                .map(scoredTrack -> scoredTrack.getTrack().getId())
                .collect(HashSet::new, HashSet::add, HashSet::addAll);

        long hits = recommendedTrackIds.stream()
                .filter(relevantTrackIds::contains)
                .count();

        return (double) hits / relevantTrackIds.size();
    }

    public double ndcgAtK(List<ScoredTrack> recommendations, Set<Integer> relevantTrackIds, int k) {
        if (
                recommendations == null
                        || recommendations.isEmpty()
                        || relevantTrackIds == null
                        || relevantTrackIds.isEmpty()
                        || k <= 0
        ) {
            return 0.0;
        }

        double dcg = calculateDcg(recommendations, relevantTrackIds, k);
        double idcg = calculateIdealDcg(relevantTrackIds, k);

        if (idcg == 0.0) {
            return 0.0;
        }

        return dcg / idcg;
    }

    private double calculateDcg(List<ScoredTrack> recommendations, Set<Integer> relevantTrackIds, int k) {
        double dcg = 0.0;

        int limit = Math.min(k, recommendations.size());

        for (int i = 0; i < limit; i++) {
            Integer trackId = recommendations.get(i).getTrack().getId();

            if (relevantTrackIds.contains(trackId)) {
                int position = i + 1;
                dcg += 1.0 / log2(position + 1);
            }
        }

        return dcg;
    }

    private double calculateIdealDcg(Set<Integer> relevantTrackIds, int k) {
        double idcg = 0.0;

        int idealHits = Math.min(k, relevantTrackIds.size());

        for (int i = 0; i < idealHits; i++) {
            int position = i + 1;
            idcg += 1.0 / log2(position + 1);
        }

        return idcg;
    }

    private double log2(double value) {
        return Math.log(value) / Math.log(2);
    }
}