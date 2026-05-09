package org.datasource.springdata.movies;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MovieOracleViewRepository extends JpaRepository<MovieOracleView, Long> {
}
