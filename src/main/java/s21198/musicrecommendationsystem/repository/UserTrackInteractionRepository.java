package s21198.musicrecommendationsystem.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import s21198.musicrecommendationsystem.model.UserTrackInteraction;

import java.util.Collection;
import java.util.List;

public interface UserTrackInteractionRepository extends JpaRepository<UserTrackInteraction, Integer> {

    @Query("""
            select distinct interaction.user.id
            from UserTrackInteraction interaction
            join TrackGenre trackGenre on trackGenre.track.id = interaction.track.id
            where interaction.track.id in :trackIds
            and trackGenre.genre.id in :genreIds
            and interaction.playCount > 0
            """)
    List<Integer> findDatasetUserIdsByTrackIdsAndGenres(
            @Param("trackIds") Collection<Integer> trackIds,
            @Param("genreIds") Collection<Integer> genreIds
    );

    @Query("""
            select distinct interaction
            from UserTrackInteraction interaction
            join fetch interaction.track track
            join TrackGenre trackGenre on trackGenre.track.id = track.id
            where interaction.user.id in :datasetUserIds
            and trackGenre.genre.id in :genreIds
            and interaction.playCount > 0
            """)
    List<UserTrackInteraction> findInteractionsByDatasetUserIdsAndGenres(
            @Param("datasetUserIds") Collection<Integer> datasetUserIds,
            @Param("genreIds") Collection<Integer> genreIds
    );

    @Query("""
            select interaction.user.id
            from UserTrackInteraction interaction
            group by interaction.user.id
            having count(interaction.id) >= :minInteractions
            """)
    List<Integer> findDatasetUserIdsWithMinimumInteractions(
            @Param("minInteractions") long minInteractions
    );

    @Query("""
            select distinct interaction
            from UserTrackInteraction interaction
            join fetch interaction.user
            join fetch interaction.track
            where interaction.user.id = :datasetUserId
            and interaction.playCount > 0
            """)
    List<UserTrackInteraction> findByDatasetUserIdWithTrack(
            @Param("datasetUserId") Integer datasetUserId
    );

    @Query("""
            select distinct interaction
            from UserTrackInteraction interaction
            join fetch interaction.user
            join fetch interaction.track track
            join TrackGenre trackGenre on trackGenre.track.id = track.id
            where interaction.user.id = :datasetUserId
            and trackGenre.genre.id in :genreIds
            and interaction.playCount > 0
            """)
    List<UserTrackInteraction> findByDatasetUserIdAndGenresWithTrack(
            @Param("datasetUserId") Integer datasetUserId,
            @Param("genreIds") Collection<Integer> genreIds
    );

    @Query("""
        select distinct interaction.user.id
        from UserTrackInteraction interaction
        where interaction.track.id in :trackIds
        and interaction.playCount > 0
        """)
    List<Integer> findDatasetUserIdsByTrackIds(
            @Param("trackIds") Collection<Integer> trackIds
    );

    @Query("""
        select distinct interaction
        from UserTrackInteraction interaction
        join fetch interaction.track
        where interaction.user.id in :datasetUserIds
        and interaction.playCount > 0
        """)
    List<UserTrackInteraction> findInteractionsByDatasetUserIds(
            @Param("datasetUserIds") Collection<Integer> datasetUserIds
    );
}