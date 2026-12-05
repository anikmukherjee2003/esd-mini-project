INSERT INTO course_specialisations (name, description)
SELECT 'Theory & Systems', 'Foundations of computing, systems, and algorithms.'
WHERE NOT EXISTS (
    SELECT 1 FROM course_specialisations WHERE name = 'Theory & Systems'
);

INSERT INTO course_specialisations (name, description)
SELECT 'Data Science', 'Methods and tools for extracting insight from data.'
WHERE NOT EXISTS (
    SELECT 1 FROM course_specialisations WHERE name = 'Data Science'
);

INSERT INTO courses (code, title)
SELECT 'CS201', 'Design and Analysis of Algorithms'
WHERE NOT EXISTS (SELECT 1 FROM courses WHERE code = 'CS201');

INSERT INTO courses (code, title)
SELECT 'CS301', 'Operating Systems'
WHERE NOT EXISTS (SELECT 1 FROM courses WHERE code = 'CS301');

INSERT INTO courses (code, title)
SELECT 'DS201', 'Introduction to Data Science'
WHERE NOT EXISTS (SELECT 1 FROM courses WHERE code = 'DS201');

INSERT INTO specialisation_course (course_id, specialisation_id)
SELECT c.id, s.id
FROM courses c
JOIN course_specialisations s ON s.name = 'Theory & Systems'
WHERE c.code IN ('CS201', 'CS301')
  AND NOT EXISTS (
      SELECT 1 FROM specialisation_course sc
      WHERE sc.course_id = c.id AND sc.specialisation_id = s.id
  );

INSERT INTO specialisation_course (course_id, specialisation_id)
SELECT c.id, s.id
FROM courses c
JOIN course_specialisations s ON s.name = 'Data Science'
WHERE c.code = 'DS201'
  AND NOT EXISTS (
      SELECT 1 FROM specialisation_course sc
      WHERE sc.course_id = c.id AND sc.specialisation_id = s.id
  );
