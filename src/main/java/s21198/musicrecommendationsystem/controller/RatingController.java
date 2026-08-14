package s21198.musicrecommendationsystem.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import s21198.musicrecommendationsystem.dto.request.RatingRequestDto;
import s21198.musicrecommendationsystem.dto.request.UpdateRatingRequestDto;
import s21198.musicrecommendationsystem.dto.response.RatingsResponseDto;
import s21198.musicrecommendationsystem.service.rating.RatingService;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/ratings")
public class RatingController {

    private final RatingService ratingService;

    @GetMapping()
    public List<RatingsResponseDto> getRatings(Authentication authentication) {
        return ratingService.getRatings(authentication.getName());
    }

    @PostMapping()
    public void saveRatings(
            @RequestBody @Valid List<RatingRequestDto> ratings,
            Authentication authentication
    ) {
        ratingService.saveRatings(authentication.getName(), ratings);
    }

    @PutMapping("/{ratingId}")
    public void updateRating(@PathVariable Integer ratingId, @RequestBody @Valid UpdateRatingRequestDto request, Authentication authentication){
        ratingService.updateRating(authentication.getName(), ratingId, request.getRating());
    }
}
