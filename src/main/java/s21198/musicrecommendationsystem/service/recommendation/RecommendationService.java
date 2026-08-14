package s21198.musicrecommendationsystem.service.recommendation;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import s21198.musicrecommendationsystem.dto.response.RecommendationStartResponseDto;
import s21198.musicrecommendationsystem.dto.response.TrackSummaryDto;
import s21198.musicrecommendationsystem.model.AppUser;
import s21198.musicrecommendationsystem.repository.AppUserRepository;
import s21198.musicrecommendationsystem.service.TrackMapper;
import s21198.musicrecommendationsystem.service.calibration.CalibrationTrackService;
import s21198.musicrecommendationsystem.service.rating.RatingService;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RecommendationService {

    private final AppUserRepository appUserRepository;
    private final RatingService ratingService;
    private final CalibrationTrackService calibrationTrackService;
    private final TrackMapper trackMapper;

    private final List<RecommendationAlgorithm> algorithms;

    public RecommendationStartResponseDto startRecommendation(
            String email,
            RecommendationAlgorithmType algorithmType,
            List<Integer> genreIds
    ) {
        AppUser user = appUserRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Nie znaleziono użytkownika"
                ));

        calibrationTrackService.validateGenreIds(genreIds);

        if (!ratingService.hasEnoughPositiveRatings(email, genreIds)) {

            List<TrackSummaryDto> calibrationTracks =
                    calibrationTrackService.getCalibrationTracks(email, genreIds);

            return new RecommendationStartResponseDto(
                    true,
                    calibrationTracks
            );
        }

        RecommendationAlgorithm algorithm = findAlgorithm(algorithmType);

        List<ScoredTrack> recommendations = algorithm.recommend(
                user,
                new RecommendationRequest(genreIds, 10)
        );

        List<TrackSummaryDto> tracks = recommendations.stream()
                .map(ScoredTrack::getTrack)
                .map(trackMapper::toSummaryDto)
                .toList();

        return new RecommendationStartResponseDto(
                false,
                tracks
        );
    }

    private RecommendationAlgorithm findAlgorithm(RecommendationAlgorithmType type) {
        return algorithms.stream()
                .filter(algorithm -> algorithm.getType() == type)
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Nieobsługiwany algorytm rekomendacji"
                ));
    }

}
