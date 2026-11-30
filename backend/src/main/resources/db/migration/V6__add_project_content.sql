ALTER TABLE post
  ADD COLUMN content_type VARCHAR(16) NOT NULL DEFAULT 'article',
  ADD COLUMN project_slug VARCHAR(100) NULL,
  ADD COLUMN project_stage VARCHAR(24) NULL,
  ADD COLUMN repo_url VARCHAR(500) NULL,
  ADD COLUMN demo_url VARCHAR(500) NULL,
  ADD COLUMN evidence_url VARCHAR(500) NULL,
  ADD COLUMN related_project_slug VARCHAR(100) NULL,
  ADD UNIQUE KEY uk_post_project_slug (project_slug),
  ADD KEY ix_post_content_status (content_type, status, weight, id);
