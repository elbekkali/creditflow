CREATE TABLE demande (
    id                 UUID           PRIMARY KEY,
    montant            NUMERIC(12, 2) NOT NULL,
    duree_en_mois      INTEGER        NOT NULL,
    revenus_mensuels   NUMERIC(12, 2) NOT NULL,
    charges_mensuelles NUMERIC(12, 2) NOT NULL,
    statut             VARCHAR(20)    NOT NULL
);
