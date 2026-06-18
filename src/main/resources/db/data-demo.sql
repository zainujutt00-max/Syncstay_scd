-- SyncStay seed data (runs after schema on startup).
-- Platform admin: admin@syncstay.com / 123456 (hardcoded in AppStateService).
-- Other users register via the app.

INSERT INTO meta (meta_key, meta_value)
SELECT 'schema_version', '2'
WHERE NOT EXISTS (SELECT 1 FROM meta WHERE meta_key = 'schema_version');

INSERT INTO meta (meta_key, meta_value)
SELECT 'app_name', 'SyncStay'
WHERE NOT EXISTS (SELECT 1 FROM meta WHERE meta_key = 'app_name');
