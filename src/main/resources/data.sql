INSERT INTO country (name, population, continent, image, official_registry_code, admin_notes) VALUES
('Belgium', 12, 'EUROPE', '/images/belgium.png', 'BE-7052', 'Security level: standard. Hosted multiple Olympics.'),
('United States', 340, 'NORTH_AMERICA', '/images/unitedstates.png', 'US-9901', 'Top medal earner globally. High security venue.'),
('Jamaica', 3, 'NORTH_AMERICA', '/images/jamaica.png', 'JM-4421', 'Focus on track and field data integrity.'),
('Norway', 6, 'EUROPE', '/images/norway.png', 'NO-0032', 'Winter sports powerhouse. Private training logs available.'),
('Japan', 125, 'ASIA', '/images/japan.png', 'JP-8812', 'Host of Tokyo 2020. Advanced technological integration.'),
('Kenya', 56, 'AFRICA', '/images/kenya.png', 'KE-5510', 'High altitude training center records.');

INSERT INTO sport (name, event_date, category) VALUES
('100m Sprint', '2024-08-01', 'TRACK'),
('200m Freestyle', '2024-08-02', 'AQUATIC'),
('Cross-Country Skiing', '2022-02-10', 'SNOW_SPORTS'),
('Judo', '2024-07-30', 'MARTIAL_ARTS'),
('Marathon', '2024-08-10', 'TRACK'),
('Heptathlon', '2024-08-06', 'TRACK');

INSERT INTO application_user(username, password, role) VALUES
('admin', '$2a$12$7mBvVoXTWIF.9bXjfBxT2OVwmUKgB63aPLc9N1r8sO1otvL49RrhG', 'ADMIN'),
('user', '$2a$12$7mBvVoXTWIF.9bXjfBxT2OVwmUKgB63aPLc9N1r8sO1otvL49RrhG', 'USER'),
('guest', '$2a$12$7mBvVoXTWIF.9bXjfBxT2OVwmUKgB63aPLc9N1r8sO1otvL49RrhG', 'USER'),
('Daan', '$2a$12$K/6uomtklaZvHQlvT29tiOnbdlVW3.hzr53X9yXlqiErRArDSc2p.', 'ADMIN');

INSERT INTO athlete (
    name, active, birth_date, picture, height, country_id, user_id,
    athlete_type, school, guardian_name, max_competition_level
) VALUES
('Usain Bolt',          false, '1986-08-21', '/images/Usain_bolt.png',       1.95, 3, (SELECT id FROM application_user WHERE username = 'admin'), 'SENIOR', NULL, NULL, NULL),
('Katie Ledecky',       true,  '1997-03-17', '/images/KatieLedecky.png',     1.83, 2, (SELECT id FROM application_user WHERE username = 'user'),  'SENIOR', NULL, NULL, NULL),
('Therese Johaug',      false, '1988-06-25', '/images/ThereseJohaug.png',    1.62, 4, (SELECT id FROM application_user WHERE username = 'guest'), 'SENIOR', NULL, NULL, NULL),
('Shohei Ono',          true,  '1992-02-03', '/images/ShoheiOno.png',        1.70, 5, (SELECT id FROM application_user WHERE username = 'Daan'),  'SENIOR', NULL, NULL, NULL),
('Eliud Kipchoge',      true,  '1984-11-05', '/images/EliudKipchoge.png',    1.67, 6, (SELECT id FROM application_user WHERE username = 'admin'), 'SENIOR', NULL, NULL, NULL),
('Nafissatou Thiam',    true,  '1994-08-19', '/images/NafissatouThiam.png',  1.84, 1, (SELECT id FROM application_user WHERE username = 'user'),  'SENIOR', NULL, NULL, NULL),
('Lucas Van den Broeck',true,  '2010-05-14', NULL,                           1.65, 1, (SELECT id FROM application_user WHERE username = 'Daan'),  'JUNIOR', 'Antwerp Sports High School', 'Peter Van den Broeck', 'OLYMPIC');

INSERT INTO medalist (athlete_id, sport_id, medal, score) VALUES
(1, 1, 'GOLD', 9.58),
(7, 1, 'SILVER', 10.12),
(2, 2, 'GOLD', 1.54),
(3, 3, 'GOLD', 45.3),
(4, 4, 'GOLD', 0),
(5, 5, 'GOLD', 120.5),
(6, 6, 'GOLD', 7000),
(2, 5, 'SILVER', 125.0),
(1, 5, 'BRONZE', 130.2),
(3, 6, 'SILVER', 6800),
(6, 1, 'BRONZE', 10.5);