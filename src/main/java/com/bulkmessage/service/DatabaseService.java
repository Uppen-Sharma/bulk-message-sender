package com.bulkmessage.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Service;

import com.bulkmessage.model.TableSelection;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class DatabaseService {
    private static final int DEFAULT_PREVIEW_LIMIT = 5;


    @Autowired
    private JdbcTemplate jdbcTemplate;

    public List<Map<String, Object>> getAllTables() {
        try {
            String sql = "SELECT TABLE_NAME FROM INFORMATION_SCHEMA.TABLES WHERE TABLE_SCHEMA = 'public'";
            RowMapper<Map<String, Object>> rowMapper = (rs, rowNum) -> {
                Map<String, Object> tableInfo = new HashMap<>();
                String tableName = rs.getString("TABLE_NAME");
                tableInfo.put("name", tableName);
                tableInfo.put("displayName", formatTableName(tableName));
                return tableInfo;
            };
            return jdbcTemplate.query(sql, rowMapper);
        } catch (Exception e) {
            throw new RuntimeException("Error fetching tables: " + e.getMessage(), e);
        }
    }

    private String formatTableName(String tableName) {
        return Arrays.stream(tableName.split("_"))
            .map(word -> word.substring(0, 1).toUpperCase() + word.substring(1))
            .collect(Collectors.joining(" "));
    }
    
    public List<Map<String, Object>> getTableColumns(String tableName) {
        String sql = "SELECT COLUMN_NAME, DATA_TYPE FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_NAME = ?";
        RowMapper<Map<String, Object>> rowMapper = (rs, rowNum) -> {
            Map<String, Object> column = new HashMap<>();
            column.put("name", rs.getString("COLUMN_NAME"));
            column.put("type", rs.getString("DATA_TYPE"));
            return column;
        };
        return jdbcTemplate.query(sql, rowMapper, tableName.toLowerCase());
    }
    
    public List<Map<String, Object>> getEmployeeNumbers() {
        String sql = "SELECT e.id, e.name, e.personal_mobile_no, e.employee_code " +
                     "FROM employee e WHERE e.personal_mobile_no IS NOT NULL";
        
        RowMapper<Map<String, Object>> rowMapper = (rs, rowNum) -> {
            Map<String, Object> employee = new HashMap<>();
            employee.put("id", rs.getLong("id"));
            employee.put("name", rs.getString("name"));
            employee.put("mobileNo", rs.getString("personal_mobile_no"));
            employee.put("code", rs.getString("employee_code"));
            return employee;
        };
        return jdbcTemplate.query(sql, rowMapper);
    }
    
    public Map<String, Object> getEmployeeDetails(Long employeeId) {
        String sql = "SELECT e.*, s.* " +
                     "FROM employee e " +
                     "LEFT JOIN t_proccess_salary s ON e.id = s.employee_id " +
                     "WHERE e.id = ?";

        return jdbcTemplate.queryForMap(sql, employeeId);
    }

    public List<Map<String, Object>> previewMessages(List<Long> employeeIds, String messageTemplate) {
        if (employeeIds == null || employeeIds.isEmpty()) {
            return Collections.emptyList();
        }

        try {
            String sql = "SELECT e.*, s.* " +
                         "FROM employee e " +
                         "LEFT JOIN t_proccess_salary s ON e.id = s.employee_id " +
                         "WHERE e.id IN (" + String.join(",", Collections.nCopies(employeeIds.size(), "?")) + ")";

            Object[] params = employeeIds.toArray();
            RowMapper<Map<String, Object>> rowMapper = (rs, rowNum) -> {
                Map<String, Object> preview = new HashMap<>();
                preview.put("id", rs.getLong("id"));
                preview.put("name", rs.getString("name"));
                preview.put("mobileNo", rs.getString("personal_mobile_no"));
                preview.put("message", generateMessage(rs, messageTemplate));
                return preview;
            };
            return jdbcTemplate.query(sql, rowMapper, params);
        } catch (Exception e) {
            throw new RuntimeException("Error previewing messages: " + e.getMessage(), e);
        }
    }

    public List<Map<String, Object>> previewData(List<TableSelection> tableSelections) {
        return fetchData(tableSelections, DEFAULT_PREVIEW_LIMIT);
    }

    public List<Map<String, Object>> fetchData(List<TableSelection> tableSelections) {
        return fetchData(tableSelections, -1);
    }

    private List<Map<String, Object>> fetchData(List<TableSelection> tableSelections, int limit) {
        if (tableSelections == null || tableSelections.isEmpty()) {
            return Collections.emptyList();
        }

        try {
            StringBuilder sqlBuilder = new StringBuilder();

            // Build the main query
            sqlBuilder.append("SELECT ");
            
            // Add selected fields
            List<String> allFields = new ArrayList<>();
            for (TableSelection selection : tableSelections) {
                for (String field : selection.getSelectedFields()) {
                    allFields.add(selection.getTableName() + "." + field);
                }
            }
            sqlBuilder.append(String.join(", ", allFields));

            // Add FROM clause with the first table
            sqlBuilder.append(" FROM ").append(tableSelections.get(0).getTableName());

            // Add JOIN conditions if any
            for (TableSelection selection : tableSelections) {
                if (selection.getJoinConditions() != null) {
                    for (String joinCondition : selection.getJoinConditions()) {
                        sqlBuilder.append(" LEFT JOIN ").append(joinCondition);
                    }
                }
            }

            // Add LIMIT if specified
            String sql = sqlBuilder.toString();
            if (limit > 0) {
                sql += " LIMIT " + limit;
            }

            RowMapper<Map<String, Object>> rowMapper = (rs, rowNum) -> {
                Map<String, Object> row = new HashMap<>();
                for (int i = 1; i <= rs.getMetaData().getColumnCount(); i++) {
                    String columnName = rs.getMetaData().getColumnName(i);
                    Object value = rs.getObject(i);
                    row.put(columnName, value);
                }
                return row;
            };
            return jdbcTemplate.query(sql, rowMapper);
        } catch (Exception e) {
            throw new RuntimeException("Error fetching data: " + e.getMessage(), e);
        }
    }



    private String generateMessage(java.sql.ResultSet rs, String template) {
        String message = template;
        try {
            // Employee fields
            message = message.replace("{{name}}", rs.getString("name") != null ? rs.getString("name") : "");
            message = message.replace("{{employee_code}}", rs.getString("employee_code") != null ? rs.getString("employee_code") : "");
            message = message.replace("{{personal_mobile_no}}", rs.getString("personal_mobile_no") != null ? rs.getString("personal_mobile_no") : "");
            
            // Salary fields
            message = message.replace("{{basic_pay}}", rs.getBigDecimal("basic_pay") != null ? rs.getBigDecimal("basic_pay").toString() : "");
            message = message.replace("{{gross_pay}}", rs.getBigDecimal("gross_pay") != null ? rs.getBigDecimal("gross_pay").toString() : "");
            message = message.replace("{{net_pay}}", rs.getBigDecimal("net_pay") != null ? rs.getBigDecimal("net_pay").toString() : "");
        } catch (Exception e) {
            throw new RuntimeException("Error generating message: " + e.getMessage());
        }
        return message;
    }
}
