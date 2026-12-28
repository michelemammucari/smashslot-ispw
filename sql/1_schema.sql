-- Crea il database di SmashSlot.

-- as_cs: maiuscole e accenti contano, come nella versione demo
CREATE
DATABASE smashslot CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_as_cs;
USE smashslot;

CREATE TABLE utente
(
    email    VARCHAR(100) PRIMARY KEY,
    password VARCHAR(100) NOT NULL,
    nome     VARCHAR(50)  NOT NULL,
    ruolo    VARCHAR(20)  NOT NULL,
    CHECK (ruolo IN ('CLIENTE', 'CUOCO', 'GESTORE'))
);

CREATE TABLE prodotto_base
(
    nome             VARCHAR(50) PRIMARY KEY,
    prezzo_centesimi INT NOT NULL,
    tempo_minuti     INT NOT NULL,
    CHECK (prezzo_centesimi >= 0),
    CHECK (tempo_minuti >= 0)
);

CREATE TABLE aggiunta
(
    nome             VARCHAR(50) PRIMARY KEY,
    prezzo_centesimi INT NOT NULL,
    tempo_minuti     INT NOT NULL,
    CHECK (prezzo_centesimi >= 0),
    CHECK (tempo_minuti >= 0)
);

CREATE TABLE voucher
(
    codice           VARCHAR(30) PRIMARY KEY,
    sconto_centesimi INT     NOT NULL,
    usato            BOOLEAN NOT NULL,
    CHECK (sconto_centesimi > 0)
);

CREATE TABLE ordine
(
    numero         INT PRIMARY KEY,
    email_cliente  VARCHAR(100) NOT NULL,
    orario_ritiro  TIME         NOT NULL,
    stato          VARCHAR(20)  NOT NULL,
    codice_voucher VARCHAR(30) UNIQUE, -- NULL = nessun voucher; UNIQUE = vale per un ordine solo
    FOREIGN KEY (email_cliente) REFERENCES utente (email),
    FOREIGN KEY (codice_voucher) REFERENCES voucher (codice),
    CHECK (stato IN ('IN_CODA', 'IN_PREPARAZIONE', 'PRONTO'))
);

-- i panini di un ordine: posizione 1, 2, 3...
CREATE TABLE prodotto_ordine
(
    numero_ordine INT         NOT NULL,
    posizione     INT         NOT NULL,
    nome_base     VARCHAR(50) NOT NULL,
    PRIMARY KEY (numero_ordine, posizione),
    FOREIGN KEY (numero_ordine) REFERENCES ordine (numero),
    FOREIGN KEY (nome_base) REFERENCES prodotto_base (nome)
);

-- le aggiunte di un panino: la stessa può comparire due volte, quindi serve la posizione
CREATE TABLE aggiunta_prodotto
(
    numero_ordine      INT         NOT NULL,
    posizione_prodotto INT         NOT NULL,
    posizione          INT         NOT NULL,
    nome_aggiunta      VARCHAR(50) NOT NULL,
    PRIMARY KEY (numero_ordine, posizione_prodotto, posizione),
    FOREIGN KEY (numero_ordine, posizione_prodotto) REFERENCES prodotto_ordine (numero_ordine, posizione),
    FOREIGN KEY (nome_aggiunta) REFERENCES aggiunta (nome)
);