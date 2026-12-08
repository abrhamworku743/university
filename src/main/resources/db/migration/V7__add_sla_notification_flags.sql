ALTER TABLE incidents ADD COLUMN IF NOT EXISTS sla_escalation_notified_at TIMESTAMP;
ALTER TABLE incidents ADD COLUMN IF NOT EXISTS sla_breach_notified_at TIMESTAMP;
