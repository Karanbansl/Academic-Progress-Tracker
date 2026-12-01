CREATE TABLE academic_task (
    id BIGSERIAL PRIMARY KEY,
    course_id BIGINT NOT NULL REFERENCES course(id) ON DELETE CASCADE,
    title VARCHAR(150) NOT NULL,
    description TEXT,
    type VARCHAR(20) NOT NULL,
    due_at TIMESTAMPTZ NOT NULL,
    priority VARCHAR(20) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    marks_obtained NUMERIC(8, 2),
    maximum_marks NUMERIC(8, 2),
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT chk_task_type CHECK (type IN ('ASSIGNMENT', 'QUIZ', 'EXAM', 'PROJECT', 'OTHER')),
    CONSTRAINT chk_task_priority CHECK (priority IN ('LOW', 'MEDIUM', 'HIGH')),
    CONSTRAINT chk_task_status CHECK (status IN ('PENDING', 'IN_PROGRESS', 'COMPLETED')),
    CONSTRAINT chk_task_marks_pair CHECK (
        (marks_obtained IS NULL AND maximum_marks IS NULL)
        OR (marks_obtained IS NOT NULL AND maximum_marks IS NOT NULL)
    ),
    CONSTRAINT chk_task_marks_range CHECK (
        maximum_marks IS NULL
        OR (maximum_marks > 0 AND marks_obtained >= 0 AND marks_obtained <= maximum_marks)
    )
);

CREATE INDEX idx_academic_task_due_status ON academic_task (due_at, status);
CREATE INDEX idx_academic_task_course ON academic_task (course_id);
