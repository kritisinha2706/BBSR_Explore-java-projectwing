-- Add fields required for mandatory recommendation filtering.
ALTER TABLE places
    ADD COLUMN estimated_visit_duration_minutes INT NULL,
    ADD COLUMN max_group_size INT NULL,
    ADD CONSTRAINT chk_place_visit_duration
        CHECK (estimated_visit_duration_minutes > 0),
    ADD CONSTRAINT chk_place_group_size
        CHECK (max_group_size > 0);