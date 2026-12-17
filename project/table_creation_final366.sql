CREATE TABLE IF NOT EXISTS book (
              book_id serial PRIMARY KEY,
              book_title VARCHAR (50) NOT NULL,
              quantity int not null -- Total copies owned. Availability is quantity minus active book_in_loan rows

);

CREATE TABLE IF NOT EXISTS users (
       user_id serial PRIMARY KEY,
       first_name VARCHAR ( 20 ) NOT NULL,
       last_name VARCHAR ( 20 ) NOT NULL,
       email VARCHAR ( 255 ) UNIQUE NOT NULL

);

CREATE TABLE IF NOT EXISTS author (
       author_id serial PRIMARY KEY,
       first_name VARCHAR ( 20 ) NOT NULL,
       last_name VARCHAR ( 20 ) NOT NULL

);

CREATE TABLE IF NOT EXISTS written_by (
              book_id int not null,
              author_id int not null,
              PRIMARY KEY (book_id, author_id),
              FOREIGN KEY (book_id) REFERENCES book (book_id) ON DELETE CASCADE,
              FOREIGN KEY (author_id) REFERENCES author (author_id)

);

CREATE TABLE IF NOT EXISTS loan (
              loan_id serial PRIMARY KEY,
              user_id int not null,
              loan_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
              FOREIGN KEY (user_id) REFERENCES users (user_id)

);

ALTER TABLE loan
              ADD COLUMN IF NOT EXISTS loan_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP;

CREATE TABLE IF NOT EXISTS book_in_loan (
              loan_id int not null,
              book_id int not null,
              PRIMARY KEY (loan_id, book_id),
              FOREIGN KEY (loan_id) REFERENCES loan (loan_id) ON DELETE CASCADE,
              FOREIGN KEY (book_id) REFERENCES book (book_id)

);

CREATE INDEX IF NOT EXISTS author_name_idx
              ON author (last_name, first_name);

CREATE INDEX IF NOT EXISTS written_by_author_id_idx
              ON written_by (author_id);

CREATE INDEX IF NOT EXISTS loan_user_id_idx
              ON loan (user_id);

CREATE INDEX IF NOT EXISTS book_in_loan_book_id_idx
              ON book_in_loan (book_id);

CREATE OR REPLACE VIEW loan_details AS
              SELECT loan.loan_id,
                     loan.user_id,
                     users.first_name,
                     users.last_name,
                     users.email,
                     book_in_loan.book_id,
                     book.book_title,
                     loan.loan_date
              FROM loan
              JOIN users ON users.user_id = loan.user_id
              JOIN book_in_loan ON book_in_loan.loan_id = loan.loan_id
              JOIN book ON book.book_id = book_in_loan.book_id;

-- Quantities are total copies owned.
INSERT INTO book (book_title, quantity)
              VALUES ('The Library of Babel', 2),
                                  ('Moby Dick', 3);

INSERT INTO users (first_name, last_name, email)
              VALUES ('John', 'Doe', 'joe.d@gmail.com'),
                                  ('Jane', 'Doe', 'jane.d@gmail.com');

INSERT INTO author (first_name, last_name)
              VALUES ('Jorge Luis', 'Borges'),
                                  ('Herman', 'Melville');

INSERT INTO written_by (book_id, author_id)
              VALUES (1, 1),
                                  (2, 2);

INSERT INTO loan (loan_id, user_id)
              VALUES (1, 1),
                                  (2, 2);

INSERT INTO book_in_loan (loan_id, book_id)
              VALUES (1, 1),
                                  (1, 2),
                                  (2, 2);

SELECT setval(
              pg_get_serial_sequence('loan', 'loan_id'),
              (SELECT COALESCE(MAX(loan_id), 1) FROM loan),
              true
);

SELECT * FROM book;
SELECT * FROM users;
SELECT * FROM author;
SELECT * FROM written_by;
SELECT * FROM loan;
SELECT * FROM book_in_loan;
