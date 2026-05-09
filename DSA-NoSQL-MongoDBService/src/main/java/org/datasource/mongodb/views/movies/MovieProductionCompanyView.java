package org.datasource.mongodb.views.movies;

public class MovieProductionCompanyView {
    private Long movieId;
    private Long companyId;
    private String companyName;
    public MovieProductionCompanyView(Long movieId, Long companyId, String companyName) { this.movieId = movieId; this.companyId = companyId; this.companyName = companyName; }
    public Long getMovieId() { return movieId; }
    public Long getCompanyId() { return companyId; }
    public String getCompanyName() { return companyName; }
}
