----------------------------------------------------------------------------------
-- DS_CSV_Ratings.sql
-- Access Model: CSV ratings via adapted DSA-DOC-XLSService
-- Run after DSA-DOC-XLSService starts on port 8094.
----------------------------------------------------------------------------------

SELECT java_method('org.spark.service.rest.RESTEnabledSQLService','createJSONViewFromREST',
  'RATINGS_JSON_VIEW',
  'http://localhost:8094/DSA-DOC-XLSService/rest/ratings/RatingsView');

CREATE OR REPLACE VIEW RATINGS_VIEW AS
SELECT
  CAST(v.userId AS BIGINT) AS user_id,
  CAST(v.movieId AS BIGINT) AS movie_id,
  CAST(v.rating AS DOUBLE) AS rating,
  CAST(v.timestamp AS BIGINT) AS rating_timestamp,
  TO_DATE(FROM_UNIXTIME(CAST(v.timestamp AS BIGINT))) AS rating_date
FROM RATINGS_JSON_VIEW json_view
LATERAL VIEW explode(json_view.array) AS v;
