UPDATE security_requests SET request_number = 'REQ-' || id::text WHERE request_number IS NULL;
UPDATE security_requests SET updated_at = created_at WHERE updated_at IS NULL;
ALTER TABLE security_requests ALTER COLUMN request_number SET NOT NULL;
ALTER TABLE security_requests ALTER COLUMN service_type_id SET NOT NULL;
CREATE INDEX IF NOT EXISTS idx_requests_status ON security_requests(status, archived);
CREATE INDEX IF NOT EXISTS idx_requests_type ON security_requests(service_type_id);
