package ro.mpp2026.bankapp.ui;

import java.sql.SQLException;

public final class DbErrorMessages {
    private DbErrorMessages() {
    }

    public static String sqlMessage(SQLException ex) {
        return switch (DbErrorType.from(ex)) {
            case UNIQUE_VIOLATION -> "Duplicate value detected. IBAN or another unique field already exists.";
            case FOREIGN_KEY_VIOLATION -> "Operation blocked by related records (foreign key constraint).";
            case NOT_NULL_VIOLATION -> "A required field is missing. Please complete all mandatory fields.";
            case CHECK_VIOLATION -> "Input violates a validation rule (for example balance must be >= 0).";
            case INVALID_TEXT_REPRESENTATION -> "Invalid input format. Please check numeric/text values.";
            case UNKNOWN -> fallbackMessage(ex);
        };
    }

    private static String fallbackMessage(SQLException ex) {
        String msg = ex.getMessage();
        if (msg == null || msg.isBlank()) {
            return "Unexpected database error. Please try again.";
        }
        return msg;
    }
}
