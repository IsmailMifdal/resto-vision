-- Fausses alertes signalées par l'équipe, pour le journal du site et le taux de fausses alertes du bilan.
-- false_alarm_by_id : le compte qui l'a signalée. Il n'apparaît jamais dans un rapport ni dans un export.
ALTER TABLE rv_alert ADD COLUMN IF NOT EXISTS false_alarm_at timestamp(6) with time zone;
ALTER TABLE rv_alert ADD COLUMN IF NOT EXISTS false_alarm_reason varchar(20);
ALTER TABLE rv_alert ADD COLUMN IF NOT EXISTS false_alarm_by_id uuid REFERENCES rv_user (id);
CREATE INDEX IF NOT EXISTS rv_alert_created ON rv_alert (created_at);
