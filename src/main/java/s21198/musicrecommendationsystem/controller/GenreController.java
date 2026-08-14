package s21198.musicrecommendationsystem.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import s21198.musicrecommendationsystem.dto.response.GenreResponseDto;
import s21198.musicrecommendationsystem.service.genre.GenreService;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/genres")
public class GenreController {

    private final GenreService genreService;

    @GetMapping()
    public List<GenreResponseDto> getGenres() {
        return genreService.getGenres();
    }
}
