package com.epam.jmp.recipient;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Repository
public class InboxRepository {
    private final JdbcTemplate jdbcTemplate;

    public InboxRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public void add(String user, String message) {
        jdbcTemplate.update("INSERT INTO recipient_inbox (user_name, message) VALUES (?, ?)", user, message);
    }

    @Transactional
    public Optional<NotificationMessage> takeOne() {
        List<InboxRow> rows = jdbcTemplate.query("""
                SELECT id, user_name, message, received_at
                FROM recipient_inbox
                ORDER BY id
                LIMIT 1
                FOR UPDATE SKIP LOCKED
                """, (result, rowNumber) -> new InboxRow(
                result.getLong("id"),
                result.getString("user_name"),
                result.getString("message"),
                result.getTimestamp("received_at").toInstant()));
        if (rows.isEmpty()) {
            return Optional.empty();
        }
        InboxRow row = rows.get(0);
        jdbcTemplate.update("DELETE FROM recipient_inbox WHERE id = ?", row.id());
        return Optional.of(new NotificationMessage(row.user(), row.message(), row.receivedAt()));
    }

    private record InboxRow(long id, String user, String message, Instant receivedAt) {
    }
}
