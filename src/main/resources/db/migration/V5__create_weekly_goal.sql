CREATE TABLE weekly_goal (
    id BIGSERIAL PRIMARY KEY,
    week_start DATE NOT NULL UNIQUE,
    target_minutes INTEGER NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT chk_weekly_goal_target CHECK (target_minutes > 0)
);

CREATE INDEX idx_weekly_goal_week_start ON weekly_goal (week_start DESC);
