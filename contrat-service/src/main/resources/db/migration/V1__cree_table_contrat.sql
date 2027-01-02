CREATE TABLE contrat (
    id            UUID           PRIMARY KEY,
    id_demande    UUID           NOT NULL UNIQUE,
    montant       NUMERIC(12, 2) NOT NULL,
    duree_en_mois INTEGER        NOT NULL,
    taux_annuel   NUMERIC(5, 2)  NOT NULL,
    mensualite    NUMERIC(12, 2) NOT NULL,
    statut        VARCHAR(20)    NOT NULL
);
