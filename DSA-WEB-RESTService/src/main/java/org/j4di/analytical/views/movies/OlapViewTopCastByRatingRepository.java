package org.j4di.analytical.views.movies;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
public interface OlapViewTopCastByRatingRepository extends JpaRepository<OlapViewTopCastByRating, Long> {
    @Query(value = "SELECT * FROM OLAP_VIEW_TOP_CAST_BY_RATING", nativeQuery = true)
    List<OlapViewTopCastByRating> getView();
}
