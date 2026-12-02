-- Alerte « boîtier hors ligne » au fondateur : heures de service du restaurant (on ne prévient que quand la
-- salle tourne) et coupure déjà signalée (une notification à la coupure, une au retour, pas plus).
ALTER TABLE rv_restaurant ADD COLUMN IF NOT EXISTS service_hours varchar(100) NOT NULL DEFAULT '11:30-14:30,19:00-22:30';
ALTER TABLE rv_edge_box ADD COLUMN IF NOT EXISTS offline_notice_at timestamp(6) with time zone;
