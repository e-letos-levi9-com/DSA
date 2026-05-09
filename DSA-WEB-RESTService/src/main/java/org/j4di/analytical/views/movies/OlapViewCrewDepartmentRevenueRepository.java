package org.j4di.analytical.views.movies;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
public interface OlapViewCrewDepartmentRevenueRepository extends JpaRepository<OlapViewCrewDepartmentRevenue, Long> {
    @Query(value = "SELECT * FROM OLAP_VIEW_CREW_DEPARTMENT_REVENUE", nativeQuery = true)
    List<OlapViewCrewDepartmentRevenue> getView();
}
