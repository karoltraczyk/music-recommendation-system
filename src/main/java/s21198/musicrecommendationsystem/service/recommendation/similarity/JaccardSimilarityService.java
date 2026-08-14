package s21198.musicrecommendationsystem.service.recommendation.similarity;

import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class JaccardSimilarityService {

    public double jaccardSimilarity(
            Collection<Integer> firstTrackIds,
            Collection<Integer> secondTrackIds
    ) {
        if (firstTrackIds == null || secondTrackIds == null) {
            return 0.0;
        }

        Set<Integer> firstSet = firstTrackIds.stream()
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        Set<Integer> secondSet = secondTrackIds.stream()
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        if (firstSet.isEmpty() || secondSet.isEmpty()) {
            return 0.0;
        }

        Set<Integer> intersection = new HashSet<>(firstSet);
        intersection.retainAll(secondSet);

        Set<Integer> union = new HashSet<>(firstSet);
        union.addAll(secondSet);

        return (double) intersection.size() / union.size();
    }
}