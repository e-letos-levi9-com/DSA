package org.j4di;

import org.j4di.analytical.views.movies.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.logging.Logger;

/* WEB Model over SparkSQL analytical views
   Base URL: http://localhost:8096/DSA-WEB-RESTService/rest/OLAP
*/
@RestController
@RequestMapping("/OLAP")
public class RESTViewService {
    private static final Logger logger = Logger.getLogger(RESTViewService.class.getName());

    @Autowired private OlapViewRatingsByGenreYearRepository ratingsByGenreYearRepository;
    @Autowired private OlapViewFinanceByGenreRepository financeByGenreRepository;
    @Autowired private OlapViewTopCastByRatingRepository topCastByRatingRepository;
    @Autowired private OlapViewCrewDepartmentRevenueRepository crewDepartmentRevenueRepository;
    @Autowired private OlapViewRatingsCalendarRepository ratingsCalendarRepository;

    @GetMapping(value = "/ping", produces = MediaType.TEXT_PLAIN_VALUE)
    public String pingDataSource() {
        logger.info(">>>> DSA-WEB-RESTService Movies OLAP REST is Up!");
        return "Ping response from DSA-WEB-RESTService Movies OLAP";
    }

    @GetMapping(value = {"/ratings-by-genre-year", "/OLAP_VIEW_RATINGS_BY_GENRE_YEAR"}, produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public List<OlapViewRatingsByGenreYear> getRatingsByGenreYear() { return ratingsByGenreYearRepository.getView(); }

    @GetMapping(value = {"/finance-by-genre", "/OLAP_VIEW_FINANCE_BY_GENRE"}, produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public List<OlapViewFinanceByGenre> getFinanceByGenre() { return financeByGenreRepository.getView(); }

    @GetMapping(value = {"/top-cast-by-rating", "/OLAP_VIEW_TOP_CAST_BY_RATING"}, produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public List<OlapViewTopCastByRating> getTopCastByRating() { return topCastByRatingRepository.getView(); }

    @GetMapping(value = {"/crew-department-revenue", "/OLAP_VIEW_CREW_DEPARTMENT_REVENUE"}, produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public List<OlapViewCrewDepartmentRevenue> getCrewDepartmentRevenue() { return crewDepartmentRevenueRepository.getView(); }

    @GetMapping(value = {"/ratings-calendar", "/OLAP_VIEW_RATINGS_CALENDAR"}, produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public List<OlapViewRatingsCalendar> getRatingsCalendar() { return ratingsCalendarRepository.getView(); }
}
