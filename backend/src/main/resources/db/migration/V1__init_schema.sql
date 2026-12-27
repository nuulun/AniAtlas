CREATE EXTENSION IF NOT EXISTS pg_trgm;

-- Users & Auth
CREATE TABLE app_user (
    id            BIGSERIAL PRIMARY KEY,
    email         VARCHAR(255) NOT NULL UNIQUE,
    username      VARCHAR(64)  NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role          VARCHAR(20)  NOT NULL DEFAULT 'USER'
        CHECK (role IN ('USER', 'AUTHOR', 'MODERATOR')),
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT now()
);

-- Reference data
CREATE TABLE genre (
    id   SERIAL PRIMARY KEY,
    name VARCHAR(64) NOT NULL UNIQUE,
    slug VARCHAR(64) NOT NULL UNIQUE
);

CREATE TABLE tag (
    id   SERIAL PRIMARY KEY,
    name VARCHAR(64) NOT NULL UNIQUE,
    slug VARCHAR(64) NOT NULL UNIQUE
);

CREATE TABLE author (
    id                 BIGSERIAL PRIMARY KEY,
    name               VARCHAR(160) NOT NULL,
    youtube_channel_id VARCHAR(64)  UNIQUE
);

CREATE INDEX idx_author_name_trgm ON author USING GIN (name gin_trgm_ops);

-- Titles, Seasons, Episodes
CREATE TABLE title (
    id                  BIGSERIAL PRIMARY KEY,
    name                VARCHAR(255) NOT NULL,
    description         TEXT         NOT NULL DEFAULT '',
    poster_url          VARCHAR(512),
    format              VARCHAR(20)  NOT NULL CHECK (format IN ('SERIES', 'FILM', 'SHORT')),
    status              VARCHAR(20)  NOT NULL CHECK (status IN ('ONGOING', 'COMPLETED', 'HIATUS')),
    release_year        INT          NOT NULL CHECK (release_year BETWEEN 1980 AND 2100),
    source_type         VARCHAR(20)  NOT NULL DEFAULT 'PLAYLIST'
        CHECK (source_type IN ('PLAYLIST', 'VIDEO', 'MANUAL')),
    source_playlist_id  VARCHAR(128),
    source_video_id     VARCHAR(32),
    moderation_status   VARCHAR(20)  NOT NULL DEFAULT 'PENDING'
        CHECK (moderation_status IN ('PENDING', 'APPROVED', 'REJECTED')),
    moderation_note     TEXT,
    submitted_by        BIGINT       REFERENCES app_user(id) ON DELETE SET NULL,
    submitted_as_author BOOLEAN      NOT NULL DEFAULT FALSE,
    avg_rating          NUMERIC(4,2) NOT NULL DEFAULT 0.00,
    rating_count        INT          NOT NULL DEFAULT 0,
    created_at          TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at          TIMESTAMPTZ  NOT NULL DEFAULT now(),
    search_vector       TSVECTOR GENERATED ALWAYS AS (
        setweight(to_tsvector('english', coalesce(name, '')), 'A') ||
        setweight(to_tsvector('simple',  coalesce(name, '')), 'A') ||
        setweight(to_tsvector('english', coalesce(description, '')), 'B') ||
        setweight(to_tsvector('simple',  coalesce(description, '')), 'B')
    ) STORED
);

CREATE UNIQUE INDEX uq_title_source_playlist
    ON title (source_playlist_id) WHERE source_playlist_id IS NOT NULL;
CREATE UNIQUE INDEX uq_title_source_video
    ON title (source_video_id) WHERE source_video_id IS NOT NULL;
CREATE INDEX idx_title_search_vector ON title USING GIN (search_vector);
CREATE INDEX idx_title_name_trgm     ON title USING GIN (name gin_trgm_ops);
CREATE INDEX idx_title_mod_status    ON title (moderation_status);
CREATE INDEX idx_title_format_status ON title (format, status, release_year);

CREATE TABLE season (
    id                 BIGSERIAL PRIMARY KEY,
    title_id           BIGINT       NOT NULL REFERENCES title(id) ON DELETE CASCADE,
    number             INT          NOT NULL CHECK (number >= 1),
    name               VARCHAR(160) NOT NULL,
    source_playlist_id VARCHAR(128),
    UNIQUE (title_id, number)
);

CREATE INDEX idx_season_title ON season (title_id);

CREATE TABLE episode (
    id               BIGSERIAL PRIMARY KEY,
    season_id        BIGINT       NOT NULL REFERENCES season(id) ON DELETE CASCADE,
    number           INT          NOT NULL CHECK (number >= 1),
    name             VARCHAR(255) NOT NULL,
    youtube_video_id VARCHAR(32)  NOT NULL UNIQUE,
    duration_sec     INT          NOT NULL DEFAULT 0 CHECK (duration_sec >= 0),
    available        BOOLEAN      NOT NULL DEFAULT TRUE,
    embeddable       BOOLEAN      NOT NULL DEFAULT TRUE,
    thumbnail_url    VARCHAR(512),
    published_at     DATE,
    UNIQUE (season_id, number)
);

CREATE INDEX idx_episode_season ON episode (season_id);

-- Many-to-many relations
CREATE TABLE title_genre (
    title_id BIGINT NOT NULL REFERENCES title(id) ON DELETE CASCADE,
    genre_id INT    NOT NULL REFERENCES genre(id) ON DELETE CASCADE,
    PRIMARY KEY (title_id, genre_id)
);

CREATE TABLE title_tag (
    title_id BIGINT NOT NULL REFERENCES title(id) ON DELETE CASCADE,
    tag_id   INT    NOT NULL REFERENCES tag(id) ON DELETE CASCADE,
    PRIMARY KEY (title_id, tag_id)
);

CREATE TABLE title_author (
    title_id  BIGINT NOT NULL REFERENCES title(id)  ON DELETE CASCADE,
    author_id BIGINT NOT NULL REFERENCES author(id) ON DELETE CASCADE,
    PRIMARY KEY (title_id, author_id)
);

CREATE TABLE preferred_genre (
    user_id  BIGINT NOT NULL REFERENCES app_user(id) ON DELETE CASCADE,
    genre_id INT    NOT NULL REFERENCES genre(id)    ON DELETE CASCADE,
    PRIMARY KEY (user_id, genre_id)
);

-- User activity
CREATE TABLE rating (
    user_id    BIGINT      NOT NULL REFERENCES app_user(id) ON DELETE CASCADE,
    title_id   BIGINT      NOT NULL REFERENCES title(id)    ON DELETE CASCADE,
    score      SMALLINT    NOT NULL CHECK (score BETWEEN 1 AND 10),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    PRIMARY KEY (user_id, title_id)
);

CREATE TABLE review (
    id         BIGSERIAL   PRIMARY KEY,
    user_id    BIGINT      NOT NULL REFERENCES app_user(id) ON DELETE CASCADE,
    title_id   BIGINT      NOT NULL REFERENCES title(id)    ON DELETE CASCADE,
    body       TEXT        NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_review_title ON review (title_id, created_at DESC);

CREATE TABLE list_entry (
    user_id      BIGINT      NOT NULL REFERENCES app_user(id) ON DELETE CASCADE,
    title_id     BIGINT      NOT NULL REFERENCES title(id)    ON DELETE CASCADE,
    list_type    VARCHAR(20) NOT NULL CHECK (list_type IN ('WATCHING', 'PLANNED', 'COMPLETED', 'DROPPED')),
    last_episode INT         NOT NULL DEFAULT 0 CHECK (last_episode >= 0),
    updated_at   TIMESTAMPTZ NOT NULL DEFAULT now(),
    PRIMARY KEY (user_id, title_id)
);

-- In-app notifications (FR-20)
CREATE TABLE notification (
    id         BIGSERIAL    PRIMARY KEY,
    user_id    BIGINT       NOT NULL REFERENCES app_user(id) ON DELETE CASCADE,
    title_id   BIGINT       NOT NULL REFERENCES title(id)    ON DELETE CASCADE,
    episode_id BIGINT       REFERENCES episode(id)           ON DELETE SET NULL,
    message    VARCHAR(512) NOT NULL,
    is_read    BOOLEAN      NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE INDEX idx_notification_user ON notification (user_id, is_read, created_at DESC);

-- YouTube API daily quota ledger (NFR-3)
CREATE TABLE youtube_quota_usage (
    usage_date DATE        PRIMARY KEY,
    units_used INT         NOT NULL DEFAULT 0 CHECK (units_used >= 0),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
