package org.datasource.csv.ratings;

import java.math.BigDecimal;

public class RatingView {
    private Long userId;
    private Long movieId;
    private BigDecimal rating;
    private Long timestamp;

    public RatingView() {}
    public RatingView(Long userId, Long movieId, BigDecimal rating, Long timestamp) {
        this.userId = userId;
        this.movieId = movieId;
        this.rating = rating;
        this.timestamp = timestamp;
    }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public Long getMovieId() { return movieId; }
    public void setMovieId(Long movieId) { this.movieId = movieId; }
    public BigDecimal getRating() { return rating; }
    public void setRating(BigDecimal rating) { this.rating = rating; }
    public Long getTimestamp() { return timestamp; }
    public void setTimestamp(Long timestamp) { this.timestamp = timestamp; }
}
