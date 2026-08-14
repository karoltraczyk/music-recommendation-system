package s21198.musicrecommendationsystem.service.importer;

import com.opencsv.CSVReader;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import s21198.musicrecommendationsystem.model.Genre;
import s21198.musicrecommendationsystem.model.Tag;
import s21198.musicrecommendationsystem.model.Track;
import s21198.musicrecommendationsystem.model.TrackGenre;
import s21198.musicrecommendationsystem.model.TrackTag;
import s21198.musicrecommendationsystem.repository.GenreRepository;
import s21198.musicrecommendationsystem.repository.TagRepository;
import s21198.musicrecommendationsystem.repository.TrackGenreRepository;
import s21198.musicrecommendationsystem.repository.TrackRepository;
import s21198.musicrecommendationsystem.repository.TrackTagRepository;

import java.io.FileReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
public class TrackImportService {

    private static final int BATCH_SIZE = 1000;
    private static final int TRACK_ID_INDEX = 0;
    private static final int NAME_INDEX = 1;
    private static final int ARTIST_INDEX = 2;
    private static final int PREVIEW_URL_INDEX = 3;
    private static final int SPOTIFY_ID_INDEX = 4;
    private static final int TAGS_INDEX = 5;
    private static final int GENRE_INDEX = 6;
    private static final int YEAR_INDEX = 7;
    private static final int DURATION_MS_INDEX = 8;
    private static final int DANCEABILITY_INDEX = 9;
    private static final int ENERGY_INDEX = 10;
    private static final int KEY_INDEX = 11;
    private static final int LOUDNESS_INDEX = 12;
    private static final int MODE_INDEX = 13;
    private static final int SPEECHINESS_INDEX = 14;
    private static final int ACOUSTICNESS_INDEX = 15;
    private static final int INSTRUMENTALNESS_INDEX = 16;
    private static final int LIVENESS_INDEX = 17;
    private static final int VALENCE_INDEX = 18;
    private static final int TEMPO_INDEX = 19;
    private static final int TIME_SIGNATURE_INDEX = 20;

    private final TrackRepository trackRepository;
    private final GenreRepository genreRepository;
    private final TagRepository tagRepository;
    private final TrackGenreRepository trackGenreRepository;
    private final TrackTagRepository trackTagRepository;

    private final Map<String, Genre> genreCache = new ConcurrentHashMap<>();
    private final Map<String, Tag> tagCache = new ConcurrentHashMap<>();

    @Transactional
    public void importTracks(String filePath) {
        List<TrackImportRow> batch = new ArrayList<>();

        try (CSVReader reader = new CSVReader(new FileReader(filePath, StandardCharsets.UTF_8))) {
            reader.readNext();

            String[] line;
            while ((line = reader.readNext()) != null) {
                TrackImportRow importRow = createImportRow(line);
                Track existingTrack = findExistingTrack(importRow.track());

                if (existingTrack != null) {
                    importGenresAndTags(existingTrack, importRow.genreNames(), importRow.tagNames(), true);
                    continue;
                }

                TrackImportRow existingBatchRow = findExistingBatchRow(batch, importRow.track());
                if (existingBatchRow != null) {
                    existingBatchRow.genreNames().addAll(importRow.genreNames());
                    existingBatchRow.tagNames().addAll(importRow.tagNames());
                    continue;
                }

                batch.add(importRow);

                if (batch.size() >= BATCH_SIZE) {
                    saveBatch(batch);
                    batch.clear();
                }
            }

            if (!batch.isEmpty()) {
                saveBatch(batch);
            }
        } catch (Exception e) {
            throw new RuntimeException("Nie udało się zaimportować danych z pliku: " + filePath, e);
        }
    }

    private Track findExistingTrack(Track track) {
        return trackRepository.findFirstByTrackIdOrSpotifyId(track.getTrackId(), track.getSpotifyId()).orElse(null);
    }

    private TrackImportRow findExistingBatchRow(List<TrackImportRow> batch, Track track) {
        return batch.stream()
                .filter(importRow -> hasSameTrackIdOrSpotifyId(importRow.track(), track))
                .findFirst()
                .orElse(null);
    }

    private boolean hasSameTrackIdOrSpotifyId(Track firstTrack, Track secondTrack) {
        return Objects.equals(firstTrack.getTrackId(), secondTrack.getTrackId())
                || Objects.equals(firstTrack.getSpotifyId(), secondTrack.getSpotifyId());
    }

    private TrackImportRow createImportRow(String[] line) {
        validateLineLength(line);

        Track track = new Track();

        track.setTrackId(line[TRACK_ID_INDEX]);
        track.setName(line[NAME_INDEX]);
        track.setArtist(line[ARTIST_INDEX]);
        track.setPreviewUrl(line[PREVIEW_URL_INDEX]);
        track.setSpotifyId(line[SPOTIFY_ID_INDEX]);
        track.setYear(parseInteger(line[YEAR_INDEX]));
        track.setDurationMs(parseInteger(line[DURATION_MS_INDEX]));
        track.setDanceability(parseDouble(line[DANCEABILITY_INDEX]));
        track.setEnergy(parseDouble(line[ENERGY_INDEX]));
        track.setKeyValue(parseInteger(line[KEY_INDEX]));
        track.setLoudness(parseDouble(line[LOUDNESS_INDEX]));
        track.setMode(line[MODE_INDEX]);
        track.setSpeechiness(parseDouble(line[SPEECHINESS_INDEX]));
        track.setAcousticness(parseDouble(line[ACOUSTICNESS_INDEX]));
        track.setInstrumentalness(parseDouble(line[INSTRUMENTALNESS_INDEX]));
        track.setLiveness(parseDouble(line[LIVENESS_INDEX]));
        track.setValence(parseDouble(line[VALENCE_INDEX]));
        track.setTempo(parseDouble(line[TEMPO_INDEX]));
        track.setTimeSignature(parseInteger(line[TIME_SIGNATURE_INDEX]));

        return new TrackImportRow(
                track,
                parseSingleValue(line[GENRE_INDEX]),
                parseCommaSeparatedValues(line[TAGS_INDEX])
        );
    }

    private void validateLineLength(String[] line) {
        if (line.length <= TIME_SIGNATURE_INDEX) {
            throw new IllegalArgumentException(
                    "Nieprawidłowy format wiersza CSV. Oczekiwano co najmniej "
                            + (TIME_SIGNATURE_INDEX + 1)
                            + " kolumn, otrzymano "
                            + line.length
            );
        }
    }

    private void saveBatch(List<TrackImportRow> batch) {
        List<Track> tracks = batch.stream()
                .map(TrackImportRow::track)
                .toList();

        trackRepository.saveAllAndFlush(tracks);

        for (TrackImportRow importRow : batch) {
            importGenresAndTags(importRow.track(), importRow.genreNames(), importRow.tagNames(), false);
        }
    }

    private void importGenresAndTags(Track track, Set<String> genreNames, Set<String> tagNames, boolean checkExistingRelations) {
        for (String genreName : genreNames) {
            Genre genre = getOrCreateGenre(genreName);
            if (!checkExistingRelations || !trackGenreRepository.existsByTrackAndGenre(track, genre)) {
                TrackGenre trackGenre = new TrackGenre();
                trackGenre.setTrack(track);
                trackGenre.setGenre(genre);
                trackGenreRepository.save(trackGenre);
            }
        }

        for (String tagName : tagNames) {
            Tag tag = getOrCreateTag(tagName);
            if (!checkExistingRelations || !trackTagRepository.existsByTrackAndTag(track, tag)) {
                TrackTag trackTag = new TrackTag();
                trackTag.setTrack(track);
                trackTag.setTag(tag);
                trackTagRepository.save(trackTag);
            }
        }
    }

    private Genre getOrCreateGenre(String name) {
        return genreCache.computeIfAbsent(name, genreName -> genreRepository.findByName(genreName)
                .orElseGet(() -> {
                    Genre genre = new Genre();
                    genre.setName(genreName);
                    return genreRepository.saveAndFlush(genre);
                }));
    }

    private Tag getOrCreateTag(String name) {
        return tagCache.computeIfAbsent(name, tagName -> tagRepository.findByName(tagName)
                .orElseGet(() -> {
                    Tag tag = new Tag();
                    tag.setName(tagName);
                    return tagRepository.saveAndFlush(tag);
                }));
    }

    private Set<String> parseSingleValue(String value) {
        Set<String> values = new LinkedHashSet<>();
        String normalizedValue = normalize(value);

        if (normalizedValue != null) {
            values.add(normalizedValue);
        }

        return values;
    }

    private Set<String> parseCommaSeparatedValues(String value) {
        Set<String> values = new LinkedHashSet<>();

        if (value == null || value.isBlank()) {
            return values;
        }

        Arrays.stream(value.split(","))
                .map(this::normalize)
                .filter(normalizedValue -> normalizedValue != null)
                .forEach(values::add);

        return values;
    }

    private String normalize(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }

        return value.trim();
    }

    private Integer parseInteger(String value) {
        if (value == null || value.isBlank()) {
            return 0;
        }

        return Integer.parseInt(value);
    }

    private Double parseDouble(String value) {
        if (value == null || value.isBlank()) {
            return 0.0;
        }

        return Double.parseDouble(value);
    }

    private record TrackImportRow(Track track, Set<String> genreNames, Set<String> tagNames) {
    }

}