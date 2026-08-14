package s21198.musicrecommendationsystem.service.recommendation.contentbased;

import org.springframework.stereotype.Service;
import s21198.musicrecommendationsystem.model.Track;
import s21198.musicrecommendationsystem.model.TrackGenre;
import s21198.musicrecommendationsystem.model.TrackTag;

import java.util.HashMap;
import java.util.Map;

@Service
public class TrackVectorService {

    public Map<String, Double> buildTrackVector(Track track) {
        Map<String, Double> vector = new HashMap<>();

        vector.put("audio:danceability", track.getDanceability() * 1.0);
        vector.put("audio:energy", track.getEnergy() * 1.0);
        vector.put("audio:valence", track.getValence() * 1.0);
        vector.put("audio:acousticness", track.getAcousticness() * 0.8);
        vector.put("audio:instrumentalness", track.getInstrumentalness() * 0.8);
        vector.put("audio:speechiness", track.getSpeechiness() * 0.6);
        vector.put("audio:liveness", track.getLiveness() * 0.4);
        vector.put("audio:tempo", normalizeTempo(track.getTempo()) * 0.7);
        vector.put("audio:loudness", normalizeLoudness(track.getLoudness()) * 0.4);
        vector.put("audio:year", normalizeYear(track.getYear()) * 0.3);
        vector.put("audio:duration", normalizeDuration(track.getDurationMs()) * 0.2);
        vector.put("mode:" + track.getMode(), 0.2);
        vector.put("key:" + track.getKeyValue(), 0.1);
        vector.put("time_signature:" + track.getTimeSignature(), 0.1);
        vector.put("artist:" + track.getArtist(), 0.3);

        for (TrackGenre trackGenre : track.getTrackGenres()) {
            String feature = "genre:" + trackGenre.getGenre().getName();
            vector.put(feature, 1.0);
        }

        for (TrackTag trackTag : track.getTrackTags()) {
            String feature = "tag:" + trackTag.getTag().getName();
            vector.put(feature, 0.6);
        }

        return vector;
    }

    private double normalizeMinMax(double value, double min, double max) {
        if (value < min) {
            value = min;
        }

        if (value > max) {
            value = max;
        }

        return (value - min) / (max - min);
    }

    private double normalizeTempo(Double tempo) {
        if (tempo == null || tempo <= 0.0) {
            return 0.0;
        }

        return normalizeMinMax(tempo, 40.0, 240.0);
    }

    private double normalizeLoudness(Double loudness) {
        if (loudness == null) {
            return 0.0;
        }

        return normalizeMinMax(loudness, -60.0, 0.0);
    }

    private double normalizeYear(Integer year) {
        if (year == null || year <= 0) {
            return 0.0;
        }

        return normalizeMinMax(year.doubleValue(), 1900.0, 2022.0);
    }

    private double normalizeDuration(Integer durationMs) {
        if (durationMs == null || durationMs <= 0) {
            return 0.0;
        }

        return normalizeMinMax(durationMs.doubleValue(), 60_000.0, 600_000.0);
    }
}
