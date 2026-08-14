package s21198.musicrecommendationsystem.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.util.HashSet;
import java.util.Set;


@Getter
@Setter
@Entity
@Table(name = "track")
public class Track {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Integer id;

    @Size(max = 50)
    @NotNull
    @Column(name = "track_id", nullable = false, length = 50)
    private String trackId;

    @Size(max = 50)
    @NotNull
    @Column(name = "spotify_id", nullable = false, length = 50)
    private String spotifyId;

    @Size(max = 255)
    @NotNull
    @Column(name = "name", nullable = false)
    private String name;

    @Size(max = 255)
    @NotNull
    @Column(name = "artist", nullable = false)
    private String artist;

    @Size(max = 500)
    @NotNull
    @Column(name = "preview_url", nullable = false, length = 500)
    private String previewUrl;

    @NotNull
    @Column(name = "year", nullable = false)
    private Integer year;

    @NotNull
    @Column(name = "duration_ms", nullable = false)
    private Integer durationMs;

    @NotNull
    @Column(name = "danceability", nullable = false)
    private Double danceability;

    @NotNull
    @Column(name = "energy", nullable = false)
    private Double energy;

    @NotNull
    @Column(name = "key_value", nullable = false)
    private Integer keyValue;

    @NotNull
    @Column(name = "loudness", nullable = false)
    private Double loudness;

    @NotNull
    @Column(name = "mode", nullable = false, length = 20)
    private String mode;

    @NotNull
    @Column(name = "speechiness", nullable = false)
    private Double speechiness;

    @NotNull
    @Column(name = "acousticness", nullable = false)
    private Double acousticness;

    @NotNull
    @Column(name = "instrumentalness", nullable = false)
    private Double instrumentalness;

    @NotNull
    @Column(name = "liveness", nullable = false)
    private Double liveness;

    @NotNull
    @Column(name = "valence", nullable = false)
    private Double valence;

    @NotNull
    @Column(name = "tempo", nullable = false)
    private Double tempo;

    @NotNull
    @Column(name = "time_signature", nullable = false)
    private Integer timeSignature;

    @OneToMany(mappedBy = "track", fetch = FetchType.LAZY)
    private Set<TrackGenre> trackGenres = new HashSet<>();

    @OneToMany(mappedBy = "track", fetch = FetchType.LAZY)
    private Set<TrackTag> trackTags = new HashSet<>();
}