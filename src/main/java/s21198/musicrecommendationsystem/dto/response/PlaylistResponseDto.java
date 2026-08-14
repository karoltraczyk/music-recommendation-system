package s21198.musicrecommendationsystem.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.Instant;
import java.util.List;

@Data
@AllArgsConstructor
public class PlaylistResponseDto {

    private int id;
    private String name;
    private Instant createdAt;
    private List<TrackSummaryDto> tracks;
}
