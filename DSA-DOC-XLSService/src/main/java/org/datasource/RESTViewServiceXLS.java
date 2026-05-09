package org.datasource;

import org.datasource.csv.ratings.RatingCsvViewBuilder;
import org.datasource.csv.ratings.RatingView;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.logging.Logger;

/* CSV Ratings Access Model
   Base URL: http://localhost:8094/DSA-DOC-XLSService/rest/ratings
*/
@RestController
@RequestMapping("/ratings")
public class RESTViewServiceXLS {
    private static final Logger logger = Logger.getLogger(RESTViewServiceXLS.class.getName());
    @Autowired private RatingCsvViewBuilder ratingCsvViewBuilder;

    @GetMapping(value = "/ping", produces = MediaType.TEXT_PLAIN_VALUE)
    public String pingDataSource() {
        logger.info(">>>> DSA-DOC-XLSService CSV Ratings REST is Up!");
        return "Ping response from CSV Ratings Access Model";
    }

    @GetMapping(value = {"", "/RatingView", "/RatingsView"}, produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public List<RatingView> getRatings() throws Exception {
        return ratingCsvViewBuilder.build().getViewList();
    }
}
