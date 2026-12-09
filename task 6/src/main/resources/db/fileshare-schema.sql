CREATE TABLE IF NOT EXISTS shared_files (
    file_id UUID PRIMARY KEY,
    file_name VARCHAR(255) NOT NULL,
    file_size BIGINT NOT NULL CHECK (file_size BETWEEN 0 AND 209715200),
    content_oid OID NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    expires_at TIMESTAMPTZ
);

CREATE OR REPLACE PROCEDURE share_save_file(
    IN p_file_id UUID,
    IN p_file_name VARCHAR,
    IN p_file_size BIGINT,
    IN p_content_oid BIGINT,
    IN p_expires_at TIMESTAMPTZ
)
LANGUAGE plpgsql
AS $$
BEGIN
    INSERT INTO shared_files (file_id, file_name, file_size, content_oid, expires_at)
    VALUES (p_file_id, p_file_name, p_file_size, p_content_oid::oid, p_expires_at);
END;
$$;

CREATE OR REPLACE PROCEDURE share_get_file(
    IN p_file_id UUID,
    INOUT p_file_name VARCHAR,
    INOUT p_file_size BIGINT,
    INOUT p_content_oid BIGINT,
    INOUT p_expires_at TIMESTAMPTZ
)
LANGUAGE plpgsql
AS $$
BEGIN
    SELECT file_name, file_size, content_oid::bigint, expires_at
    INTO p_file_name, p_file_size, p_content_oid, p_expires_at
    FROM shared_files
    WHERE file_id = p_file_id
      AND (expires_at IS NULL OR expires_at > CURRENT_TIMESTAMP);
END;
$$;

CREATE OR REPLACE PROCEDURE share_delete_expired_files()
LANGUAGE plpgsql
AS $$
DECLARE
    file_record RECORD;
BEGIN
    FOR file_record IN
        SELECT content_oid FROM shared_files
        WHERE expires_at IS NOT NULL AND expires_at <= CURRENT_TIMESTAMP
    LOOP
        PERFORM lo_unlink(file_record.content_oid);
    END LOOP;
    DELETE FROM shared_files
    WHERE expires_at IS NOT NULL AND expires_at <= CURRENT_TIMESTAMP;
END;
$$;
