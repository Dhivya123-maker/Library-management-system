-- ======================================
-- V2: Seed Data
-- ======================================

INSERT INTO books (title, author, isbn, category, total_copies, available_copies, shelf_location) VALUES
('Clean Code', 'Robert C. Martin', '9780132350884', 'Software Engineering', 3, 3, 'A1-01'),
('The Pragmatic Programmer', 'Andrew Hunt', '9780201616224', 'Software Engineering', 2, 2, 'A1-02'),
('Design Patterns', 'Gang of Four', '9780201633610', 'Software Engineering', 2, 2, 'A1-03'),
('Spring Boot in Action', 'Craig Walls', '9781617292545', 'Java', 2, 2, 'B2-01'),
('Effective Java', 'Joshua Bloch', '9780134685991', 'Java', 3, 3, 'B2-02'),
('Java: The Complete Reference', 'Herbert Schildt', '9781260440232', 'Java', 2, 2, 'B2-03'),
('The Lean Startup', 'Eric Ries', '9780307887894', 'Business', 2, 2, 'C3-01'),
('Thinking, Fast and Slow', 'Daniel Kahneman', '9780374533557', 'Psychology', 1, 1, 'D4-01'),
('Sapiens', 'Yuval Noah Harari', '9780062316097', 'History', 2, 2, 'D4-02'),
('Deep Work', 'Cal Newport', '9781455586691', 'Productivity', 2, 2, 'C3-02');

INSERT INTO members (name, email, phone, status) VALUES
('Alice Johnson', 'alice.johnson@example.com', '9876543210', 'ACTIVE'),
('Bob Smith', 'bob.smith@example.com', '9876543211', 'ACTIVE'),
('Carol White', 'carol.white@example.com', '9876543212', 'ACTIVE'),
('David Brown', 'david.brown@example.com', '9876543213', 'INACTIVE');
