-- Insert sample movies
INSERT INTO movies (title, genre, duration, language, release_date, director, rating) VALUES
('The Dark Knight', 'Action', 152, 'English', '2008-07-18', 'Christopher Nolan', 9.0),
('Inception', 'Sci-Fi', 148, 'English', '2010-07-16', 'Christopher Nolan', 8.8),
('Parasite', 'Drama', 132, 'Korean', '2019-05-21', 'Bong Joon Ho', 8.6),
('The Shawshank Redemption', 'Drama', 142, 'English', '1994-09-23', 'Frank Darabont', 9.3),
('Spirited Away', 'Animation', 125, 'Japanese', '2001-07-20', 'Hayao Miyazaki', 8.6);

-- Insert sample customers
INSERT INTO customers (name, email, phone) VALUES
('John Doe', 'john.doe@example.com', '1234567890'),
('Jane Smith', 'jane.smith@example.com', '9876543210'),
('Robert Johnson', 'robert.j@example.com', '5551234567'),
('Emily Davis', 'emily.d@example.com', '4449876543');

-- Insert sample screens
INSERT INTO screens (screen_name, capacity) VALUES
('Screen 1', 150),
('Screen 2', 120),
('Screen 3', 200),
('Screen 4', 100);

-- Insert sample show times
INSERT INTO show_times (movie_id, show_time, screen, price, total_seats, available_seats) VALUES
(1, '2023-12-15 14:00:00', 'Screen 1', 12.50, 150, 150),
(1, '2023-12-15 18:00:00', 'Screen 1', 14.50, 150, 150),
(2, '2023-12-15 15:30:00', 'Screen 2', 11.50, 120, 120),
(3, '2023-12-15 16:00:00', 'Screen 3', 10.50, 200, 200),
(4, '2023-12-15 19:30:00', 'Screen 1', 9.50, 150, 150),
(5, '2023-12-15 17:00:00', 'Screen 4', 8.50, 100, 100);

-- Insert sample bookings
INSERT INTO bookings (show_id, customer_id, booking_date, total_amount, payment_status) VALUES
(1, 1, '2023-12-10 10:15:00', 25.00, 'CONFIRMED'),
(3, 2, '2023-12-11 11:30:00', 23.00, 'CONFIRMED'),
(5, 3, '2023-12-12 09:45:00', 19.00, 'CONFIRMED');

-- Insert sample booked seats
INSERT INTO booked_seats (booking_id, show_id, seat_number) VALUES
(1, 1, 'A1'),
(1, 1, 'A2'),
(2, 3, 'B5'),
(2, 3, 'B6'),
(3, 5, 'C3'),
(3, 5, 'C4');