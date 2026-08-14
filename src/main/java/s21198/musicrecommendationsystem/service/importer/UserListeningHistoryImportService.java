package s21198.musicrecommendationsystem.service.importer;

import com.opencsv.CSVReader;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import s21198.musicrecommendationsystem.model.DatasetUser;
import s21198.musicrecommendationsystem.model.Track;
import s21198.musicrecommendationsystem.model.UserTrackInteraction;
import s21198.musicrecommendationsystem.repository.DatasetUserRepository;
import s21198.musicrecommendationsystem.repository.TrackRepository;
import s21198.musicrecommendationsystem.repository.UserTrackInteractionRepository;

import java.io.BufferedReader;
import java.io.FileReader;
import java.nio.charset.StandardCharsets;
import java.util.*;

@Service
@RequiredArgsConstructor
public class UserListeningHistoryImportService {

    private static final int BATCH_SIZE = 10000;

    private static final int TRACK_ID_INDEX = 0;
    private static final int USER_ID_INDEX = 1;
    private static final int PLAY_COUNT_INDEX = 2;

    private final DatasetUserRepository datasetUserRepository;
    private final TrackRepository trackRepository;
    private final UserTrackInteractionRepository userTrackInteractionRepository;

    @Transactional
    public void importUserListeningHistory(String filePath) {

        Map<String, DatasetUser> userCache = new HashMap<>();
        Map<String, Track> trackCache = new HashMap<>();

        List<UserTrackInteraction> batch = new ArrayList<>(BATCH_SIZE);

        try (
                BufferedReader bufferedReader = new BufferedReader(
                        new FileReader(filePath, StandardCharsets.UTF_8),
                        1024 * 1024
                );

                CSVReader reader = new CSVReader(bufferedReader)
        ) {

            reader.readNext();

            String[] line;

            int processed = 0;

            while ((line = reader.readNext()) != null) {

                String trackId = line[TRACK_ID_INDEX];
                String userId = line[USER_ID_INDEX];
                int playCount = Integer.parseInt(line[PLAY_COUNT_INDEX]);

                DatasetUser user = userCache.computeIfAbsent(
                        userId,
                        id -> datasetUserRepository.findByUserId(id)
                                .orElseGet(() -> {
                                    DatasetUser newUser = new DatasetUser();
                                    newUser.setUserId(id);
                                    return datasetUserRepository.save(newUser);
                                })
                );

                Track track = trackCache.computeIfAbsent(
                        trackId,
                        id -> trackRepository.findByTrackId(id)
                                .orElseThrow(() ->
                                        new IllegalArgumentException(
                                                "Nie znaleziono tracku: " + id
                                        ))
                );

                UserTrackInteraction interaction = new UserTrackInteraction();
                interaction.setUser(user);
                interaction.setTrack(track);
                interaction.setPlayCount(playCount);

                batch.add(interaction);

                if (batch.size() >= BATCH_SIZE) {

                    userTrackInteractionRepository.saveAll(batch);

                    batch.clear();

                    System.out.println("Zaimportowano: " + processed);
                }

                processed++;
            }

            if (!batch.isEmpty()) {
                userTrackInteractionRepository.saveAll(batch);
            }

            System.out.println("Import zakończony. Łącznie rekordów: " + processed);

        } catch (Exception e) {

            throw new RuntimeException(
                    "Błąd importu historii odsłuchań",
                    e
            );
        }
    }
}