package org.j4di.analytical.views.movies;

import jakarta.persistence.*;
import org.hibernate.annotations.Immutable;

@Entity
@Immutable
@Table(name = "OLAP_VIEW_TOP_CAST_BY_RATING")
public class OlapViewTopCastByRating {
    @Id private Long id;
    @Column(name = "actor_name") private String actorName;
    @Column(name = "movies_count") private Long moviesCount;
    @Column(name = "ratings_count") private Long ratingsCount;
    @Column(name = "avg_user_rating") private Double avgUserRating;
    @Column(name = "avg_tmdb_vote") private Double avgTmdbVote;
    public Long getId() { return id; }
    public String getActorName() { return actorName; }
    public Long getMoviesCount() { return moviesCount; }
    public Long getRatingsCount() { return ratingsCount; }
    public Double getAvgUserRating() { return avgUserRating; }
    public Double getAvgTmdbVote() { return avgTmdbVote; }
}
