package org.datasource.mongodb.views.movies;

public class MovieProductionCountryView {
    private Long movieId;
    private String countryIso;
    private String countryName;
    public MovieProductionCountryView(Long movieId, String countryIso, String countryName) { this.movieId = movieId; this.countryIso = countryIso; this.countryName = countryName; }
    public Long getMovieId() { return movieId; }
    public String getCountryIso() { return countryIso; }
    public String getCountryName() { return countryName; }
}
