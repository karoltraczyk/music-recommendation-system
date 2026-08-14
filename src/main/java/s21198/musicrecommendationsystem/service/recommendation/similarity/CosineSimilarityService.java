package s21198.musicrecommendationsystem.service.recommendation.similarity;

import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;

@Service
public class CosineSimilarityService {

    public double cosineSimilarity(Map<String, Double> vectorA, Map<String, Double> vectorB) {
        Set<String> allFeatures = new HashSet<>();
        allFeatures.addAll(vectorA.keySet());
        allFeatures.addAll(vectorB.keySet());

        double dotProduct = 0.0;
        double normA = 0.0;
        double normB = 0.0;

        for (String feature : allFeatures) {
            double valueA = vectorA.getOrDefault(feature, 0.0);
            double valueB = vectorB.getOrDefault(feature, 0.0);

            dotProduct += valueA * valueB;
            normA += valueA * valueA;
            normB += valueB * valueB;
        }

        if (normA == 0.0 || normB == 0.0) {
            return 0.0;
        }

        return dotProduct / (Math.sqrt(normA) * Math.sqrt(normB));
    }
}
