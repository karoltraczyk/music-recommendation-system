package s21198.musicrecommendationsystem.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import s21198.musicrecommendationsystem.dto.request.RecommendationStartRequestDto;
import s21198.musicrecommendationsystem.dto.response.RecommendationStartResponseDto;
import s21198.musicrecommendationsystem.service.recommendation.RecommendationService;

@RestController
@RequestMapping("/api/recommendations")
@RequiredArgsConstructor
public class RecommendationController {

    private final RecommendationService recommendationService;

    @PostMapping("/start")
    public RecommendationStartResponseDto startRecommendation(
            @RequestBody RecommendationStartRequestDto recommendationStartRequestDto,
            Authentication authentication
    ) {
        return recommendationService.startRecommendation(
                authentication.getName(),
                recommendationStartRequestDto.getAlgorithmType(),
                recommendationStartRequestDto.getGenreIds()
        );
    }
}