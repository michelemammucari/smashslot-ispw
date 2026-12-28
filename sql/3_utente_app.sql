-- Utente con cui si collega l'applicazione
CREATE USER 'smashslot_app'@'localhost' IDENTIFIED BY RANDOM PASSWORD;

GRANT SELECT ON smashslot.* TO 'smashslot_app'@'localhost';

GRANT INSERT ON smashslot.utente TO 'smashslot_app'@'localhost';
GRANT INSERT ON smashslot.voucher TO 'smashslot_app'@'localhost';
GRANT INSERT ON smashslot.ordine TO 'smashslot_app'@'localhost';
GRANT INSERT ON smashslot.prodotto_ordine TO 'smashslot_app'@'localhost';
GRANT INSERT ON smashslot.aggiunta_prodotto TO 'smashslot_app'@'localhost';

-- di un voucher cambia solo "usato", di un ordine solo lo stato
GRANT UPDATE (usato) ON smashslot.voucher TO 'smashslot_app'@'localhost';
GRANT UPDATE (stato) ON smashslot.ordine TO 'smashslot_app'@'localhost';

