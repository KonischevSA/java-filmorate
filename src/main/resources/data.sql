MERGE INTO genres (NAME)
    KEY (NAME)
    VALUES ('Комедия'),
           ('Драма'),
           ('Мультфильм'),
           ('Триллер'),
           ('Документальный'),
           ('Боевик');

MERGE INTO ratings (NAME)
    KEY (NAME)
    VALUES ('G'),
           ('PG'),
           ('PG-13'),
           ('R'),
           ('NC-17');
