package s21198.musicrecommendationsystem.service.genre;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import s21198.musicrecommendationsystem.dto.response.GenreResponseDto;
import s21198.musicrecommendationsystem.repository.GenreRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class GenreService {

    private final GenreRepository genreRepository;

    public List<GenreResponseDto> getGenres() {
        return genreRepository.findAll()
                .stream()
                .map(genre -> new GenreResponseDto(genre.getId(), genre.getName()))
                .toList();
    }
}
