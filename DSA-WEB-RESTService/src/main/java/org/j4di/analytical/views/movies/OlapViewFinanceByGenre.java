package org.j4di.analytical.views.movies;

import jakarta.persistence.*;
import org.hibernate.annotations.Immutable;

@Entity
@Immutable
@Table(name = "OLAP_VIEW_FINANCE_BY_GENRE")
public class OlapViewFinanceByGenre {
    @Id private Long id;
    @Column(name = "genre_name") private String genreName;
    @Column(name = "movies_count") private Long moviesCount;
    @Column(name = "total_budget") private Double totalBudget;
    @Column(name = "total_revenue") private Double totalRevenue;
    @Column(name = "total_profit") private Double totalProfit;
    @Column(name = "avg_popularity") private Double avgPopularity;
    public Long getId() { return id; }
    public String getGenreName() { return genreName; }
    public Long getMoviesCount() { return moviesCount; }
    public Double getTotalBudget() { return totalBudget; }
    public Double getTotalRevenue() { return totalRevenue; }
    public Double getTotalProfit() { return totalProfit; }
    public Double getAvgPopularity() { return avgPopularity; }
}
