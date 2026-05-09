----------------------------------------------------------------------------------
-- DS_SQL_ORACLE.sql
-- Access Model: Oracle CREDITS_USER via adapted DSA-SQL-JPAService
-- Run after DSA-SQL-JPAService starts on port 8091.
----------------------------------------------------------------------------------

SELECT java_method('org.spark.service.rest.RESTEnabledSQLService','createJSONViewFromREST',
  'ORACLE_MOVIES_JSON_VIEW',
  'http://localhost:8091/DSA_SQL_JPAService/rest/movies/MoviesView');

SELECT java_method('org.spark.service.rest.RESTEnabledSQLService','createJSONViewFromREST',
  'ORACLE_PEOPLE_JSON_VIEW',
  'http://localhost:8091/DSA_SQL_JPAService/rest/movies/PeopleView');

SELECT java_method('org.spark.service.rest.RESTEnabledSQLService','createJSONViewFromREST',
  'ORACLE_CAST_JSON_VIEW',
  'http://localhost:8091/DSA_SQL_JPAService/rest/movies/CastMembersView');

SELECT java_method('org.spark.service.rest.RESTEnabledSQLService','createJSONViewFromREST',
  'ORACLE_CREW_JSON_VIEW',
  'http://localhost:8091/DSA_SQL_JPAService/rest/movies/CrewMembersView');

CREATE OR REPLACE VIEW MOVIES_ORACLE_VIEW AS
SELECT CAST(v.movieId AS BIGINT) AS movie_id
FROM ORACLE_MOVIES_JSON_VIEW json_view
LATERAL VIEW explode(json_view.array) AS v;

CREATE OR REPLACE VIEW PEOPLE_VIEW AS
SELECT
  CAST(v.personId AS BIGINT) AS person_id,
  CAST(v.name AS STRING) AS name,
  CAST(v.gender AS INT) AS gender,
  CAST(v.profilePath AS STRING) AS profile_path
FROM ORACLE_PEOPLE_JSON_VIEW json_view
LATERAL VIEW explode(json_view.array) AS v;

CREATE OR REPLACE VIEW CAST_MEMBERS_VIEW AS
SELECT
  CAST(v.castId AS BIGINT) AS cast_id,
  CAST(v.movieId AS BIGINT) AS movie_id,
  CAST(v.personId AS BIGINT) AS person_id,
  CAST(v.characterName AS STRING) AS character_name,
  CAST(v.castOrder AS INT) AS cast_order
FROM ORACLE_CAST_JSON_VIEW json_view
LATERAL VIEW explode(json_view.array) AS v;

CREATE OR REPLACE VIEW CREW_MEMBERS_VIEW AS
SELECT
  CAST(v.crewId AS BIGINT) AS crew_id,
  CAST(v.movieId AS BIGINT) AS movie_id,
  CAST(v.personId AS BIGINT) AS person_id,
  CAST(v.department AS STRING) AS department,
  CAST(v.job AS STRING) AS job
FROM ORACLE_CREW_JSON_VIEW json_view
LATERAL VIEW explode(json_view.array) AS v;
