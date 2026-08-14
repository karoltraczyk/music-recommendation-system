package s21198.musicrecommendationsystem.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.Instant;

@Data
@AllArgsConstructor
public class RatingsResponseDto {

    private int ratingId;
    private int trackId;
    private String trackName;
    private String artist;
    private String previewUrl;
    private int rating;
    private Instant createdAt;
}
