-- Initialize Database with Sample Data

-- Create Database
CREATE DATABASE IF NOT EXISTS online_exam;
USE online_exam;

-- Subject Table
CREATE TABLE IF NOT EXISTS subject (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    total_questions INT DEFAULT 0
);

-- Student Table
CREATE TABLE IF NOT EXISTS student (
    id INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(100) UNIQUE NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    name VARCHAR(100) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Admin Table
CREATE TABLE IF NOT EXISTS admin (
    id INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(100) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    name VARCHAR(100) NOT NULL
);

-- Question Table
CREATE TABLE IF NOT EXISTS question (
    id INT PRIMARY KEY AUTO_INCREMENT,
    subject_id INT NOT NULL,
    question_text VARCHAR(500) NOT NULL,
    option_a VARCHAR(200) NOT NULL,
    option_b VARCHAR(200) NOT NULL,
    option_c VARCHAR(200) NOT NULL,
    option_d VARCHAR(200) NOT NULL,
    correct_answer VARCHAR(50) NOT NULL,
    FOREIGN KEY (subject_id) REFERENCES subject(id)
);

-- Result Table
CREATE TABLE IF NOT EXISTS result (
    id INT PRIMARY KEY AUTO_INCREMENT,
    student_id INT NOT NULL,
    subject_id INT NOT NULL,
    marks_obtained INT,
    total_marks INT,
    percentage DECIMAL(5,2),
    attempted_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (student_id) REFERENCES student(id),
    FOREIGN KEY (subject_id) REFERENCES subject(id)
);

-- Exam Response Table
CREATE TABLE IF NOT EXISTS exam_response (
    id INT PRIMARY KEY AUTO_INCREMENT,
    student_id INT NOT NULL,
    question_id INT NOT NULL,
    selected_answer VARCHAR(50),
    FOREIGN KEY (student_id) REFERENCES student(id),
    FOREIGN KEY (question_id) REFERENCES question(id)
);

-- ============================================
-- INSERT SAMPLE DATA
-- ============================================

-- Insert Subjects
INSERT INTO subject (name, total_questions) VALUES
('Java', 0),
('C Programming', 0),
('Python', 0),
('Aptitude', 0),
('English', 0);

-- Insert Admin User (username: admin, password: admin123)
INSERT INTO admin (username, password, name) VALUES
('admin', 'admin123', 'Admin User');

-- Insert Sample Students (Optional - for testing)
INSERT INTO student (username, email, password, name, created_at) VALUES
('student1', 'student1@example.com', 'pass123', 'John Doe', NOW()),
('student2', 'student2@example.com', 'pass123', 'Jane Smith', NOW());

-- Sample Questions for Java (Subject ID = 1)
INSERT INTO question (subject_id, question_text, option_a, option_b, option_c, option_d, correct_answer) VALUES
(1, 'What is the output of System.out.println(10 + 20 + "30")?', '30', '3030', '1020', '102030', 'B'),
(1, 'Which of the following is NOT a primitive data type in Java?', 'int', 'float', 'String', 'boolean', 'C'),
(1, 'What is the default value of a String variable in Java?', '0', 'null', 'empty string', 'undefined', 'B'),
(1, 'Which keyword is used to create an object in Java?', 'create', 'new', 'make', 'instantiate', 'B'),
(1, 'What is the size of int data type in Java?', '2 bytes', '4 bytes', '8 bytes', '1 byte', 'B');

-- Sample Questions for Python (Subject ID = 3)
INSERT INTO question (subject_id, question_text, option_a, option_b, option_c, option_d, correct_answer) VALUES
(3, 'Which symbol is used for comments in Python?', '//', '/*', '#', '--', 'C'),
(3, 'How do you create a function in Python?', 'function myFunc()', 'def myFunc():', 'create myFunc()', 'function myFunc:', 'B'),
(3, 'What is the correct way to create a list in Python?', 'mylist[1, 2, 3]', 'mylist = {1, 2, 3}', 'mylist = [1, 2, 3]', 'mylist = (1, 2, 3)', 'C'),
(3, 'Which method is used to add an element to a list?', 'add()', 'push()', 'append()', 'insert()', 'C'),
(3, 'What is the output of print(type(5.0))?', 'int', 'float', 'str', 'number', 'B');

-- Sample Questions for Aptitude (Subject ID = 4)
INSERT INTO question (subject_id, question_text, option_a, option_b, option_c, option_d, correct_answer) VALUES
(4, 'If 2x + 3 = 11, what is the value of x?', '3', '4', '5', '6', 'B'),
(4, 'What is 25% of 200?', '25', '50', '75', '100', 'B'),
(4, 'If a train travels 60 km in 1 hour, how far will it travel in 2.5 hours?', '120', '150', '180', '200', 'B'),
(4, 'What is the next number in the series: 2, 4, 8, 16, ?', '24', '28', '32', '36', 'C'),
(4, 'If the cost price is Rs 100 and profit is 20%, what is the selling price?', '120', '110', '125', '140', 'A');
