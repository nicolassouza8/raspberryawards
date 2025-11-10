package com.outsera.goldenraspberry.service;

import com.outsera.goldenraspberry.dto.AwardsIntervalResponse;
import com.outsera.goldenraspberry.dto.ProducerIntervalDTO;
import com.outsera.goldenraspberry.entity.Movie;
import com.outsera.goldenraspberry.repository.MovieRepository;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class AwardsService {

    private final MovieRepository movieRepository;

    public AwardsService(MovieRepository movieRepository) {
        this.movieRepository = movieRepository;
    }

    public AwardsIntervalResponse getProducerIntervals() {
        List<Movie> winners = movieRepository.findAllWinners();

        Map<String, List<Integer>> producerYears = new HashMap<>();

        for (Movie movie : winners) {
            List<String> producers = parseProducers(movie.getProducers());
            for (String producer : producers) {
                producerYears.computeIfAbsent(producer, k -> new ArrayList<>()).add(movie.getYear());
            }
        }

        List<ProducerIntervalDTO> intervals = new ArrayList<>();

        for (Map.Entry<String, List<Integer>> entry : producerYears.entrySet()) {
            String producer = entry.getKey();
            List<Integer> years = entry.getValue();
            Collections.sort(years);

            if (years.size() < 2) {
                continue;
            }

            for (int i = 0; i < years.size() - 1; i++) {
                int previousWin = years.get(i);
                int followingWin = years.get(i + 1);
                int interval = followingWin - previousWin;

                intervals.add(new ProducerIntervalDTO(producer, interval, previousWin, followingWin));
            }
        }

        if (intervals.isEmpty()) {
            return new AwardsIntervalResponse(new ArrayList<>(), new ArrayList<>());
        }

        int minInterval = intervals.stream()
                .mapToInt(ProducerIntervalDTO::getInterval)
                .min()
                .orElse(0);

        int maxInterval = intervals.stream()
                .mapToInt(ProducerIntervalDTO::getInterval)
                .max()
                .orElse(0);

        List<ProducerIntervalDTO> minIntervals = intervals.stream()
                .filter(i -> i.getInterval() == minInterval)
                .collect(Collectors.toList());

        List<ProducerIntervalDTO> maxIntervals = intervals.stream()
                .filter(i -> i.getInterval() == maxInterval)
                .collect(Collectors.toList());

        return new AwardsIntervalResponse(minIntervals, maxIntervals);
    }

    private List<String> parseProducers(String producersString) {
        if (producersString == null || producersString.trim().isEmpty()) {
            return new ArrayList<>();
        }

        String[] parts = producersString.split(",| and ");
        return Arrays.stream(parts)
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toList());
    }
}
