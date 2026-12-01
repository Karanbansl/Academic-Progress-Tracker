CREATE TABLE study_session (
    id BIGSERIAL PRIMARY KEY,
    course_id BIGINT NOT NULL REFERENCES course(id) ON DELETE CASCADE,
    topic_id BIGINT REFERENCES topic(id) ON DELETE SET NULL,
    started_at TIMESTAMPTZ NOT NULL,
    duration_seconds BIGINT NOT NULL,
    source VARCHAR(20) NOT NULL,
    notes TEXT,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT chk_study_session_duration CHECK (duration_seconds > 0),
    CONSTRAINT chk_study_session_source CHECK (source IN ('MANUAL', 'TIMER'))
);

CREATE INDEX idx_study_session_started_at ON study_session (started_at DESC);
CREATE INDEX idx_study_session_course ON study_session (course_id);

CREATE TABLE timer_state (
    id BIGSERIAL PRIMARY KEY,
    singleton_lock BOOLEAN NOT NULL DEFAULT TRUE,
    status VARCHAR(20) NOT NULL,
    course_id BIGINT NOT NULL REFERENCES course(id) ON DELETE CASCADE,
    topic_id BIGINT REFERENCES topic(id) ON DELETE SET NULL,
    started_at TIMESTAMPTZ NOT NULL,
    accumulated_seconds BIGINT NOT NULL DEFAULT 0,
    last_resumed_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT uk_timer_state_singleton UNIQUE (singleton_lock),
    CONSTRAINT chk_timer_state_status CHECK (status IN ('RUNNING', 'PAUSED')),
    CONSTRAINT chk_timer_state_accumulated CHECK (accumulated_seconds >= 0)
);
