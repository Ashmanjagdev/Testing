SELECT transaction_ref, payer_vpa, payee_vpa, amount, type, status, remarks, created_at
FROM upi_transactions
WHERE account_id = 'ACC000001'
  AND created_at >= '2026-10-01 00:00:00+05:30'
  AND created_at <  '2026-11-01 00:00:00+05:30'
  AND amount BETWEEN 0 AND 9999999999999.99
ORDER BY created_at DESC, id DESC
LIMIT 21 OFFSET 0;

SELECT transaction_ref, payer_vpa, payee_vpa, amount, type, status, remarks, created_at
FROM upi_transactions
WHERE account_id = 'ACC000001'
  AND created_at >= '2026-09-01 00:00:00+05:30'
  AND created_at <  '2026-10-01 00:00:00+05:30'
  AND amount BETWEEN 0 AND 9999999999999.99
ORDER BY created_at DESC, id DESC
LIMIT 21 OFFSET 0;

SELECT transaction_ref, payer_vpa, payee_vpa, amount, type, status, remarks, created_at
FROM upi_transactions
WHERE account_id = 'ACC000001'
  AND created_at >= '2026-09-15 00:00:00+05:30'
  AND created_at <  '2026-10-21 00:00:00+05:30'
  AND amount BETWEEN 500 AND 25000
ORDER BY created_at DESC, id DESC
LIMIT 21 OFFSET 20;

BEGIN READ ONLY;
DECLARE export_cursor NO SCROLL CURSOR FOR
    SELECT transaction_ref, payer_vpa, payee_vpa, amount, type, status, remarks, created_at
    FROM upi_transactions
    WHERE account_id = 'ACC000001'
      AND created_at >= '2026-09-01 00:00:00+05:30'
      AND created_at <  '2026-11-01 00:00:00+05:30'
      AND amount BETWEEN 0 AND 9999999999999.99
    ORDER BY created_at DESC, id DESC;
FETCH 1000 FROM export_cursor;
CLOSE export_cursor;
COMMIT;

EXPLAIN (ANALYZE, BUFFERS)
SELECT transaction_ref, amount, created_at
FROM upi_transactions
WHERE account_id = 'ACC000001'
  AND created_at >= '2026-10-01 00:00:00+05:30'
  AND created_at <  '2026-11-01 00:00:00+05:30'
ORDER BY created_at DESC, id DESC
LIMIT 21;
