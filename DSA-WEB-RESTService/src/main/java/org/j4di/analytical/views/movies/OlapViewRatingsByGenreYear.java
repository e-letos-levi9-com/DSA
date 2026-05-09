package org.j4di.analytical.views.movies;

import jakarta.persistence.*;
import org.hibernate.annotations.Immutable;

@Entity
@Immutable
@Table(name = "OLAP_VIEW_RATINGS_BY_GENRE_YEAR")
public class OlapViewRatingsByGenreYear {
    @Id private Long id;
    @Column(name = "genre_name") private String genreName;
    @Column(name = "release_year") private String releaseYear;
    @Column(name = "ratings_count") private Long ratingsCount;
    @Column(name = "movies_count") private Long moviesCount;
    @Column(name = "avg_user_rating") private Double avgUserRating;
    @Column(name = "avg_tmdb_vote") private Double avgTmdbVote;
    public Long getId() { return id; }
    public String getGenreName() { return genreName; }
    public String getReleaseYear() { return releaseYear; }
    public Long getRatingsCount() { return ratingsCount; }
    public Long getMoviesCount() { return moviesCount; }
    public Double getAvgUserRating() { return avgUserRating; }
    public Double getAvgTmdbVote() { return avgTmdbVote; }
}
