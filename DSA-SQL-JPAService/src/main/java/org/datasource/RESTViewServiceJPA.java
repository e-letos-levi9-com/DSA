package org.datasource;

import org.datasource.springdata.movies.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.logging.Logger;

/* Movies Oracle Access Model
   Base URL: http://localhost:8091/DSA_SQL_JPAService/rest/movies
*/
@RestController
@RequestMapping("/movies")
public class RESTViewServiceJPA {
    private static final Logger logger = Logger.getLogger(RESTViewServiceJPA.class.getName());

    @Autowired private MovieOracleViewRepository movieRepository;
    @Autowired private PersonViewRepository personRepository;
    @Autowired private CastMemberViewRepository castMemberRepository;
    @Autowired private CrewMemberViewRepository crewMemberRepository;

    @GetMapping(value = "/ping", produces = MediaType.TEXT_PLAIN_VALUE)
    public String pingDataSource() {
        logger.info(">>>> DSA-SQL-JPAService Movies REST is Up!");
        return "Ping response from DSA-SQL-JPAService Movies Access Model";
    }

    @GetMapping(value = {"", "/MovieView", "/MoviesView", "/movies"}, produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public List<MovieOracleView> getMovies() { return movieRepository.findAll(); }

    @GetMapping(value = {"/PersonView", "/PeopleView", "/people"}, produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public List<PersonView> getPeople() { return personRepository.findAll(); }

    @GetMapping(value = {"/CastMemberView", "/CastMembersView", "/cast-members"}, produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public List<CastMemberView> getCastMembers() { return castMemberRepository.findAll(); }

    @GetMapping(value = {"/CrewMemberView", "/CrewMembersView", "/crew-members"}, produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public List<CrewMemberView> getCrewMembers() { return crewMemberRepository.findAll(); }
}
