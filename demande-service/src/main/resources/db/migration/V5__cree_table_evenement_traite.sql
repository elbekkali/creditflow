CREATE TABLE evenement_traite (
    id_evenement UUID PRIMARY KEY,
    traite_le    TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now()
);
