USE academic_erp;

START TRANSACTION;

INSERT INTO domains (domain_id, program, batch, capacity, qualification)
VALUES
(1, 'M.Tech CSE', 2026, 120, 'B.Tech or equivalent'),
(2, 'M.Tech ECE', 2026, 60, 'B.Tech or equivalent'),
(3, 'iM.Tech CSE', 2026, 150, 'Class XII'),
(4, 'iM.Tech ECE', 2026, 90, 'Class XII'),
(5, 'MS by Research', 2026, 30, 'Relevant UG degree'),
(6, 'M.Tech CSE', 2025, 120, 'B.Tech or equivalent');

INSERT INTO departments (department_id, name, capacity)
VALUES (1, 'Admin', 20), (2, 'Accounts', 15),
       (3, 'Outreach', 10), (4, 'Academic', 30);

INSERT INTO students
(roll_number, first_name, last_name, email, cgpa, total_credits, graduation_year, domain)
VALUES
('DEMO001', 'Rahul', 'Sharma', 'rahul@example.com', 8.50, 20, 2028, 1),
('DEMO002', 'Aman', 'Gupta', 'aman@example.com', 8.20, 20, 2028, 1),
('DEMO003', 'Priya', 'Singh', 'priya@example.com', 9.10, 20, 2028, 1),
('DEMO004', 'Rohan', 'Verma', 'rohan@example.com', 7.90, 20, 2028, 1),
('DEMO005', 'Neha', 'Yadav', 'neha@example.com', 8.70, 20, 2028, 2),
('DEMO006', 'Aditya', 'Kumar', 'aditya@example.com', 8.30, 20, 2028, 2),
('DEMO007', 'Anjali', 'Mishra', 'anjali@example.com', 9.00, 20, 2031, 3),
('DEMO008', 'Vivek', 'Patel', 'vivek@example.com', 8.40, 20, 2031, 3),
('DEMO009', 'Saurabh', 'Jain', 'saurabh@example.com', 8.60, 40, 2027, 6),
('DEMO010', 'Sneha', 'Shah', 'sneha@example.com', 9.20, 40, 2027, 6);

-- Placeholder identities; update locally for Google OAuth testing.
INSERT INTO employees (first_name, last_name, email, title, department)
VALUES
('Admin', 'User', 'admin@example.com', 'Administrative Officer', 1),
('Normal', 'User', 'user@example.com', 'Accounts Officer', 2);

COMMIT;
