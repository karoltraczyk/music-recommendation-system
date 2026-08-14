package s21198.musicrecommendationsystem.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class TrackSummaryDto {

    private int id;
    private String name;
    private String artist;
    private String previewUrl;

}
