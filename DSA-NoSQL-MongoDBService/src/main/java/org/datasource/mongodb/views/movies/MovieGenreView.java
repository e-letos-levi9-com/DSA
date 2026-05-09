package org.datasource.mongodb.views.movies;

public class MovieGenreView {
    private Long movieId;
    private Long genreId;
    private String genreName;
    public MovieGenreView(Long movieId, Long genreId, String genreName) { this.movieId = movieId; this.genreId = genreId; this.genreName = genreName; }
    public Long getMovieId() { return movieId; }
    public Long getGenreId() { return genreId; }
    public String getGenreName() { return genreName; }
}
