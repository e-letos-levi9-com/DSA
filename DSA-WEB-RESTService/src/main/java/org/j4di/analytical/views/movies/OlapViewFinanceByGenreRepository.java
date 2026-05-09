package org.j4di.analytical.views.movies;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
public interface OlapViewFinanceByGenreRepository extends JpaRepository<OlapViewFinanceByGenre, Long> {
    @Query(value = "SELECT * FROM OLAP_VIEW_FINANCE_BY_GENRE", nativeQuery = true)
    List<OlapViewFinanceByGenre> getView();
}
