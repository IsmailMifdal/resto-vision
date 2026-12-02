-- Mode « mesure » d'un pilote : 7 jours sans alertes pour mesurer l'attente avant RestoVision.
-- Les restaurants existants restent en mode actif.
ALTER TABLE rv_restaurant ADD COLUMN IF NOT EXISTS mode varchar(10) NOT NULL DEFAULT 'ACTIF';
ALTER TABLE rv_restaurant ADD COLUMN IF NOT EXISTS mode_since timestamp(6) with time zone;
ALTER TABLE rv_restaurant ADD COLUMN IF NOT EXISTS measure_days integer NOT NULL DEFAULT 7;
-- Dernière période de mesure (début et fin) : elle sert de période « avant » au bilan du pilote.
ALTER TABLE rv_restaurant ADD COLUMN IF NOT EXISTS measure_started_at timestamp(6) with time zone;
ALTER TABLE rv_restaurant ADD COLUMN IF NOT EXISTS measure_ended_at timestamp(6) with time zone;
