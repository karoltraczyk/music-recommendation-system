package s21198.musicrecommendationsystem.service.rating;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import s21198.musicrecommendationsystem.dto.request.RatingRequestDto;
import s21198.musicrecommendationsystem.dto.response.RatingsResponseDto;
import s21198.musicrecommendationsystem.model.AppUser;
import s21198.musicrecommendationsystem.model.Track;
import s21198.musicrecommendationsystem.model.UserRating;
import s21198.musicrecommendationsystem.repository.AppUserRepository;
import s21198.musicrecommendationsystem.repository.TrackRepository;
import s21198.musicrecommendationsystem.repository.UserRatingRepository;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RatingService {

    private final AppUserRepository appUserRepository;
    private final UserRatingRepository userRatingRepository;
    private final TrackRepository trackRepository;

    private static final int MIN_POSITIVE_RATINGS = 3;
    private static final int POSITIVE_RATING_THRESHOLD = 4;

    public List<RatingsResponseDto> getRatings(String email) {
        AppUser user = appUserRepository.findByEmail(email).orElseThrow();

        return userRatingRepository.findByAppUserOrderByCreatedAtDesc(user).stream()
                .map(rating -> new RatingsResponseDto(
                        rating.getId(),
                        rating.getTrack().getId(),
                        rating.getTrack().getName(),
                        rating.getTrack().getArtist(),
                        rating.getTrack().getPreviewUrl(),
                        rating.getRating(),
                        rating.getCreatedAt()
                ))
                .toList();
    }

    @Transactional
    public void saveRatings(String email, List<RatingRequestDto> ratings) {
        AppUser user = appUserRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Nie znaleziono użytkownika"));

        for (RatingRequestDto dto : ratings) {
            if (dto.getRating() < 1 || dto.getRating() > 5) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Ocena musi być w zakresie od 1 do 5");
            }

            Track track = trackRepository.findById(dto.getTrackId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Nie znaleziono utworu"));

            UserRating userRating = userRatingRepository
                    .findByAppUserIdAndTrackId(user.getId(), track.getId())
                    .orElseGet(UserRating::new);

            userRating.setAppUser(user);
            userRating.setTrack(track);
            userRating.setRating(dto.getRating());
            userRating.setCreatedAt(Instant.now());

            userRatingRepository.save(userRating);
        }
    }

    public boolean hasEnoughPositiveRatings(String email, List<Integer> genreIds) {
        AppUser user = appUserRepository.findByEmail(email).orElseThrow();

        int positiveRatingsCount = userRatingRepository
                .countPositiveRatingsByUserAndGenres(
                        user.getId(),
                        genreIds,
                        POSITIVE_RATING_THRESHOLD
                );

        return positiveRatingsCount >= MIN_POSITIVE_RATINGS;
    }

    public void updateRating(String email, Integer ratingId, Integer rating) {
        AppUser user = appUserRepository.findByEmail(email).orElseThrow();
        UserRating userRating = userRatingRepository.findById(ratingId).orElseThrow();

        if (!userRating.getAppUser().getId().equals(user.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Brak dostępu do oceny");
        }

        userRating.setRating(rating);
        userRating.setCreatedAt(Instant.now());

        userRatingRepository.save(userRating);
    }
}
