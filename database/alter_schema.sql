-- Migrate the original direct courses.specialisation_id relationship.
CREATE TABLE IF NOT EXISTS specialisation_course (
    course_id BIGINT NOT NULL,
    specialisation_id BIGINT NOT NULL,
    CONSTRAINT pk_specialisation_course PRIMARY KEY (course_id, specialisation_id),
    CONSTRAINT fk_sc_course FOREIGN KEY (course_id)
        REFERENCES courses(id) ON DELETE CASCADE,
    CONSTRAINT fk_sc_specialisation FOREIGN KEY (specialisation_id)
        REFERENCES course_specialisations(id) ON DELETE RESTRICT
);

CREATE INDEX IF NOT EXISTS idx_sc_specialisation ON specialisation_course(specialisation_id);

INSERT INTO specialisation_course (course_id, specialisation_id)
SELECT c.id, c.specialisation_id
FROM courses c
WHERE c.specialisation_id IS NOT NULL
  AND NOT EXISTS (
      SELECT 1
      FROM specialisation_course sc
      WHERE sc.course_id = c.id
        AND sc.specialisation_id = c.specialisation_id
  );
