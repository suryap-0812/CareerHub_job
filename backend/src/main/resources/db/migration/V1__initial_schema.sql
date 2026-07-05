-- ============================================================
-- CareerHub — V1: Initial Database Schema
-- ============================================================
-- SYSTEM DESIGN NOTE:
-- This migration creates ALL core tables in dependency order.
-- 
-- Why one big initial migration?
-- In production, you'd split these into separate migrations.
-- But for project bootstrap, creating the full schema at once 
-- ensures referential integrity from day one.
--
-- Table creation order matters due to foreign key dependencies:
-- 1. users (no deps)
-- 2. companies (no deps)  
-- 3. jobs (depends on companies)
-- 4. job_skills (depends on jobs)
-- 5. job_history (depends on jobs)
-- 6. bookmarks (depends on users, jobs)
-- 7. applications (depends on users, jobs)
-- 8. notification_subscriptions (depends on users)
-- 9. scrape_sources (no deps)
-- 10. scrape_logs (depends on scrape_sources)
-- ============================================================

-- ============================================================
-- CUSTOM TYPES (Enums as PostgreSQL types)
-- ============================================================
-- Using PostgreSQL enums gives us type safety at the database level.
-- Invalid values are rejected before they reach the application.

CREATE TYPE user_role AS ENUM ('USER', 'ADMIN');

CREATE TYPE employment_type AS ENUM ('INTERNSHIP', 'FULL_TIME', 'PART_TIME', 'CONTRACT', 'FREELANCE');

CREATE TYPE work_mode AS ENUM ('ONSITE', 'REMOTE', 'HYBRID');

CREATE TYPE job_status AS ENUM ('ACTIVE', 'CLOSED', 'EXPIRED', 'ARCHIVED');

CREATE TYPE application_status AS ENUM ('WISHLIST', 'APPLIED', 'ASSESSMENT', 'INTERVIEW', 'OFFER', 'REJECTED', 'WITHDRAWN');

-- ============================================================
-- TABLE: users
-- ============================================================
-- Core authentication table. Every user has an email (unique login),
-- hashed password, and a role (USER or ADMIN).
-- 
-- Design decisions:
-- - preferences stored as JSONB: flexible, no schema migration 
--   needed when adding new preferences (notification filters, UI settings)
-- - created_at/updated_at: audit trail for every record
-- - email uniqueness enforced at DB level (not just application)

CREATE TABLE users (
    id              BIGSERIAL PRIMARY KEY,
    email           VARCHAR(255) NOT NULL UNIQUE,
    password_hash   VARCHAR(255) NOT NULL,
    full_name       VARCHAR(255) NOT NULL,
    role            user_role NOT NULL DEFAULT 'USER',
    preferences     JSONB DEFAULT '{}',
    avatar_url      VARCHAR(500),
    is_active       BOOLEAN NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_users_role ON users(role);

-- ============================================================
-- TABLE: companies
-- ============================================================
-- Company directory. Jobs reference companies via FK.
-- 
-- Design decisions:
-- - Separate from jobs: One company → many jobs (1:N relationship)
--   This avoids data duplication (company info stored once, not per job)
-- - career_page_url: where we direct users to apply
-- - metadata JSONB: store extra info from scrapers (industry, size, etc.)

CREATE TABLE companies (
    id              BIGSERIAL PRIMARY KEY,
    name            VARCHAR(255) NOT NULL,
    website         VARCHAR(500),
    career_page_url VARCHAR(500),
    logo_url        VARCHAR(500),
    description     TEXT,
    location        VARCHAR(255),
    industry        VARCHAR(255),
    company_size    VARCHAR(100),
    metadata        JSONB DEFAULT '{}',
    created_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

CREATE UNIQUE INDEX idx_companies_name ON companies(LOWER(name));

-- ============================================================
-- TABLE: scrape_sources
-- ============================================================
-- Registry of all configured data sources.
-- Each source has a scraper type (which Java class to use),
-- a cron schedule, and active/inactive status.
-- 
-- Created before jobs because jobs reference their source.

CREATE TABLE scrape_sources (
    id              BIGSERIAL PRIMARY KEY,
    name            VARCHAR(255) NOT NULL UNIQUE,
    base_url        VARCHAR(500) NOT NULL,
    scraper_type    VARCHAR(100) NOT NULL,
    schedule_cron   VARCHAR(100),
    is_active       BOOLEAN NOT NULL DEFAULT TRUE,
    config          JSONB DEFAULT '{}',
    last_synced_at  TIMESTAMP WITH TIME ZONE,
    created_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

-- ============================================================
-- TABLE: jobs
-- ============================================================
-- The heart of CareerHub. Every scraped/aggregated opportunity.
--
-- CRITICAL DESIGN DECISIONS:
-- 
-- 1. fingerprint_hash (UNIQUE): SHA-256 of (title + company_id + location)
--    This is our deduplication key. Before inserting a new job, we compute
--    the fingerprint. If it already exists → duplicate detected → update instead.
--
-- 2. source_url: Original job listing URL. Users click this to apply externally.
--
-- 3. source_job_id: The ID from the original source. Used for incremental sync
--    (fetch only new jobs since last sync).
--
-- 4. search_vector (tsvector): PostgreSQL full-text search column.
--    We create a GIN index on this for sub-500ms keyword search across
--    title + description + skills. Updated via trigger on INSERT/UPDATE.
--
-- 5. salary_min/salary_max: Separate columns (not a range) for flexible filtering.
--    "Show me jobs paying > 50K" becomes: WHERE salary_min >= 50000
--
-- 6. posted_at vs created_at: posted_at is when the job was posted on the SOURCE.
--    created_at is when WE discovered it. Important distinction for "sort by newest".

CREATE TABLE jobs (
    id                  BIGSERIAL PRIMARY KEY,
    title               VARCHAR(500) NOT NULL,
    company_id          BIGINT NOT NULL REFERENCES companies(id) ON DELETE CASCADE,
    description         TEXT,
    requirements        TEXT,
    location            VARCHAR(255),
    employment_type     employment_type NOT NULL DEFAULT 'FULL_TIME',
    work_mode           work_mode DEFAULT 'ONSITE',
    experience_min      INTEGER DEFAULT 0,
    experience_max      INTEGER,
    salary_min          DECIMAL(12, 2),
    salary_max          DECIMAL(12, 2),
    salary_currency     VARCHAR(10) DEFAULT 'INR',
    skills              TEXT[],
    source_url          VARCHAR(1000) NOT NULL,
    source_job_id       VARCHAR(255),
    source_id           BIGINT REFERENCES scrape_sources(id),
    status              job_status NOT NULL DEFAULT 'ACTIVE',
    fingerprint_hash    VARCHAR(64) NOT NULL UNIQUE,
    posted_at           TIMESTAMP WITH TIME ZONE,
    deadline            TIMESTAMP WITH TIME ZONE,
    search_vector       TSVECTOR,
    metadata            JSONB DEFAULT '{}',
    created_at          TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

-- Full-text search index (GIN = Generalized Inverted Index)
-- This is what makes keyword search fast on large datasets.
CREATE INDEX idx_jobs_search_vector ON jobs USING GIN(search_vector);

-- Composite index for the most common filter combination
CREATE INDEX idx_jobs_filter ON jobs(status, employment_type, posted_at DESC);

-- Location filter
CREATE INDEX idx_jobs_location ON jobs(LOWER(location));

-- Company lookup (all jobs for a given company)
CREATE INDEX idx_jobs_company ON jobs(company_id);

-- Source tracking (all jobs from a given scraper)
CREATE INDEX idx_jobs_source ON jobs(source_id);

-- Deadline queries (upcoming deadlines)
CREATE INDEX idx_jobs_deadline ON jobs(deadline) WHERE deadline IS NOT NULL;

-- ============================================================
-- TRIGGER: Auto-update search_vector on INSERT/UPDATE
-- ============================================================
-- Instead of manually maintaining the search_vector in application code,
-- we let PostgreSQL handle it via trigger. This guarantees consistency.
--
-- Weights: A (highest) for title, B for skills, C for description
-- This means a keyword match in the title ranks higher than in description.

CREATE OR REPLACE FUNCTION update_job_search_vector()
RETURNS TRIGGER AS $$
BEGIN
    NEW.search_vector := 
        setweight(to_tsvector('english', COALESCE(NEW.title, '')), 'A') ||
        setweight(to_tsvector('english', COALESCE(array_to_string(NEW.skills, ' '), '')), 'B') ||
        setweight(to_tsvector('english', COALESCE(NEW.description, '')), 'C');
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_jobs_search_vector
    BEFORE INSERT OR UPDATE ON jobs
    FOR EACH ROW
    EXECUTE FUNCTION update_job_search_vector();

-- ============================================================
-- TABLE: job_history
-- ============================================================
-- Change tracking / audit trail.
-- Every time a scraper detects a modification to an existing job
-- (salary changed, deadline extended, status closed), we log the diff here.
--
-- This gives users visibility into "what changed" and helps detect
-- companies that frequently update listings (possible red flag or active hiring).

CREATE TABLE job_history (
    id              BIGSERIAL PRIMARY KEY,
    job_id          BIGINT NOT NULL REFERENCES jobs(id) ON DELETE CASCADE,
    field_changed   VARCHAR(100) NOT NULL,
    old_value       TEXT,
    new_value       TEXT,
    detected_at     TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_job_history_job ON job_history(job_id, detected_at DESC);

-- ============================================================
-- TABLE: bookmarks
-- ============================================================
-- Users save interesting jobs into named collections.
-- 
-- Design decisions:
-- - UNIQUE(user_id, job_id): Business rule BR-003 enforced at DB level.
--   A user cannot bookmark the same job twice.
-- - collection_name: Optional categorization ("Dream Companies", "Remote Jobs")
--   Defaults to 'default' — users can organize later.

CREATE TABLE bookmarks (
    id              BIGSERIAL PRIMARY KEY,
    user_id         BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    job_id          BIGINT NOT NULL REFERENCES jobs(id) ON DELETE CASCADE,
    collection_name VARCHAR(100) DEFAULT 'default',
    created_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    
    CONSTRAINT uq_bookmark_user_job UNIQUE (user_id, job_id)
);

CREATE INDEX idx_bookmarks_user ON bookmarks(user_id, created_at DESC);

-- ============================================================
-- TABLE: applications
-- ============================================================
-- Application tracker — the Kanban board data.
-- Users track their application lifecycle: 
-- WISHLIST → APPLIED → ASSESSMENT → INTERVIEW → OFFER/REJECTED
--
-- Design decisions:
-- - status enum: constrained set of valid states
-- - notes: free-text for personal notes ("spoke with recruiter", "test on Monday")
-- - applied_at: when the user actually applied (may differ from created_at)
-- - UNIQUE(user_id, job_id): one application record per user per job

CREATE TABLE applications (
    id              BIGSERIAL PRIMARY KEY,
    user_id         BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    job_id          BIGINT NOT NULL REFERENCES jobs(id) ON DELETE CASCADE,
    status          application_status NOT NULL DEFAULT 'WISHLIST',
    notes           TEXT,
    applied_at      TIMESTAMP WITH TIME ZONE,
    interview_date  TIMESTAMP WITH TIME ZONE,
    created_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    
    CONSTRAINT uq_application_user_job UNIQUE (user_id, job_id)
);

CREATE INDEX idx_applications_user ON applications(user_id, status);
CREATE INDEX idx_applications_upcoming ON applications(interview_date) 
    WHERE interview_date IS NOT NULL;

-- ============================================================
-- TABLE: notification_subscriptions
-- ============================================================
-- Users subscribe to alerts based on filter criteria.
-- Example: "Notify me when a new Java Internship in Bangalore is posted"
--
-- Design decisions:
-- - filters stored as JSONB: maximum flexibility without schema changes
--   Example: {"employment_type": "INTERNSHIP", "skills": ["java"], "location": "Bangalore"}
-- - channel: future-proofing for SMS, push notifications, webhook

CREATE TABLE notification_subscriptions (
    id              BIGSERIAL PRIMARY KEY,
    user_id         BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    name            VARCHAR(255) NOT NULL,
    filters         JSONB NOT NULL DEFAULT '{}',
    channel         VARCHAR(50) NOT NULL DEFAULT 'EMAIL',
    is_active       BOOLEAN NOT NULL DEFAULT TRUE,
    last_notified_at TIMESTAMP WITH TIME ZONE,
    created_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_notification_subs_user ON notification_subscriptions(user_id);
CREATE INDEX idx_notification_subs_active ON notification_subscriptions(is_active) 
    WHERE is_active = TRUE;

-- ============================================================
-- TABLE: scrape_logs
-- ============================================================
-- Execution audit trail for every synchronization run.
-- 
-- Every time a scraper runs (scheduled or manual), we log:
-- - When it started/finished
-- - How many jobs were found, new, updated
-- - Any errors encountered
--
-- This is CRITICAL for admin monitoring (FR-015).
-- Admins can see: "Internshala scraper failed 3 times today" → investigate.

CREATE TABLE scrape_logs (
    id              BIGSERIAL PRIMARY KEY,
    source_id       BIGINT NOT NULL REFERENCES scrape_sources(id) ON DELETE CASCADE,
    started_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    finished_at     TIMESTAMP WITH TIME ZONE,
    status          VARCHAR(50) NOT NULL DEFAULT 'RUNNING',
    jobs_found      INTEGER DEFAULT 0,
    jobs_new        INTEGER DEFAULT 0,
    jobs_updated    INTEGER DEFAULT 0,
    jobs_unchanged  INTEGER DEFAULT 0,
    error_message   TEXT,
    metadata        JSONB DEFAULT '{}'
);

CREATE INDEX idx_scrape_logs_source ON scrape_logs(source_id, started_at DESC);
CREATE INDEX idx_scrape_logs_status ON scrape_logs(status);

-- ============================================================
-- TRIGGER: Auto-update updated_at timestamps
-- ============================================================
-- Instead of managing updated_at in every service method,
-- this trigger automatically sets it on any UPDATE.

CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = NOW();
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

-- Apply the trigger to all tables with updated_at
CREATE TRIGGER trg_users_updated_at BEFORE UPDATE ON users
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER trg_companies_updated_at BEFORE UPDATE ON companies
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER trg_jobs_updated_at BEFORE UPDATE ON jobs
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER trg_applications_updated_at BEFORE UPDATE ON applications
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER trg_scrape_sources_updated_at BEFORE UPDATE ON scrape_sources
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER trg_notification_subs_updated_at BEFORE UPDATE ON notification_subscriptions
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();
