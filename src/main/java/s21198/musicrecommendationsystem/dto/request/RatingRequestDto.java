package s21198.musicrecommendationsystem.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RatingRequestDto {
    @NotNull
    private Integer trackId;

    @NotNull
    @Min(1)
    @Max(5)
    private Integer rating;
}
