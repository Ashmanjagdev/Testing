ALTER SYSTEM SET wal_level = 'replica';
ALTER SYSTEM SET max_wal_senders = 10;
ALTER SYSTEM SET max_replication_slots = 10;
ALTER SYSTEM SET wal_keep_size = '2GB';
ALTER SYSTEM SET hot_standby = 'on';

CREATE ROLE replicator WITH REPLICATION LOGIN PASSWORD 'change_me';

SELECT pg_create_physical_replication_slot('replica_1_slot');
SELECT pg_create_physical_replication_slot('replica_2_slot');
SELECT pg_create_physical_replication_slot('replica_3_slot');

CREATE ROLE txn_reader WITH LOGIN PASSWORD 'change_me';
GRANT CONNECT ON DATABASE upi_payments TO txn_reader;
GRANT USAGE ON SCHEMA public TO txn_reader;
GRANT SELECT ON upi_transactions TO txn_reader;
ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT SELECT ON TABLES TO txn_reader;
ALTER ROLE txn_reader SET default_transaction_read_only = on;

SELECT client_addr, state, sent_lsn, replay_lsn, replay_lag
FROM pg_stat_replication;

SELECT pg_is_in_recovery() AS is_replica,
       now() - pg_last_xact_replay_timestamp() AS replication_delay;
