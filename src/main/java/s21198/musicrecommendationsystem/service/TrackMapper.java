package s21198.musicrecommendationsystem.service;

import org.springframework.stereotype.Component;
import s21198.musicrecommendationsystem.dto.response.TrackSummaryDto;
import s21198.musicrecommendationsystem.model.Track;

@Component
public class TrackMapper {

    public TrackSummaryDto toSummaryDto(Track track) {
        return new TrackSummaryDto(
                track.getId(),
                track.getName(),
                track.getArtist(),
                track.getPreviewUrl()
        );
    }

}
