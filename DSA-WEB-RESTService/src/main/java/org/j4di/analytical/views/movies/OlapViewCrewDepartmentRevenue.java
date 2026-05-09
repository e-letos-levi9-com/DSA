package org.j4di.analytical.views.movies;

import jakarta.persistence.*;
import org.hibernate.annotations.Immutable;

@Entity
@Immutable
@Table(name = "OLAP_VIEW_CREW_DEPARTMENT_REVENUE")
public class OlapViewCrewDepartmentRevenue {
    @Id private Long id;
    private String department;
    private String job;
    @Column(name = "movies_count") private Long moviesCount;
    @Column(name = "total_revenue") private Double totalRevenue;
    @Column(name = "avg_tmdb_vote") private Double avgTmdbVote;
    @Column(name = "avg_user_rating") private Double avgUserRating;
    public Long getId() { return id; }
    public String getDepartment() { return department; }
    public String getJob() { return job; }
    public Long getMoviesCount() { return moviesCount; }
    public Double getTotalRevenue() { return totalRevenue; }
    public Double getAvgTmdbVote() { return avgTmdbVote; }
    public Double getAvgUserRating() { return avgUserRating; }
}
