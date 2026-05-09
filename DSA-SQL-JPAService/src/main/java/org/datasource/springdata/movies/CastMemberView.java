package org.datasource.springdata.movies;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.io.Serializable;

@Entity
@Table(name = "CAST_MEMBERS")
public class CastMemberView implements Serializable {
    @Id
    @Column(name = "CAST_ID")
    private Long castId;

    @Column(name = "MOVIE_ID")
    private Long movieId;

    @Column(name = "PERSON_ID")
    private Long personId;

    @Column(name = "CHARACTER_NAME")
    private String characterName;

    @Column(name = "CAST_ORDER")
    private Integer castOrder;

    public CastMemberView() {}
    public Long getCastId() { return castId; }
    public void setCastId(Long castId) { this.castId = castId; }
    public Long getMovieId() { return movieId; }
    public void setMovieId(Long movieId) { this.movieId = movieId; }
    public Long getPersonId() { return personId; }
    public void setPersonId(Long personId) { this.personId = personId; }
    public String getCharacterName() { return characterName; }
    public void setCharacterName(String characterName) { this.characterName = characterName; }
    public Integer getCastOrder() { return castOrder; }
    public void setCastOrder(Integer castOrder) { this.castOrder = castOrder; }
}
