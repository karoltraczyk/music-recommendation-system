package s21198.musicrecommendationsystem.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import s21198.musicrecommendationsystem.model.AppUser;
import s21198.musicrecommendationsystem.model.UserRating;

import java.util.List;
import java.util.Optional;

public interface UserRatingRepository extends JpaRepository<UserRating, Integer> {
    List<UserRating> findByAppUserOrderByCreatedAtDesc(AppUser appUser);

    Optional<UserRating> findByAppUserIdAndTrackId(Integer appUserId, Integer trackId);

    List<UserRating> findByAppUserId(Integer appUserId);

    @Query(value = """
            SELECT COUNT(DISTINCT ur.Id)
            FROM User_Rating ur
            JOIN Track_Genre tg ON tg.Track_Id = ur.Track_Id
            WHERE ur.App_User_Id = :appUserId
              AND tg.Genre_Id IN (:genreIds)
              AND ur.Rating >= :positiveRatingThreshold
            """, nativeQuery = true)
    int countPositiveRatingsByUserAndGenres(
            @Param("appUserId") Integer appUserId,
            @Param("genreIds") List<Integer> genreIds,
            @Param("positiveRatingThreshold") Integer positiveRatingThreshold
    );

    @Query("""
        SELECT DISTINCT ur
        FROM UserRating ur
        JOIN ur.track t
        JOIN t.trackGenres tg
        WHERE ur.appUser.id = :appUserId
        AND tg.genre.id IN :genreIds
        AND ur.rating >= :positiveRatingThreshold
        """)
    List<UserRating> findPositiveRatingsByUserAndGenres(
            @Param("appUserId") Integer appUserId,
            @Param("genreIds") List<Integer> genreIds,
            @Param("positiveRatingThreshold") Integer positiveRatingThreshold
    );

    @Query("""
        SELECT ur
        FROM UserRating ur
        JOIN FETCH ur.track t
        WHERE ur.appUser.id = :appUserId
          AND ur.rating >= :minRating
        """)
    List<UserRating> findPositiveRatingsByUser(
            @Param("appUserId") Integer appUserId,
            @Param("minRating") Integer minRating
    );
}
