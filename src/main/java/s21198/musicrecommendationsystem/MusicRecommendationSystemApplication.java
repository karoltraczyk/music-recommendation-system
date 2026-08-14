package s21198.musicrecommendationsystem;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import s21198.musicrecommendationsystem.service.importer.TrackImportService;
import s21198.musicrecommendationsystem.service.importer.UserListeningHistoryImportService;

import java.nio.file.Files;
import java.nio.file.Path;

@SpringBootApplication
public class MusicRecommendationSystemApplication {

    private static final String TRACKS_FILE_PATH = "data/tracks.csv";
    private static final String USER_LISTENING_HISTORY_FILE_PATH = "data/user_listening_history.csv";

    public static void main(String[] args) {
        SpringApplication.run(MusicRecommendationSystemApplication.class, args);
    }

    /* @Bean
    CommandLineRunner run(
            TrackImportService trackImportService,
            UserListeningHistoryImportService userListeningHistoryImportService
    ) {
        return args -> {
           trackImportService.importTracks(TRACKS_FILE_PATH);

            if (Files.exists(Path.of(USER_LISTENING_HISTORY_FILE_PATH))) {
                userListeningHistoryImportService.importUserListeningHistory(USER_LISTENING_HISTORY_FILE_PATH);
            }
        };
    }*/
}
