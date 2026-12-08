INSERT INTO Plan (name, price, duration_days, monthly_class_limit) VALUES
    ('Basic',        29.90,  30,   8),
    ('Premium',      49.90,  30, NULL),
    ('Annual',      399.00, 365, NULL),
    ('Founder',     999.00, NULL, NULL),
    ('Trial Month',   9.90,  30,   2);

INSERT INTO ClassType (name, description) VALUES
    ('Yoga',     'Stretching, balance and breathing'),
    ('Spinning', 'High-intensity indoor cycling'),
    ('Boxing',   'Technique and conditioning'),
    ('Pilates',  'Core strength and posture');

INSERT INTO Trainer (name, specialisation) VALUES
    ('Jonas Kazlauskas',      'Strength training'),
    ('Egle Petrauskiene',     'Yoga and Pilates'),
    ('Tomas Vaitkus',         'Boxing'),
    ('Ruta Jankauskaite',     'Cardio and spinning');

INSERT INTO Member (first_name, last_name, birth_date, street, city, postal_code) VALUES
    ('Mantas',  'Kazlauskas',    '1998-03-14', 'Gedimino pr. 12',   'Vilnius', 'LT-01103'),
    ('Ieva',    'Petrauskaite',  '2001-07-22', 'Ukmerges g. 45',    'Vilnius', 'LT-08105'),
    ('Lukas',   'Jankauskas',    '1995-11-02', 'Laisves al. 80',    'Kaunas',  'LT-44250'),
    ('Gabija',  'Stankeviciute', '2003-01-30', 'Pilies g. 7',       'Vilnius', 'LT-01123'),
    ('Dovydas', 'Vaitkus',       '1989-05-09', 'Taikos pr. 61',     'Klaipeda','LT-94200'),
    ('Austeja', 'Balciunaite',   '1999-09-17', 'Savanoriu pr. 120', 'Vilnius', 'LT-03150');

INSERT INTO MemberEmail (member_id, email) VALUES
    (1, 'mantas.kazlauskas@example.com'),
    (1, 'mantas.k@example.org'),
    (2, 'ieva.petrauskaite@example.com'),
    (3, 'lukas.jankauskas@example.com'),
    (4, 'gabija.stankeviciute@example.com'),
    (5, 'dovydas.vaitkus@example.com'),
    (6, 'austeja.balciunaite@example.com');

INSERT INTO MemberPhone (member_id, phone) VALUES
    (1, '+37060011111'),
    (1, '+37060022222'),
    (2, '+37060033333'),
    (3, '+37060044444'),
    (4, '+37060055555'),
    (5, '+37060066666'),
    (6, '+37060077777');

INSERT INTO TrainerEmail (trainer_id, email) VALUES
    (1, 'jonas.kazlauskas@gym.example.com'),
    (2, 'egle.petrauskiene@gym.example.com'),
    (3, 'tomas.vaitkus@gym.example.com'),
    (4, 'ruta.jankauskaite@gym.example.com'),
    (4, 'ruta.cardio@example.org');

INSERT INTO TrainerPhone (trainer_id, phone) VALUES
    (1, '+37061011111'),
    (2, '+37061022222'),
    (3, '+37061033333'),
    (4, '+37061044444'),
    (4, '+37061055555');

INSERT INTO Subscription (member_id, plan_id, start_date, end_date) VALUES
    (1, 1, '2026-11-15', '2026-12-15'),
    (2, 2, '2026-11-20', '2026-12-20'),
    (3, 3, '2026-06-01', '2027-06-01'),
    (4, 1, '2026-09-01', '2026-09-30'),
    (5, 4, '2026-01-01', NULL),
    (6, 5, '2026-12-01', '2026-12-31');

INSERT INTO GroupClass (title, start_time, room, capacity, class_type_id) VALUES
    ('Morning Yoga',   '2026-12-07 08:00', 'Studio A',   15, 1),
    ('Spin Power',     '2026-12-07 18:00', 'Spin Room',  12, 2),
    ('Boxing Basics',  '2026-12-08 19:00', 'Ring',        3, 3),
    ('Evening Pilates','2026-12-09 19:30', 'Studio A',   10, 4),
    ('Weekend Yoga',   '2026-12-12 10:00', 'Studio A',   15, 1),
    ('Spin Express',   '2026-12-14 07:00', 'Spin Room',  12, 2),
    ('New Year Yoga',  '2027-01-05 09:00', 'Studio A',   15, 1);

INSERT INTO ClassTrainer (class_id, trainer_id) VALUES
    (1, 2),
    (2, 4),
    (3, 3),
    (4, 2),
    (5, 2),
    (5, 1),
    (6, 4),
    (7, 2);

INSERT INTO Booking (subscription_id, class_id, booked_at, status) VALUES
    (1, 1, '2026-12-01 09:15', 'booked'),
    (2, 1, '2026-12-02 10:00', 'booked'),
    (3, 1, '2026-12-02 11:30', 'booked'),
    (6, 1, '2026-12-02 12:00', 'booked'),
    (6, 2, '2026-12-02 12:05', 'booked'),
    (2, 3, '2026-12-02 12:10', 'booked'),
    (3, 3, '2026-12-02 12:15', 'booked'),
    (5, 3, '2026-12-02 12:20', 'booked'),
    (1, 5, '2026-12-03 08:00', 'booked'),
    (5, 5, '2026-12-03 08:30', 'booked'),
    (1, 6, '2026-12-03 09:00', 'cancelled'),
    (3, 6, '2026-12-03 09:10', 'booked'),
    (3, 7, '2026-12-04 15:00', 'booked');

INSERT INTO Booking (subscription_id, class_id) VALUES
    (2, 4),
    (3, 4);

INSERT INTO PersonalSession (start_time, duration_minutes, trainer_id) VALUES
    ('2026-12-07 10:00', 60, 1),
    ('2026-12-08 17:00', 45, 3),
    ('2026-12-09 12:00', 60, 4),
    ('2026-12-10 18:00', 90, 1);

INSERT INTO Session (session_id, member_id) VALUES
    (1, 1),
    (2, 3),
    (3, 2),
    (4, 3),
    (4, 5);

REFRESH MATERIALIZED VIEW PlanStatistics;