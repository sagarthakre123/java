package com.epam.jmp.task6.orm;

import com.epam.jmp.task6.orm.annotation.Column;
import com.epam.jmp.task6.orm.annotation.Id;
import com.epam.jmp.task6.orm.annotation.Table;

import javax.sql.rowset.CachedRowSet;
import javax.sql.rowset.RowSetProvider;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.StringJoiner;

public final class JabaOrm {
    public <T> void save(Connection connection, T entity) throws SQLException {
        Metadata metadata = Metadata.of(entity.getClass());
        Object id = metadata.read(metadata.id, entity);
        if (id == null) {
            throw new IllegalArgumentException("The @Id field must have a value before save.");
        }
        try (CachedRowSet rowSet = newRowSet(metadata, "SELECT " + metadata.columns()
                + " FROM " + metadata.table + " WHERE 1 = 0", connection)) {
            rowSet.moveToInsertRow();
            metadata.writeRow(rowSet, entity);
            rowSet.insertRow();
            rowSet.moveToCurrentRow();
            rowSet.acceptChanges(connection);
        }
    }

    public <T> T load(Connection connection, Class<T> type, Object id) throws SQLException {
        Metadata metadata = Metadata.of(type);
        String sql = "SELECT " + metadata.columns() + " FROM " + metadata.table
                + " WHERE " + metadata.id.column + " = ?";
        try (CachedRowSet rowSet = RowSetProvider.newFactory().createCachedRowSet()) {
            rowSet.setCommand(sql);
            rowSet.setObject(1, id);
            rowSet.execute(connection);
            if (!rowSet.next()) {
                return null;
            }
            return metadata.readRow(rowSet);
        }
    }

    public <T> void update(Connection connection, T entity) throws SQLException {
        Metadata metadata = Metadata.of(entity.getClass());
        Object id = metadata.read(metadata.id, entity);
        if (id == null) {
            throw new IllegalArgumentException("The @Id field must have a value before update.");
        }
        String sql = "SELECT " + metadata.columns() + " FROM " + metadata.table
                + " WHERE " + metadata.id.column + " = ?";
        try (CachedRowSet rowSet = selectOne(metadata, connection, sql, id)) {
            if (!rowSet.next()) {
                throw new SQLException("No " + metadata.type.getSimpleName() + " row exists for id " + id);
            }
            metadata.writeRow(rowSet, entity);
            rowSet.updateRow();
            rowSet.acceptChanges(connection);
        }
    }

    public <T> boolean delete(Connection connection, Class<T> type, Object id) throws SQLException {
        Metadata metadata = Metadata.of(type);
        String sql = "SELECT " + metadata.columns() + " FROM " + metadata.table
                + " WHERE " + metadata.id.column + " = ?";
        try (CachedRowSet rowSet = selectOne(metadata, connection, sql, id)) {
            if (!rowSet.next()) {
                return false;
            }
            rowSet.deleteRow();
            rowSet.acceptChanges(connection);
            return true;
        }
    }

    private static CachedRowSet selectOne(Metadata metadata, Connection connection, String sql, Object id)
            throws SQLException {
        CachedRowSet rowSet = RowSetProvider.newFactory().createCachedRowSet();
        try {
            rowSet.setCommand(sql);
            rowSet.setObject(1, id);
            rowSet.execute(connection);
            rowSet.setKeyColumns(new int[] {metadata.idIndex});
            return rowSet;
        } catch (SQLException exception) {
            rowSet.close();
            throw exception;
        }
    }

    private static CachedRowSet newRowSet(Metadata metadata, String sql, Connection connection)
            throws SQLException {
        CachedRowSet rowSet = RowSetProvider.newFactory().createCachedRowSet();
        try {
            rowSet.setCommand(sql);
            rowSet.execute(connection);
            rowSet.setKeyColumns(new int[] {metadata.idIndex});
            return rowSet;
        } catch (SQLException exception) {
            rowSet.close();
            throw exception;
        }
    }

    private static final class Metadata {
        private final Class<?> type;
        private final String table;
        private final List<ColumnField> fields;
        private final ColumnField id;
        private final int idIndex;

        private Metadata(Class<?> type, String table, List<ColumnField> fields, ColumnField id, int idIndex) {
            this.type = type;
            this.table = table;
            this.fields = fields;
            this.id = id;
            this.idIndex = idIndex;
        }

        private static Metadata of(Class<?> type) {
            Table tableAnnotation = type.getAnnotation(Table.class);
            if (tableAnnotation == null) {
                throw new IllegalArgumentException("Missing @Table on " + type.getName());
            }
            String tableName = identifier(tableAnnotation.name());
            List<ColumnField> fields = new ArrayList<>();
            ColumnField idField = null;
            int idIndex = -1;
            for (Field field : type.getDeclaredFields()) {
                Column column = field.getAnnotation(Column.class);
                if (column == null) {
                    continue;
                }
                field.setAccessible(true);
                ColumnField columnField = new ColumnField(field, identifier(column.name()));
                if (field.isAnnotationPresent(Id.class)) {
                    if (idField != null) {
                        throw new IllegalArgumentException("Only one @Id field is supported on " + type.getName());
                    }
                    idField = columnField;
                    idIndex = fields.size() + 1;
                }
                fields.add(columnField);
            }
            if (idField == null) {
                throw new IllegalArgumentException("Missing @Id field on " + type.getName());
            }
            return new Metadata(type, tableName, List.copyOf(fields), idField, idIndex);
        }

        private String columns() {
            StringJoiner names = new StringJoiner(", ");
            fields.forEach(field -> names.add(field.column));
            return names.toString();
        }

        private void writeRow(CachedRowSet rowSet, Object entity) throws SQLException {
            for (int index = 0; index < fields.size(); index++) {
                rowSet.updateObject(index + 1, read(fields.get(index), entity));
            }
        }

        private <T> T readRow(CachedRowSet rowSet) throws SQLException {
            try {
                Constructor<?> constructor = type.getDeclaredConstructor();
                constructor.setAccessible(true);
                @SuppressWarnings("unchecked")
                T entity = (T) constructor.newInstance();
                for (ColumnField field : fields) {
                    field.field.set(entity, rowSet.getObject(field.column));
                }
                return entity;
            } catch (NoSuchMethodException | InstantiationException | IllegalAccessException
                     | InvocationTargetException exception) {
                throw new SQLException("Could not instantiate mapped type " + type.getName(), exception);
            }
        }

        private Object read(ColumnField field, Object entity) {
            try {
                return field.field.get(entity);
            } catch (IllegalAccessException exception) {
                throw new IllegalStateException("Could not read mapped field " + field.field.getName(), exception);
            }
        }

        private static String identifier(String name) {
            if (!name.matches("[A-Za-z_][A-Za-z0-9_]*")) {
                throw new IllegalArgumentException("Unsafe SQL identifier: " + name);
            }
            return name;
        }
    }

    private record ColumnField(Field field, String column) {
    }
}
