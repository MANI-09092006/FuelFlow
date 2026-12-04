-- FuelFlow complete shift workflow: configurable reconciliation limit and auditable lifecycle.
-- Run after 001_schema.sql and 003_shift_assignments.sql in Supabase SQL Editor.

ALTER TABLE shifts ADD COLUMN IF NOT EXISTS payments_entered BOOLEAN NOT NULL DEFAULT FALSE;

INSERT INTO station_settings(id, difference_limit) VALUES (1, 100.00)
ON CONFLICT (id) DO NOTHING;

-- The API now records named lifecycle actions with the authenticated actor.
-- Remove the older generic UPDATE-only trigger to avoid duplicate/inaccurate audit rows.
DROP TRIGGER IF EXISTS trg_log_shift_change ON shifts;

CREATE INDEX IF NOT EXISTS idx_audit_logs_entity_created
  ON audit_logs(entity_type, entity_id, created_at DESC);
CREATE INDEX IF NOT EXISTS idx_audit_logs_created
  ON audit_logs(created_at DESC);

-- Ensure database-level immutability remains active for approved shifts and their readings.
CREATE OR REPLACE FUNCTION protect_approved_shift() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
  IF OLD.status = 'APPROVED' THEN
    RAISE EXCEPTION 'Approved shifts are immutable';
  END IF;
  IF TG_OP = 'DELETE' THEN RETURN OLD; END IF;
  RETURN NEW;
END $$;

CREATE OR REPLACE FUNCTION protect_approved_reading() RETURNS trigger LANGUAGE plpgsql AS $$
DECLARE sid BIGINT; st TEXT;
BEGIN
  sid := CASE WHEN TG_OP = 'DELETE' THEN OLD.shift_id ELSE NEW.shift_id END;
  SELECT status INTO st FROM shifts WHERE id = sid;
  IF st = 'APPROVED' THEN RAISE EXCEPTION 'Readings of an approved shift are immutable'; END IF;
  IF TG_OP = 'DELETE' THEN RETURN OLD; END IF;
  RETURN NEW;
END $$;
