INSERT INTO country (name, population, continent, image) VALUES
                                                             ('Belgium', 12, 'EUROPE', '/images/belgium.png'),
                                                             ('United States', 340, 'NORTH_AMERICA', '/images/unitedstates.png'),
                                                             ('Jamaica', 3, 'NORTH_AMERICA', '/images/jamaica.png'),
                                                             ('Norway', 6, 'EUROPE', '/images/norway.png'),
                                                             ('Japan', 125, 'ASIA', '/images/japan.png'),
                                                             ('Kenya', 56, 'AFRICA', '/images/kenya.png');

INSERT INTO sport (name, event_date, category) VALUES
                                                   ('100m Sprint', '2024-08-01', 'TRACK'),
                                                   ('200m Freestyle', '2024-08-02', 'AQUATIC'),
                                                   ('Cross-Country Skiing', '2022-02-10', 'SNOW_SPORTS'),
                                                   ('Judo', '2024-07-30', 'MARTIAL_ARTS'),
                                                   ('Marathon', '2024-08-10', 'TRACK'),
                                                   ('Heptathlon', '2024-08-06', 'TRACK');

INSERT INTO athlete (
    name, active, birth_date, picture, height, country_id,
    athlete_type, school, guardian_name, max_competition_level
) VALUES
      ('Usain Bolt', false, '1986-08-21', '/images/Usain_bolt.png', 1.95, 3, 'SENIOR', NULL, NULL, NULL),
      ('Katie Ledecky', true, '1997-03-17', '/images/KatieLedecky.png', 1.83, 2, 'SENIOR', NULL, NULL, NULL),
      ('Therese Johaug', false, '1988-06-25', '/images/ThereseJohaug.png', 1.62, 4, 'SENIOR', NULL, NULL, NULL),
      ('Shohei Ono', true, '1992-02-03', '/images/ShoheiOno.png', 1.70, 5, 'SENIOR', NULL, NULL, NULL),
      ('Eliud Kipchoge', true, '1984-11-05', '/images/EliudKipchoge.png', 1.67, 6, 'SENIOR', NULL, NULL, NULL),
      ('Nafissatou Thiam', true, '1994-08-19', '/images/NafissatouThiam.png', 1.84, 1, 'SENIOR', NULL, NULL, NULL),
      ('Lucas Van den Broeck', true, '2010-05-14', NULL, 1.65, 1, 'JUNIOR', 'Antwerp Sports High School', 'Peter Van den Broeck', 'OLYMPIC');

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


INSERT INTO application_user(username, password)
VALUES( 'Daan', '$2a$12$K/6uomtklaZvHQlvT29tiOnbdlVW3.hzr53X9yXlqiErRArDSc2p.'),
       ('Alexandra', '$2a$12$CM.z4coRpoLZsby5zGhoD.8XtdQ.ibrQGx3NNQOkptQb6xnuxQPfG');
