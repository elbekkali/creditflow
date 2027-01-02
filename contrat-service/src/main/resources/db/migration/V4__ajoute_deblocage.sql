ALTER TABLE contrat ADD COLUMN date_deblocage TIMESTAMP WITH TIME ZONE;
CREATE INDEX idx_contrat_statut ON contrat (statut);
