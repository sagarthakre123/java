package com.epam.jmp.task6.database;

import java.io.IOException;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public final class ProcedureReportDao {
    public List<CustomerOrderReport> customerOrderReport() throws SQLException, IOException {
        return queryReport("app_customer_order_report", CustomerOrderReport.class);
    }

    public List<ProductSalesReport> productSalesReport() throws SQLException, IOException {
        return queryReport("app_product_sales_report", ProductSalesReport.class);
    }

    private <T> List<T> queryReport(String procedure, Class<T> reportType) throws SQLException, IOException {
        try (Connection connection = DatabaseConnections.open()) {
            connection.setAutoCommit(false);
            String cursorName = "task6_" + UUID.randomUUID().toString().replace("-", "");
            try (CallableStatement call = connection.prepareCall("{call " + procedure + "(?)}")) {
                call.setString(1, cursorName);
                call.registerOutParameter(1, Types.REF_CURSOR);
                call.execute();
                List<T> reports = readCursor(connection, call, reportType);
                connection.commit();
                return reports;
            } catch (SQLException | RuntimeException exception) {
                rollback(connection, exception);
                throw exception;
            }
        }
    }

    private static <T> List<T> readCursor(Connection connection, CallableStatement call,
                                          Class<T> reportType) throws SQLException {
        Object cursor = call.getObject(1);
        if (cursor instanceof ResultSet resultSet) {
            try (resultSet) {
                return mapRows(resultSet, reportType);
            }
        }
        String actualCursor = cursor == null ? call.getString(1) : cursor.toString();
        if (actualCursor == null || !actualCursor.matches("[A-Za-z0-9_]+")) {
            throw new SQLException("Stored procedure returned an invalid cursor name.");
        }
        try (Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery("FETCH ALL FROM \"" + actualCursor + "\"")) {
            return mapRows(resultSet, reportType);
        }
    }

    private static <T> List<T> mapRows(ResultSet resultSet, Class<T> reportType) throws SQLException {
        List<T> reports = new ArrayList<>();
        while (resultSet.next()) {
            if (reportType == CustomerOrderReport.class) {
                reports.add(reportType.cast(new CustomerOrderReport(resultSet.getLong("customer_id"),
                        resultSet.getString("full_name"), resultSet.getLong("order_count"),
                        resultSet.getBigDecimal("total_spend"))));
            } else if (reportType == ProductSalesReport.class) {
                reports.add(reportType.cast(new ProductSalesReport(resultSet.getLong("product_id"),
                        resultSet.getString("sku"), resultSet.getString("product_name"),
                        resultSet.getLong("units_sold"), resultSet.getBigDecimal("revenue"))));
            } else {
                throw new SQLException("Unsupported report type: " + reportType.getName());
            }
        }
        return reports;
    }

    private static void rollback(Connection connection, Exception original) {
        try {
            connection.rollback();
        } catch (SQLException rollbackFailure) {
            original.addSuppressed(rollbackFailure);
        }
    }

    public record CustomerOrderReport(long customerId, String fullName, long orderCount,
                                      java.math.BigDecimal totalSpend) {
    }

    public record ProductSalesReport(long productId, String sku, String productName, long unitsSold,
                                     java.math.BigDecimal revenue) {
    }
}
