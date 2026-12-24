CREATE TABLE feedbacks (
    id UUID PRIMARY KEY,
    author_name VARCHAR(80) NOT NULL,
    target_page VARCHAR(60) NOT NULL,
    message VARCHAR(500) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    category VARCHAR(30) NOT NULL DEFAULT 'GENERAL',
    sentiment VARCHAR(20) NOT NULL DEFAULT 'NEUTRAL',
    ai_summary VARCHAR(200),
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    moderated_at TIMESTAMP WITH TIME ZONE
);

CREATE INDEX idx_feedbacks_status_created ON feedbacks (status, created_at DESC);
