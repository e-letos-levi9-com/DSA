----------------------------------------------------------------------------------
-- DS_MongoDb.sql
-- Access Model: MongoDB moviesdb.movies via adapted DSA-NoSQL-MongoDBService
-- Run after DSA-NoSQL-MongoDBService starts on port 8093.
----------------------------------------------------------------------------------

SELECT java_method('org.spark.service.rest.RESTEnabledSQLService','createJSONViewFromREST',
  'MONGO_MOVIES_JSON_VIEW',
  'http://localhost:8093/DSA-NoSQL-MongoDBService/rest/movies/MoviesMongoView');

SELECT java_method('org.spark.service.rest.RESTEnabledSQLService','createJSONViewFromREST',
  'MONGO_GENRES_JSON_VIEW',
  'http://localhost:8093/DSA-NoSQL-MongoDBService/rest/movies/MovieGenresView');

SELECT java_method('org.spark.service.rest.RESTEnabledSQLService','createJSONViewFromREST',
  'MONGO_COMPANIES_JSON_VIEW',
  'http://localhost:8093/DSA-NoSQL-MongoDBService/rest/movies/MovieProductionCompaniesView');

SELECT java_method('org.spark.service.rest.RESTEnabledSQLService','createJSONViewFromREST',
  'MONGO_COUNTRIES_JSON_VIEW',
  'http://localhost:8093/DSA-NoSQL-MongoDBService/rest/movies/MovieProductionCountriesView');

CREATE OR REPLACE VIEW MOVIES_MONGO_VIEW AS
SELECT
  CAST(v.movieId AS BIGINT) AS movie_id,
  CAST(v.title AS STRING) AS title,
  CAST(v.budget AS DOUBLE) AS budget,
  CAST(v.revenue AS DOUBLE) AS revenue,
  CAST(v.runtime AS INT) AS runtime,
  CAST(v.voteAverage AS DOUBLE) AS vote_average,
  CAST(v.voteCount AS BIGINT) AS vote_count,
  CAST(v.popularity AS DOUBLE) AS popularity,
  TO_DATE(CAST(v.releaseDate AS STRING)) AS release_date,
  CAST(v.overview AS STRING) AS overview
FROM MONGO_MOVIES_JSON_VIEW json_view
LATERAL VIEW explode(json_view.array) AS v;

CREATE OR REPLACE VIEW MOVIE_GENRES_VIEW AS
SELECT
  CAST(v.movieId AS BIGINT) AS movie_id,
  CAST(v.genreId AS BIGINT) AS genre_id,
  CAST(v.genreName AS STRING) AS genre_name
FROM MONGO_GENRES_JSON_VIEW json_view
LATERAL VIEW explode(json_view.array) AS v;

CREATE OR REPLACE VIEW MOVIE_PRODUCTION_COMPANIES_VIEW AS
SELECT
  CAST(v.movieId AS BIGINT) AS movie_id,
  CAST(v.companyId AS BIGINT) AS company_id,
  CAST(v.companyName AS STRING) AS company_name
FROM MONGO_COMPANIES_JSON_VIEW json_view
LATERAL VIEW explode(json_view.array) AS v;

CREATE OR REPLACE VIEW MOVIE_PRODUCTION_COUNTRIES_VIEW AS
SELECT
  CAST(v.movieId AS BIGINT) AS movie_id,
  CAST(v.countryIso AS STRING) AS country_code,
  CAST(v.countryName AS STRING) AS country_name
FROM MONGO_COUNTRIES_JSON_VIEW json_view
LATERAL VIEW explode(json_view.array) AS v;
