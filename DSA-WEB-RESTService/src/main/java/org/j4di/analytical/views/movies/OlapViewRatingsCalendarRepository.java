package org.j4di.analytical.views.movies;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
public interface OlapViewRatingsCalendarRepository extends JpaRepository<OlapViewRatingsCalendar, Long> {
    @Query(value = "SELECT * FROM OLAP_VIEW_RATINGS_CALENDAR", nativeQuery = true)
    List<OlapViewRatingsCalendar> getView();
}
