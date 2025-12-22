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
            for (String producer : parseProducers(movie.getProducers())) {
                producerYears.computeIfAbsent(producer, k -> new ArrayList<>()).add(movie.getYear());
            }
        }

        List<ProducerIntervalDTO> minIntervals = new ArrayList<>();
        List<ProducerIntervalDTO> maxIntervals = new ArrayList<>();
        int minInterval = Integer.MAX_VALUE;
        int maxInterval = Integer.MIN_VALUE;

        for (Map.Entry<String, List<Integer>> entry : producerYears.entrySet()) {
            List<Integer> years = entry.getValue();
            if (years.size() < 2) continue;

            Collections.sort(years);
            String producer = entry.getKey();

            for (int i = 0; i < years.size() - 1; i++) {
                int previousWin = years.get(i);
                int followingWin = years.get(i + 1);
                int interval = followingWin - previousWin;

                ProducerIntervalDTO dto = new ProducerIntervalDTO(producer, interval, previousWin, followingWin);

                if (interval < minInterval) {
                    minInterval = interval;
                    minIntervals.clear();
                    minIntervals.add(dto);
                } else if (interval == minInterval) {
                    minIntervals.add(dto);
                }

                if (interval > maxInterval) {
                    maxInterval = interval;
                    maxIntervals.clear();
                    maxIntervals.add(dto);
                } else if (interval == maxInterval) {
                    maxIntervals.add(dto);
                }
            }
        }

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
