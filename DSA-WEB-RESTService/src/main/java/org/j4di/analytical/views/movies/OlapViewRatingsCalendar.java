package org.j4di.analytical.views.movies;

import jakarta.persistence.*;
import org.hibernate.annotations.Immutable;

@Entity
@Immutable
@Table(name = "OLAP_VIEW_RATINGS_CALENDAR")
public class OlapViewRatingsCalendar {
    @Id private Long id;
    private String year;
    private String month;
    @Column(name = "ratings_count") private Long ratingsCount;
    @Column(name = "users_count") private Long usersCount;
    @Column(name = "movies_count") private Long moviesCount;
    @Column(name = "avg_rating") private Double avgRating;
    public Long getId() { return id; }
    public String getYear() { return year; }
    public String getMonth() { return month; }
    public Long getRatingsCount() { return ratingsCount; }
    public Long getUsersCount() { return usersCount; }
    public Long getMoviesCount() { return moviesCount; }
    public Double getAvgRating() { return avgRating; }
}
