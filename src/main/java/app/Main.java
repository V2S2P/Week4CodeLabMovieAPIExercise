package app;

import DTO.MovieInfoDTO;
import Service.MovieService;

import java.util.List;

public class Main {
    public static void main(String[] args) {
        MovieInfoDTO dto = new MovieInfoDTO();
        MovieService service = new MovieService();

        dto = service.getMovieInfoDTO(139);
        System.out.println(dto);

        List<MovieInfoDTO> topMovies = service.getMoviesByRating(9.7,10.0);
        topMovies.forEach(System.out::println);

        List<MovieInfoDTO> movies = service.sortMoviesByReleaseDate(2023);
        movies.forEach(System.out::println);
    }
}