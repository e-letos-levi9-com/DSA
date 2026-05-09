package org.datasource.springdata.movies;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.io.Serializable;

@Entity
@Table(name = "MOVIES")
public class MovieOracleView implements Serializable {
    @Id
    @Column(name = "MOVIE_ID")
    private Long movieId;

    public MovieOracleView() {}
    public MovieOracleView(Long movieId) { this.movieId = movieId; }
    public Long getMovieId() { return movieId; }
    public void setMovieId(Long movieId) { this.movieId = movieId; }
}
