ALTER TABLE demande ADD COLUMN cree_le TIMESTAMPTZ NOT NULL DEFAULT now();
CREATE INDEX idx_demande_statut_cree_le ON demande (statut, cree_le);
