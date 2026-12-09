SELECT n.nspname AS schema_name,
       p.proname AS procedure_name,
       pg_get_function_identity_arguments(p.oid) AS parameters
FROM pg_catalog.pg_proc p
JOIN pg_catalog.pg_namespace n ON n.oid = p.pronamespace
WHERE p.prokind = 'p'
  AND n.nspname = 'public'
  AND (left(p.proname, 4) = 'app_' OR left(p.proname, 6) = 'share_')
ORDER BY p.proname;
