----------------------------------------------------------------------------------
-- SparkSQL_OLAP.sql
-- Integration and Analytical Model for Movies / Credits / Ratings
-- Run after: DS_SQL_ORACLE.sql, DS_MongoDb.sql, DS_CSV_Ratings.sql
----------------------------------------------------------------------------------

CREATE OR REPLACE VIEW OLAP_DIM_MOVIE AS
SELECT
  COALESCE(m.movie_id, o.movie_id) AS movie_id,
  m.title,
  m.release_date,
  YEAR(m.release_date) AS release_year,
  MONTH(m.release_date) AS release_month,
  m.runtime,
  m.budget,
  m.revenue,
  (COALESCE(m.revenue, 0) - COALESCE(m.budget, 0)) AS profit,
  m.vote_average,
  m.vote_count,
  m.popularity,
  m.overview
FROM MOVIES_MONGO_VIEW m
FULL OUTER JOIN MOVIES_ORACLE_VIEW o ON m.movie_id = o.movie_id;

CREATE OR REPLACE VIEW OLAP_DIM_PERSON AS
SELECT person_id, name, gender, profile_path
FROM PEOPLE_VIEW;

CREATE OR REPLACE VIEW OLAP_DIM_GENRE AS
SELECT DISTINCT genre_id, genre_name
FROM MOVIE_GENRES_VIEW;

CREATE OR REPLACE VIEW OLAP_BRIDGE_MOVIE_GENRE AS
SELECT DISTINCT movie_id, genre_id, genre_name
FROM MOVIE_GENRES_VIEW;

CREATE OR REPLACE VIEW OLAP_BRIDGE_MOVIE_CAST AS
SELECT c.movie_id, c.person_id, p.name AS actor_name, c.character_name, c.cast_order
FROM CAST_MEMBERS_VIEW c
LEFT JOIN PEOPLE_VIEW p ON c.person_id = p.person_id;

CREATE OR REPLACE VIEW OLAP_BRIDGE_MOVIE_CREW AS
SELECT c.movie_id, c.person_id, p.name AS crew_name, c.department, c.job
FROM CREW_MEMBERS_VIEW c
LEFT JOIN PEOPLE_VIEW p ON c.person_id = p.person_id;

CREATE OR REPLACE VIEW OLAP_DIM_RATING_CALENDAR AS
SELECT DISTINCT rating_date AS day, YEAR(rating_date) AS year, MONTH(rating_date) AS month, QUARTER(rating_date) AS quarter
FROM RATINGS_VIEW
WHERE rating_date IS NOT NULL;

CREATE OR REPLACE VIEW OLAP_FACT_RATINGS AS
SELECT user_id, movie_id, rating, rating_timestamp, rating_date
FROM RATINGS_VIEW;

CREATE OR REPLACE VIEW OLAP_FACT_MOVIE_FINANCE AS
SELECT movie_id, budget, revenue, profit, vote_average, vote_count, popularity
FROM OLAP_DIM_MOVIE;

CREATE OR REPLACE VIEW OLAP_VIEW_RATINGS_BY_GENRE_YEAR AS
SELECT ROW_NUMBER() OVER (ORDER BY genre_name, release_year) AS id, *
FROM (
  SELECT
    CASE WHEN g.genre_name IS NULL THEN '{Total General}' ELSE g.genre_name END AS genre_name,
    CASE WHEN d.release_year IS NULL THEN 'ALL' ELSE CAST(d.release_year AS STRING) END AS release_year,
    COUNT(r.rating) AS ratings_count,
    COUNT(DISTINCT d.movie_id) AS movies_count,
    ROUND(AVG(r.rating), 3) AS avg_user_rating,
    ROUND(AVG(d.vote_average), 3) AS avg_tmdb_vote
  FROM OLAP_DIM_MOVIE d
  LEFT JOIN OLAP_BRIDGE_MOVIE_GENRE g ON d.movie_id = g.movie_id
  LEFT JOIN OLAP_FACT_RATINGS r ON d.movie_id = r.movie_id
  GROUP BY ROLLUP(g.genre_name, d.release_year)
) q;

CREATE OR REPLACE VIEW OLAP_VIEW_FINANCE_BY_GENRE AS
SELECT ROW_NUMBER() OVER (ORDER BY total_revenue DESC, genre_name) AS id, *
FROM (
  SELECT
    CASE WHEN g.genre_name IS NULL THEN '{Total General}' ELSE g.genre_name END AS genre_name,
    COUNT(DISTINCT d.movie_id) AS movies_count,
    ROUND(SUM(COALESCE(d.budget, 0)), 2) AS total_budget,
    ROUND(SUM(COALESCE(d.revenue, 0)), 2) AS total_revenue,
    ROUND(SUM(COALESCE(d.profit, 0)), 2) AS total_profit,
    ROUND(AVG(d.popularity), 3) AS avg_popularity
  FROM OLAP_DIM_MOVIE d
  LEFT JOIN OLAP_BRIDGE_MOVIE_GENRE g ON d.movie_id = g.movie_id
  GROUP BY ROLLUP(g.genre_name)
) q;

CREATE OR REPLACE VIEW OLAP_VIEW_TOP_CAST_BY_RATING AS
SELECT ROW_NUMBER() OVER (ORDER BY avg_user_rating DESC, ratings_count DESC, actor_name) AS id, *
FROM (
  SELECT
    c.actor_name,
    COUNT(DISTINCT c.movie_id) AS movies_count,
    COUNT(r.rating) AS ratings_count,
    ROUND(AVG(r.rating), 3) AS avg_user_rating,
    ROUND(AVG(d.vote_average), 3) AS avg_tmdb_vote
  FROM OLAP_BRIDGE_MOVIE_CAST c
  JOIN OLAP_DIM_MOVIE d ON c.movie_id = d.movie_id
  LEFT JOIN OLAP_FACT_RATINGS r ON c.movie_id = r.movie_id
  WHERE c.actor_name IS NOT NULL
  GROUP BY c.actor_name
  HAVING COUNT(DISTINCT c.movie_id) >= 2
) q;

CREATE OR REPLACE VIEW OLAP_VIEW_CREW_DEPARTMENT_REVENUE AS
SELECT ROW_NUMBER() OVER (ORDER BY department, job) AS id, *
FROM (
  SELECT
    CASE WHEN c.department IS NULL THEN '{Total General}' ELSE c.department END AS department,
    CASE WHEN c.job IS NULL THEN 'ALL' ELSE c.job END AS job,
    COUNT(DISTINCT c.movie_id) AS movies_count,
    ROUND(SUM(COALESCE(d.revenue, 0)), 2) AS total_revenue,
    ROUND(AVG(d.vote_average), 3) AS avg_tmdb_vote,
    ROUND(AVG(r.rating), 3) AS avg_user_rating
  FROM OLAP_BRIDGE_MOVIE_CREW c
  JOIN OLAP_DIM_MOVIE d ON c.movie_id = d.movie_id
  LEFT JOIN OLAP_FACT_RATINGS r ON c.movie_id = r.movie_id
  GROUP BY ROLLUP(c.department, c.job)
) q;

CREATE OR REPLACE VIEW OLAP_VIEW_RATINGS_CALENDAR AS
SELECT ROW_NUMBER() OVER (ORDER BY year, month) AS id, *
FROM (
  SELECT
    CASE WHEN cal.year IS NULL THEN '{Total General}' ELSE CAST(cal.year AS STRING) END AS year,
    CASE WHEN cal.month IS NULL THEN 'ALL' ELSE CAST(cal.month AS STRING) END AS month,
    COUNT(r.rating) AS ratings_count,
    COUNT(DISTINCT r.user_id) AS users_count,
    COUNT(DISTINCT r.movie_id) AS movies_count,
    ROUND(AVG(r.rating), 3) AS avg_rating
  FROM OLAP_DIM_RATING_CALENDAR cal
  LEFT JOIN OLAP_FACT_RATINGS r ON cal.day = r.rating_date
  GROUP BY ROLLUP(cal.year, cal.month)
) q;
