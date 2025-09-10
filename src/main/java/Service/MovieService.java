package Service;

import DTO.MovieAPIResponseDTO;
import DTO.MovieInfoDTO;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import lombok.Data;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Data
public class MovieService {
    public MovieInfoDTO getMovieInfoDTO(int id) {
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        MovieInfoDTO movieInfoDTO = null;
        String baseURL = "https://api.themoviedb.org/3/movie/";
        String apiKey = System.getenv("API_KEY");
        try {
            // Create an HttpClient instance
            HttpClient client = HttpClient.newHttpClient();

            // Create a request
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(new URI(baseURL + id + "?api_key=" + apiKey))
                    .GET()
                    .build();

            // Send the request and get the response
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            // Check the status code and print the response
            if (response.statusCode() == 200) {
                String json =  response.body();
                movieInfoDTO = objectMapper.readValue(json, MovieInfoDTO.class);
                System.out.println(response.body());
            } else {
                System.out.println("GET request failed. Status code: " + response.statusCode());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return movieInfoDTO;
    }

    public List<MovieInfoDTO> getMoviesByRating(double minRating, double maxRating) {
            ObjectMapper objectMapper = new ObjectMapper();
            objectMapper.registerModule(new JavaTimeModule());
            List<MovieInfoDTO> allMovies = new ArrayList<>();

            String baseURL = "https://api.themoviedb.org/3/discover/movie";
            String apiKey = System.getenv("API_KEY");
            try {
                // Create an HttpClient instance
                HttpClient client = HttpClient.newHttpClient();
                int page = 1;
                int totalPages;

                do {
                    String url = String.format(
                            "%s?api_key=%s&vote_average.gte=%s&vote_average.lte=%s&page=%d",
                            baseURL, apiKey, minRating, maxRating, page
                    );

                    // Create a request
                    HttpRequest request = HttpRequest.newBuilder()
                            .uri(new URI(url))
                            .GET()
                            .build();

                    // Send the request and get the response
                    HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

                    // Check the status code and print the response
                    if (response.statusCode() == 200) {
                        MovieAPIResponseDTO apiResponse = objectMapper.readValue(response.body(), MovieAPIResponseDTO.class);
                        allMovies.addAll(apiResponse.getResults());

                        totalPages = apiResponse.getTotalPages();
                        page++;

                        if (page > 3){
                            break;
                        }
                    } else {
                        System.out.println("GET request failed. Status code: " + response.statusCode());
                        break;
                    }
                }while (page <= totalPages);
            } catch (Exception e) {
                e.printStackTrace();
            }
            return allMovies;
        }

    public List<MovieInfoDTO> sortMoviesByReleaseDate(int year) {
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        List<MovieInfoDTO> allMovies = new ArrayList<>();

        String baseURL = "https://api.themoviedb.org/3/discover/movie";
        String apiKey = System.getenv("API_KEY");
        try {
            // Create an HttpClient instance
            HttpClient client = HttpClient.newHttpClient();

            // Build the URL: filter by release year
            String url = String.format("%s?api_key=%s&primary_release_year=%d", baseURL, apiKey, year);
                // Create a request
                HttpRequest request = HttpRequest.newBuilder()
                        .uri(new URI(url))
                        .GET()
                        .build();

                // Send the request and get the response
                HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

                // Check the status code and print the response
                if (response.statusCode() == 200) {
                    MovieAPIResponseDTO apiResponse = objectMapper.readValue(response.body(), MovieAPIResponseDTO.class);
                    allMovies = apiResponse.getResults();

                    allMovies = allMovies.stream()
                            .sorted(Comparator.comparing(MovieInfoDTO::getReleaseDate).reversed())
                            .limit(20)
                            .toList();

                } else {
                    System.out.println("GET request failed. Status code: " + response.statusCode());
                }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return allMovies;
    }
}