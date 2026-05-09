package org.datasource.mongodb.views.movies;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Document(collection = "movies")
public class MovieMongoDocument {
    @Id
    @Field("_id")
    private Long movieId;
    private String title;
    private BigDecimal budget;
    private BigDecimal revenue;
    private Integer runtime;
    @Field("vote_average")
    private BigDecimal voteAverage;
    @Field("vote_count")
    private Long voteCount;
    private BigDecimal popularity;
    @Field("release_date")
    private String releaseDate;
    private String overview;
    private List<NamedItem> genres = new ArrayList<>();
    @Field("production_companies")
    private List<NamedItem> productionCompanies = new ArrayList<>();
    @Field("production_countries")
    private List<CountryItem> productionCountries = new ArrayList<>();

    public Long getMovieId() { return movieId; }
    public void setMovieId(Long movieId) { this.movieId = movieId; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public BigDecimal getBudget() { return budget; }
    public void setBudget(BigDecimal budget) { this.budget = budget; }
    public BigDecimal getRevenue() { return revenue; }
    public void setRevenue(BigDecimal revenue) { this.revenue = revenue; }
    public Integer getRuntime() { return runtime; }
    public void setRuntime(Integer runtime) { this.runtime = runtime; }
    public BigDecimal getVoteAverage() { return voteAverage; }
    public void setVoteAverage(BigDecimal voteAverage) { this.voteAverage = voteAverage; }
    public Long getVoteCount() { return voteCount; }
    public void setVoteCount(Long voteCount) { this.voteCount = voteCount; }
    public BigDecimal getPopularity() { return popularity; }
    public void setPopularity(BigDecimal popularity) { this.popularity = popularity; }
    public String getReleaseDate() { return releaseDate; }
    public void setReleaseDate(String releaseDate) { this.releaseDate = releaseDate; }
    public String getOverview() { return overview; }
    public void setOverview(String overview) { this.overview = overview; }
    public List<NamedItem> getGenres() { return genres; }
    public void setGenres(List<NamedItem> genres) { this.genres = genres; }
    public List<NamedItem> getProductionCompanies() { return productionCompanies; }
    public void setProductionCompanies(List<NamedItem> productionCompanies) { this.productionCompanies = productionCompanies; }
    public List<CountryItem> getProductionCountries() { return productionCountries; }
    public void setProductionCountries(List<CountryItem> productionCountries) { this.productionCountries = productionCountries; }
}
