package s21198.musicrecommendationsystem.service.calibration;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import s21198.musicrecommendationsystem.dto.response.TrackSummaryDto;
import s21198.musicrecommendationsystem.model.AppUser;
import s21198.musicrecommendationsystem.model.Track;
import s21198.musicrecommendationsystem.repository.AppUserRepository;
import s21198.musicrecommendationsystem.repository.TrackRepository;

import java.util.*;

@Service
@RequiredArgsConstructor
public class CalibrationTrackService {

    private static final int TOP_TRACKS_PER_GENRE = 50;
    private static final int MAX_TRACKS = 10;
    private static final int MAX_TRACKS_PER_ARTIST = 2;

    private final AppUserRepository appUserRepository;
    private final TrackRepository trackRepository;

    public List<TrackSummaryDto> getCalibrationTracks(String email, List<Integer> genreIds) {
        AppUser user = appUserRepository.findByEmail(email).orElseThrow();

        validateGenreIds(genreIds);

        Map<Integer, List<Track>> candidatesByGenres = new LinkedHashMap<>();

        for (Integer genreId : genreIds) {
            List<Track> topTracks = trackRepository.findTopPopularUnratedTracksByGenre(
                    user.getId(),
                    genreId,
                    TOP_TRACKS_PER_GENRE
            );

            List<Track> shuffledTracks = new ArrayList<>(topTracks);
            Collections.shuffle(shuffledTracks);

            List<Track> limitedTracks = limitTracksByArtist(shuffledTracks);

            candidatesByGenres.put(genreId, limitedTracks);
        }

        List<Track> selectedTracks = selectTracksFromGenres(candidatesByGenres);

        return selectedTracks.stream()
                .map(track -> new TrackSummaryDto(
                        track.getId(),
                        track.getName(),
                        track.getArtist(),
                        track.getPreviewUrl()
                ))
                .toList();
    }

    public void validateGenreIds(List<Integer> genreIds) {
        if (genreIds == null || genreIds.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Brak wybranych gatunków");
        }

        if (genreIds.size() > 3) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Wybierz maksymalnie 3 gatunki");
        }
    }

    private List<Track> limitTracksByArtist(List<Track> tracks) {
        List<Track> result = new ArrayList<>();
        Map<String, Integer> artistCount = new HashMap<>();

        for (Track track : tracks) {
            if (result.size() >= 10) {
                break;
            }

            String artist = track.getArtist();
            int count = artistCount.getOrDefault(artist, 0);

            if (count < MAX_TRACKS_PER_ARTIST) {
                result.add(track);
                artistCount.put(artist, count + 1);
            }
        }

        return result;
    }

    private List<Track> selectTracksFromGenres(Map<Integer, List<Track>> candidatesByGenres) {
        List<Track> selectedTracks = new ArrayList<>();
        Set<Integer> selectedTracksIds = new HashSet<>();

        List<List<Track>> genreTrackLists = new ArrayList<>(candidatesByGenres.values());

        int genreCount = genreTrackLists.size();
        int[] limits = getLimitsForGenres(genreCount);

        for (int i = 0; i < genreCount; i++) {
            List<Track> genreTracks = genreTrackLists.get(i);
            int limit = limits[i];

            int addedFromThisGenre = 0;
            for (Track track : genreTracks) {
                if (selectedTracks.size() >= MAX_TRACKS) {
                    return selectedTracks;
                }

                if (addedFromThisGenre >= limit) {
                    break;
                }

                if (selectedTracksIds.add(track.getId())) {
                    selectedTracks.add(track);
                    addedFromThisGenre++;
                }
            }
        }

        return selectedTracks;
    }

    private int[] getLimitsForGenres(int genreCount) {
        return switch (genreCount) {
            case 1 -> new int[]{10};
            case 2 -> new int[]{5, 5};
            case 3 -> new int[]{4, 3, 3};
            default -> throw new IllegalArgumentException("Liczba gatunków musi być od 1 do 3");
        };
    }
}
