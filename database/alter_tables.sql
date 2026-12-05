USE academic_erp;

ALTER TABLE students
ADD CONSTRAINT fk_student_domain
FOREIGN KEY (domain) REFERENCES domains(domain_id)
ON DELETE RESTRICT ON UPDATE CASCADE;

ALTER TABLE employees
ADD CONSTRAINT fk_employee_department
FOREIGN KEY (department) REFERENCES departments(department_id)
ON DELETE RESTRICT ON UPDATE CASCADE;

ALTER TABLE domains
ADD CONSTRAINT uk_program_batch UNIQUE (program, batch);

ALTER TABLE domains
ADD CONSTRAINT chk_domain_capacity CHECK (capacity > 0);

ALTER TABLE departments
ADD CONSTRAINT chk_department_capacity CHECK (capacity > 0);

ALTER TABLE students
ADD CONSTRAINT chk_student_cgpa CHECK (cgpa BETWEEN 0 AND 10);

ALTER TABLE students
ADD CONSTRAINT chk_student_credits CHECK (total_credits >= 0);
