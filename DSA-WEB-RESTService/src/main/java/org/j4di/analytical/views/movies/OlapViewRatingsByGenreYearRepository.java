package org.j4di.analytical.views.movies;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
public interface OlapViewRatingsByGenreYearRepository extends JpaRepository<OlapViewRatingsByGenreYear, Long> {
    @Query(value = "SELECT * FROM OLAP_VIEW_RATINGS_BY_GENRE_YEAR", nativeQuery = true)
    List<OlapViewRatingsByGenreYear> getView();
}
