package s21198.musicrecommendationsystem.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import s21198.musicrecommendationsystem.model.Track;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface TrackRepository extends JpaRepository<Track, Integer> {
    Optional<Track> findFirstByTrackIdOrSpotifyId(String trackId, String spotifyId);
  
    Optional<Track> findByTrackId(String trackId);

    @Query(value = """
            SELECT t.*
            FROM Track t
            JOIN Track_Genre tg ON tg.Track_Id = t.Id
            LEFT JOIN User_Track_Interaction uti ON uti.Track_Id = t.Id
            WHERE tg.Genre_Id = :genreId
            AND NOT EXISTS (
                SELECT 1
                FROM User_Rating ur
                WHERE ur.Track_Id = t.Id
                AND ur.App_User_Id = :appUserId
            )
            GROUP BY t.Id
            ORDER BY COALESCE(SUM(uti.Play_Count), 0) DESC
            LIMIT :limit
            """, nativeQuery = true)
    List<Track> findTopPopularUnratedTracksByGenre(
            @Param("appUserId") Integer appUserId,
            @Param("genreId") Integer genreId,
            @Param("limit") int limit
    );

    @Query("""
        SELECT DISTINCT t
        FROM Track t
        JOIN t.trackGenres tg
        WHERE tg.genre.id IN :genreIds
        AND t.id NOT IN :excludedTrackIds
        """)
    List<Track> findCandidateTracksByGenresExcludingIds(
            @Param("genreIds") List<Integer> genreIds,
            @Param("excludedTrackIds") Collection<Integer> excludedTrackIds
    );

    @Query("""
        select distinct track
        from Track track
        where track.id not in :excludedTrackIds
        """)
    List<Track> findCandidateTracksExcludingIds(
            @Param("excludedTrackIds") Collection<Integer> excludedTrackIds
    );
}
