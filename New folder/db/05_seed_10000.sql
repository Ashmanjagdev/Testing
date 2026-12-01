
INSERT INTO upi_transactions (
    transaction_ref, account_id, payer_vpa, payee_vpa,
    amount, type, status, remarks, created_at, updated_at
)
SELECT
    'SEED' || lpad(g::text, 12, '0'),
    a.account_id,
    CASE WHEN g % 5 = 0 THEN c.vpa ELSE a.vpa END,
    CASE WHEN g % 5 = 0 THEN a.vpa ELSE m.vpa END,
    CASE
        WHEN g % 25 = 0 THEN (40000 + (g % 400) * 25)::numeric(15, 2)
        WHEN g % 5 = 0 THEN ((50 + (g % 2000))::numeric + (g % 100)::numeric / 100)
        ELSE ((1 + (g % 15000))::numeric + (g % 100)::numeric / 100)
    END,
    CASE WHEN g % 5 = 0 THEN 'CREDIT' ELSE 'DEBIT' END,
    CASE
        WHEN g % 23 IN (0, 1) THEN 'FAILED'
        WHEN g % 23 = 2 THEN 'PENDING'
        WHEN g % 23 = 3 THEN 'REVERSED'
        ELSE 'SUCCESS'
    END,
    CASE
        WHEN g % 11 = 0 THEN NULL
        WHEN g % 23 IN (0, 1) THEN 'Payment failed'
        WHEN g % 23 = 3 THEN 'Payment reversed'
        WHEN g % 23 = 2 THEN 'Payment pending'
        WHEN g % 25 = 0 THEN 'Salary'
        WHEN g % 5 = 0 THEN 'Received'
        ELSE (ARRAY['Groceries','Food order','Rent','Electricity bill','Train ticket','Fuel','Shopping','Medicine'])[1 + (g % 8)]
    END,
    mth.start_at + (((g - 1) % 2500)::bigint * mth.seconds / 2500) * interval '1 second',
    mth.start_at + (((g - 1) % 2500)::bigint * mth.seconds / 2500) * interval '1 second'
FROM generate_series(1, 10000) AS g
JOIN (VALUES
    (0, 'ACC000001', 'rahul.sharma@okhdfc'),
    (1, 'ACC000002', 'priya.nair@oksbi'),
    (2, 'ACC000003', 'amit.verma@okaxis'),
    (3, 'ACC000004', 'neha.gupta@paytm'),
    (4, 'ACC000005', 'karan.mehta@ybl'),
    (5, 'ACC000006', 'anjali.rao@okicici'),
    (6, 'ACC000007', 'vikram.singh@oksbi'),
    (7, 'ACC000008', 'sneha.iyer@okhdfc'),
    (8, 'ACC000009', 'arjun.das@axl'),
    (9, 'ACC000010', 'pooja.jain@ibl')
) AS a(slot, account_id, vpa)
    ON a.slot = CASE WHEN g % 10 < 4 THEN 0 WHEN g % 10 < 6 THEN 1 ELSE 2 + (g % 8) END
JOIN (VALUES
    (0, 'swiggy.order@ybl'),
    (1, 'zomato.order@paytm'),
    (2, 'amazonpay@apl'),
    (3, 'bescom.bill@axl'),
    (4, 'irctc.ticket@icici'),
    (5, 'rent.owner@sbi'),
    (6, 'hpcl.fuel@paytm'),
    (7, 'bigbasket@ybl'),
    (8, 'apollo.pharmacy@okaxis'),
    (9, 'starbucks@ybl')
) AS m(slot, vpa) ON m.slot = g % 10
JOIN (VALUES
    (0, 'payroll.hdfc@icici'),
    (1, 'amazon.refund@apl'),
    (2, 'amit.friend@okaxis'),
    (3, 'gpay.cashback@okhdfc'),
    (4, 'family.transfer@oksbi')
) AS c(slot, vpa) ON c.slot = (g / 5) % 5
JOIN (VALUES
    (0, timestamptz '2026-09-01 00:00:00', 2592000),
    (1, timestamptz '2026-10-01 00:00:00', 2678400),
    (2, timestamptz '2026-11-01 00:00:00', 2592000),
    (3, timestamptz '2026-12-01 00:00:00', 2678400)
) AS mth(bucket, start_at, seconds) ON mth.bucket = (g - 1) / 2500
WHERE NOT EXISTS (
    SELECT 1 FROM upi_transactions existing
    WHERE existing.transaction_ref = 'SEED' || lpad(g::text, 12, '0')
);