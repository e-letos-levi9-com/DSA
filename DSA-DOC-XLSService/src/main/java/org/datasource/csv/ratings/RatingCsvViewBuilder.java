package org.datasource.csv.ratings;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

@Service
public class RatingCsvViewBuilder {
    @Value("classpath:datasource/ratings.csv")
    private Resource ratingsCsv;

    private List<RatingView> viewList = new ArrayList<>();

    public List<RatingView> getViewList() { return viewList; }

    public RatingCsvViewBuilder build() throws Exception {
        List<RatingView> result = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(ratingsCsv.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            boolean firstLine = true;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] values = line.split(",");
                if (firstLine && values[0].toLowerCase().contains("user")) {
                    firstLine = false;
                    continue;
                }
                firstLine = false;
                if (values.length < 4) continue;
                result.add(new RatingView(
                    Long.valueOf(values[0].trim()),
                    Long.valueOf(values[1].trim()),
                    new BigDecimal(values[2].trim()),
                    Long.valueOf(values[3].trim())
                ));
            }
        }
        this.viewList = result;
        return this;
    }
}
