USE placify_console;

-- 1. Companies (IDs 1 to 4)
INSERT INTO companies (name, location, description) VALUES
('Google',    'Bangalore', 'Technology and Software Company'),
('Microsoft', 'Hyderabad', 'Software and Cloud Services'),
('Amazon',    'Bangalore', 'E-commerce and Cloud Computing'),
('Infosys',   'Pune',      'IT and Consulting Services');

-- 2. Users (IDs 1-4 = Students, IDs 5-6 = Recruiters)
INSERT INTO users (name, email, password, role) VALUES
('Aisha Khan',   'aisha@example.com',   '1234', 'STUDENT'),
('Rohan Mehta',  'rohan@example.com',   '1234', 'STUDENT'),
('Priya Sharma', 'priya@example.com',   '1234', 'STUDENT'),
('Meera Nair',   'meera@example.com',   '1234', 'STUDENT'),
('Neha Verma',   'neha@google.com',     '1234', 'RECRUITER'),
('Arjun Rao',    'arjun@microsoft.com', '1234', 'RECRUITER');

-- 3. Student Profiles
INSERT INTO students (user_id, branch, cgpa, skills, phone, batch, resume_url) VALUES
(1, 'CSE',  8.75, 'Java,SQL,Spring',          '9876543210', 2027, 'https://example.com/aisha.pdf'),
(2, 'ECE',  7.20, 'C++,Python',               '9876543211', 2026, NULL),
(3, 'IT',   8.40, 'Java,React,Git',           '9876543212', 2027, NULL),
(4, 'AIML', 9.10, 'Python,SQL,Machine Learning','9876543213', 2026, 'https://example.com/meera.pdf');

-- 4. Recruiter Profiles
INSERT INTO recruiters (user_id, company_id, designation) VALUES
(5, 1, 'Senior HR Recruiter'),
(6, 2, 'Technical Recruiter');

-- 5. Jobs (deadlines always in the future from today)
INSERT INTO jobs (recruiter_id, title, description, location, job_type, stipend, openings, min_cgpa, deadline) VALUES
(5, 'Software Engineer Intern',  'Build backend APIs using Java and MySQL.', 'Bangalore', 'Internship', 50000, 1, 8.00, DATE_ADD(CURDATE(), INTERVAL 30 DAY)),
(5, 'Frontend Developer Intern', 'Work on web UI components.',              'Remote', 'Internship', 35000, 2, 7.50, DATE_ADD(CURDATE(), INTERVAL 25 DAY)),
(6, 'Cloud Support Intern',      'Manage cloud deployments and Linux.',     'Hyderabad', 'Full-time', 45000, 2, 7.00, DATE_ADD(CURDATE(), INTERVAL 20 DAY)),
(6, 'Data Analyst Intern',       'Analyze datasets using Python and SQL.',  'Remote', 'Internship', 40000, 1, 8.50, DATE_ADD(CURDATE(), INTERVAL 15 DAY));

-- 6. Sample Applications (covers APPLIED, SHORTLISTED, and REJECTED).
-- Openings above already account for the non-rejected applications below
-- (job 1: 3 -> 1 with 2 live applications, job 3: rejected so it keeps its 2 slots, job 4: 2 -> 1).
INSERT INTO applications (student_id, job_id, applied_date, status) VALUES
(1, 1, CURDATE(), 'SHORTLISTED'),
(3, 1, CURDATE(), 'APPLIED'),
(4, 4, CURDATE(), 'APPLIED'),
(2, 3, CURDATE(), 'REJECTED');