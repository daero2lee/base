-- 공용 인프라 PostgreSQL 초기화 스크립트 (단일 / HA 구성 공용)
-- platform / auth / user 데이터베이스를 생성한다.
-- POSTGRES_DB(단일) 또는 POSTGRESQL_DATABASE(bitnami HA)가 이미 생성한 DB와
-- 충돌하지 않도록 존재 여부를 확인한 뒤 생성한다. ("user"는 예약어라 따옴표 필요)

SELECT 'CREATE DATABASE platform'
 WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'platform')\gexec

SELECT 'CREATE DATABASE auth'
 WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'auth')\gexec

SELECT 'CREATE DATABASE "user"'
 WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'user')\gexec
