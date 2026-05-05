package ro.mpp2026.bankapp.ui;

import java.sql.SQLException;

public enum DbErrorType {
    UNIQUE_VIOLATION,
    FOREIGN_KEY_VIOLATION,
    NOT_NULL_VIOLATION,
    CHECK_VIOLATION,
    INVALID_TEXT_REPRESENTATION,
    UNKNOWN;

    public static DbErrorType from(SQLException ex) {
        if (ex == null) {
            return UNKNOWN;
        }

        String state = ex.getSQLState();
        if (state == null) {
            return UNKNOWN;
        }

        return switch (state) {
            case "23505" -> UNIQUE_VIOLATION;
            case "23503" -> FOREIGN_KEY_VIOLATION;
            case "23502" -> NOT_NULL_VIOLATION;
            case "23514" -> CHECK_VIOLATION;
            case "22P02" -> INVALID_TEXT_REPRESENTATION;
            default -> UNKNOWN;
        };
    }
}
