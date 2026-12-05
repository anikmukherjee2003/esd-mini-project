INSERT INTO course_specialisations (code, name, description, year, credits_required)
VALUES ('THEORY', 'Theory & Systems', 'Foundations of computing, systems, and algorithms.', 2026, 20);

INSERT INTO course_specialisations (code, name, description, year, credits_required)
VALUES ('DATA', 'Data Science', 'Methods and tools for extracting insight from data.', 2026, 20);

INSERT INTO courses (course_code, name, description, year, term, credits, capacity)
VALUES ('CS201', 'Design and Analysis of Algorithms', 'Algorithm design and analysis.', 2026, 1, 4, 60);

INSERT INTO courses (course_code, name, description, year, term, credits, capacity)
VALUES ('DS201', 'Introduction to Data Science', 'Core data science methods.', 2026, 1, 4, 50);

INSERT INTO specialisation_course (specialisation_id, course_id)
SELECT s.specialisation_id, c.course_id FROM course_specialisations s, courses c
WHERE s.code = 'THEORY' AND c.course_code = 'CS201';

INSERT INTO specialisation_course (specialisation_id, course_id)
SELECT s.specialisation_id, c.course_id FROM course_specialisations s, courses c
WHERE s.code = 'DATA' AND c.course_code = 'DS201';
