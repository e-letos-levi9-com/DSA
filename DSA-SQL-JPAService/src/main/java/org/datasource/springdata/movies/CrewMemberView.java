package org.datasource.springdata.movies;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.io.Serializable;

@Entity
@Table(name = "CREW_MEMBERS")
public class CrewMemberView implements Serializable {
    @Id
    @Column(name = "CREW_ID")
    private Long crewId;

    @Column(name = "MOVIE_ID")
    private Long movieId;

    @Column(name = "PERSON_ID")
    private Long personId;

    @Column(name = "DEPARTMENT")
    private String department;

    @Column(name = "JOB")
    private String job;

    public CrewMemberView() {}
    public Long getCrewId() { return crewId; }
    public void setCrewId(Long crewId) { this.crewId = crewId; }
    public Long getMovieId() { return movieId; }
    public void setMovieId(Long movieId) { this.movieId = movieId; }
    public Long getPersonId() { return personId; }
    public void setPersonId(Long personId) { this.personId = personId; }
    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }
    public String getJob() { return job; }
    public void setJob(String job) { this.job = job; }
}
