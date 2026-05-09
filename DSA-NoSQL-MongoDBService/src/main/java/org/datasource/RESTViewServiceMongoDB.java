package org.datasource;

import org.datasource.mongodb.views.movies.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

/* MongoDB Movies Access Model
   Base URL: http://localhost:8093/DSA-NoSQL-MongoDBService/rest/movies
*/
@RestController
@RequestMapping("/movies")
public class RESTViewServiceMongoDB {
    private static final Logger logger = Logger.getLogger(RESTViewServiceMongoDB.class.getName());
    @Autowired private MovieMongoRepository movieRepository;

    @GetMapping(value = "/ping", produces = MediaType.TEXT_PLAIN_VALUE)
    public String pingDataSource() {
        logger.info(">>>> DSA-NoSQL-MongoDBService Movies REST is Up!");
        return "Ping response from MongoDB Movies Access Model";
    }

    @GetMapping(value = {"", "/MovieMongoView", "/MoviesMongoView", "/movies"}, produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public List<MovieMongoDocument> getMovies(@RequestParam(required = false) Integer limit) {
        if (limit != null && limit > 0) {
            logger.info("Fetching movies with limit: " + limit);
            return movieRepository.findAll().stream().limit(limit).toList();
        }
        return movieRepository.findAll();
    }

    @GetMapping(value = {"/MovieGenresView", "/genres"}, produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public List<MovieGenreView> getGenres(@RequestParam(required = false) Integer limit) {
        List<MovieGenreView> result = new ArrayList<>();
        List<MovieMongoDocument> movies = limit != null && limit > 0
            ? movieRepository.findAll().stream().limit(limit).toList()
            : movieRepository.findAll();
        for (MovieMongoDocument movie : movies) {
            if (movie.getGenres() != null) {
                for (NamedItem genre : movie.getGenres()) {
                    result.add(new MovieGenreView(movie.getMovieId(), genre.getId(), genre.getName()));
                }
            }
        }
        return result;
    }

    @GetMapping(value = {"/MovieProductionCompaniesView", "/production-companies"}, produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public List<MovieProductionCompanyView> getProductionCompanies(@RequestParam(required = false) Integer limit) {
        List<MovieProductionCompanyView> result = new ArrayList<>();
        List<MovieMongoDocument> movies = limit != null && limit > 0
            ? movieRepository.findAll().stream().limit(limit).toList()
            : movieRepository.findAll();
        for (MovieMongoDocument movie : movies) {
            if (movie.getProductionCompanies() != null) {
                for (NamedItem company : movie.getProductionCompanies()) {
                    result.add(new MovieProductionCompanyView(movie.getMovieId(), company.getId(), company.getName()));
                }
            }
        }
        return result;
    }

    @GetMapping(value = {"/MovieProductionCountriesView", "/production-countries"}, produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public List<MovieProductionCountryView> getProductionCountries(@RequestParam(required = false) Integer limit) {
        List<MovieProductionCountryView> result = new ArrayList<>();
        List<MovieMongoDocument> movies = limit != null && limit > 0
            ? movieRepository.findAll().stream().limit(limit).toList()
            : movieRepository.findAll();
        for (MovieMongoDocument movie : movies) {
            if (movie.getProductionCountries() != null) {
                for (CountryItem country : movie.getProductionCountries()) {
                    result.add(new MovieProductionCountryView(movie.getMovieId(), country.getIso31661(), country.getName()));
                }
            }
        }
        return result;
    }
}
