package s21198.musicrecommendationsystem.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import s21198.musicrecommendationsystem.service.evaluation.DatasetEvaluationService;
import s21198.musicrecommendationsystem.service.evaluation.EvaluationRequest;
import s21198.musicrecommendationsystem.service.evaluation.EvaluationResult;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/evaluation")
public class EvaluationController {

    private final DatasetEvaluationService datasetEvaluationService;

    @GetMapping
    public EvaluationResult evaluate(
            @RequestParam(required = false) List<Integer> genreIds,
            @RequestParam(defaultValue = "10") int limit,
            @RequestParam(defaultValue = "10") int maxUsers,
            @RequestParam(defaultValue = "20") int minInteractions,
            @RequestParam(defaultValue = "0.8") double trainRatio
    ) {
        EvaluationRequest request = EvaluationRequest.builder()
                .genreIds(genreIds)
                .limit(limit)
                .maxUsers(maxUsers)
                .minInteractions(minInteractions)
                .trainRatio(trainRatio)
                .build();

        return datasetEvaluationService.evaluate(request);
    }
}