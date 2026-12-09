package com.epam.jmp.task6.orm;

import com.epam.jmp.task6.orm.annotation.Column;
import com.epam.jmp.task6.orm.annotation.Id;
import com.epam.jmp.task6.orm.annotation.Table;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JabaOrmTest {
    @Test
    void savesLoadsUpdatesAndDeletesAnnotatedEntityThroughRowSet() throws Exception {
        try (Connection connection = DriverManager.getConnection("jdbc:h2:mem:jabaorm;DB_CLOSE_DELAY=-1");
             Statement statement = connection.createStatement()) {
            statement.execute("DROP TABLE IF EXISTS share_record");
            statement.execute("CREATE TABLE share_record (id VARCHAR(40) PRIMARY KEY, "
                    + "name VARCHAR(100) NOT NULL, status VARCHAR(30) NOT NULL)");
            JabaOrm orm = new JabaOrm();
            ShareRecord record = new ShareRecord("r-1", "demo.txt", "NEW");

            orm.save(connection, record);
            ShareRecord loaded = orm.load(connection, ShareRecord.class, "r-1");
            assertEquals("demo.txt", loaded.name);

            loaded.status = "STORED";
            orm.update(connection, loaded);
            assertEquals("STORED", orm.load(connection, ShareRecord.class, "r-1").status);

            assertFalse(orm.delete(connection, ShareRecord.class, "missing"));
            assertTrue(orm.delete(connection, ShareRecord.class, "r-1"));
            assertNull(orm.load(connection, ShareRecord.class, "r-1"));
        }
    }

    @Table(name = "share_record")
    public static class ShareRecord {
        @Id
        @Column(name = "id")
        private String id;

        @Column(name = "name")
        private String name;

        @Column(name = "status")
        private String status;

        public ShareRecord() {
        }

        private ShareRecord(String id, String name, String status) {
            this.id = id;
            this.name = name;
            this.status = status;
        }
    }
}
