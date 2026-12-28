-- Dati iniziali, gli stessi della versione demo
USE smashslot;

INSERT INTO utente (email, password, nome, ruolo)
VALUES ('mike@example.com', '1234', 'mike', 'CLIENTE'),
       ('test@example.com', '5678', 'test', 'CUOCO'),
       ('admin@example.com', '9101', 'admin', 'GESTORE');

INSERT INTO prodotto_base (nome, prezzo_centesimi, tempo_minuti)
VALUES ('Smash Classic', 500, 10),
       ('Smash Crispy', 1000, 10),
       ('Smash Chicken', 700, 10);

INSERT INTO aggiunta (nome, prezzo_centesimi, tempo_minuti)
VALUES ('Bacon', 100, 3),
       ('Cheddar', 100, 3),
       ('Cipolla', 200, 3),
       ('Jalapeño', 150, 1);

INSERT INTO voucher (codice, sconto_centesimi, usato)
VALUES ('BENVENUTO5', 500, FALSE),
       ('USATO7', 700, TRUE);