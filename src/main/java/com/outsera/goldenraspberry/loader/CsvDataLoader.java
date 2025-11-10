package com.outsera.goldenraspberry.loader;

import com.outsera.goldenraspberry.entity.Movie;
import com.outsera.goldenraspberry.repository.MovieRepository;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

@Component
public class CsvDataLoader implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(CsvDataLoader.class);

    private final MovieRepository movieRepository;

    @Value("${app.csv.file}")
    private String csvFileName;

    public CsvDataLoader(MovieRepository movieRepository) {
        this.movieRepository = movieRepository;
    }

    @Override
    public void run(String... args) throws Exception {
        logger.info("Loading CSV data from file: {}", csvFileName);

        Resource resource = new ClassPathResource(csvFileName);

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8));
             CSVParser csvParser = new CSVParser(reader,
                     CSVFormat.DEFAULT.builder()
                             .setHeader()
                             .setSkipHeaderRecord(true)
                             .setDelimiter(';')
                             .setTrim(true)
                             .build())) {

            int count = 0;
            for (CSVRecord record : csvParser) {
                Movie movie = new Movie();
                movie.setYear(Integer.parseInt(record.get("year")));
                movie.setTitle(record.get("title"));
                movie.setStudios(record.get("studios"));
                movie.setProducers(record.get("producers"));
                movie.setWinner("yes".equalsIgnoreCase(record.get("winner")));

                movieRepository.save(movie);
                count++;
            }

            logger.info("Successfully loaded {} movies from CSV file", count);
        } catch (Exception e) {
            logger.error("Error loading CSV file: {}", e.getMessage(), e);
            throw e;
        }
    }
}
