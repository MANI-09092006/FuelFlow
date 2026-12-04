-- Optional invented demo master data. Register a Manager first, apply migration 005, then run this script.
DO $$ DECLARE mid BIGINT; petrol BIGINT; diesel BIGINT; BEGIN
 SELECT id INTO mid FROM app_users WHERE role='MANAGER' ORDER BY id LIMIT 1;
 IF mid IS NULL THEN RAISE EXCEPTION 'Create a Manager account before running demo seed data'; END IF;
 INSERT INTO products(name,current_price,manager_id) VALUES ('PETROL',102.50,mid) ON CONFLICT(manager_id,name) DO UPDATE SET current_price=EXCLUDED.current_price RETURNING id INTO petrol;
 INSERT INTO products(name,current_price,manager_id) VALUES ('DIESEL',91.25,mid) ON CONFLICT(manager_id,name) DO UPDATE SET current_price=EXCLUDED.current_price RETURNING id INTO diesel;
 INSERT INTO nozzles(code,product_id,current_meter,manager_id) VALUES ('P-01',petrol,12500.000,mid) ON CONFLICT(manager_id,code) DO NOTHING;
 INSERT INTO nozzles(code,product_id,current_meter,manager_id) VALUES ('D-01',diesel,9800.000,mid) ON CONFLICT(manager_id,code) DO NOTHING;
END $$;

-- Create worker accounts through the app's Worker / Attendant registration screen.
