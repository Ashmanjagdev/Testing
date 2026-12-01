BEGIN;

INSERT INTO upi_transactions (transaction_ref, account_id, payer_vpa, payee_vpa, amount, type, status, remarks, created_at)
VALUES
    ('UPI260905000001', 'ACC000001', 'ashman@okhdfc',  'grocery@ybl',    450.00,   'DEBIT',  'SUCCESS',  'Groceries',      '2026-09-05 10:15:00+05:30'),
    ('UPI260912000002', 'ACC000001', 'employer@icici', 'ashman@okhdfc',  85000.00, 'CREDIT', 'SUCCESS',  'Salary Sep',     '2026-09-12 09:00:00+05:30'),
    ('UPI260921000003', 'ACC000001', 'ashman@okhdfc',  'landlord@sbi',   22000.00, 'DEBIT',  'SUCCESS',  'Rent, September','2026-09-21 18:30:00+05:30'),
    ('UPI260930000004', 'ACC000001', 'ashman@okhdfc',  'fuel@paytm',     2100.50,  'DEBIT',  'FAILED',   'Fuel',           '2026-09-30 23:55:00+05:30'),
    ('UPI261001000005', 'ACC000001', 'ashman@okhdfc',  'cafe@ybl',       180.00,   'DEBIT',  'SUCCESS',  'Coffee',         '2026-10-01 08:05:00+05:30'),
    ('UPI261012000006', 'ACC000001', 'employer@icici', 'ashman@okhdfc',  85000.00, 'CREDIT', 'SUCCESS',  'Salary Oct',     '2026-10-12 09:00:00+05:30'),
    ('UPI261018000007', 'ACC000001', 'ashman@okhdfc',  'electricity@axl',3200.75,  'DEBIT',  'PENDING',  'Electricity bill','2026-10-18 14:20:00+05:30'),
    ('UPI261025000008', 'ACC000001', 'ashman@okhdfc',  'shop@okaxis',    5999.00,  'DEBIT',  'SUCCESS',  'Headphones',     '2026-10-25 20:10:00+05:30'),
    ('UPI261031000009', 'ACC000001', 'ashman@okhdfc',  'movie@ybl',      700.00,   'DEBIT',  'PENDING',  'Movie tickets',  '2026-10-31 23:59:00+05:30'),
    ('UPI261010000010', 'ACC000002', 'priya@oksbi',    'books@ybl',      1250.00,  'DEBIT',  'SUCCESS',  'Books',          '2026-10-10 11:00:00+05:30');

UPDATE upi_transactions
SET status = 'SUCCESS', updated_at = now()
WHERE transaction_ref = 'UPI261018000007'
  AND created_at = '2026-10-18 14:20:00+05:30'
  AND status = 'PENDING';

UPDATE upi_transactions
SET status = 'REVERSED', updated_at = now()
WHERE transaction_ref = 'UPI261031000009'
  AND created_at = '2026-10-31 23:59:00+05:30'
  AND status = 'PENDING';

COMMIT;

INSERT INTO upi_transactions (transaction_ref, account_id, payer_vpa, payee_vpa, amount, type, status, remarks, created_at)
SELECT 'BULK' || lpad(g::text, 12, '0'),
       'ACC' || lpad((g % 10000)::text, 6, '0'),
       'user' || (g % 10000) || '@okhdfc',
       'merchant' || (g % 500) || '@ybl',
       round((1 + random() * 49999)::numeric, 2),
       CASE WHEN g % 3 = 0 THEN 'CREDIT' ELSE 'DEBIT' END,
       (ARRAY ['SUCCESS', 'SUCCESS', 'SUCCESS', 'SUCCESS', 'FAILED', 'PENDING', 'REVERSED'])[1 + g % 7],
       'Payment ' || g,
       timestamptz '2026-09-01 00:00:00+05:30' + random() * interval '61 days'
FROM generate_series(1, 5000000) AS g;

ANALYZE upi_transactions;
