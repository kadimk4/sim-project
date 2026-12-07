package model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

public class Validators {

    private static final DateTimeFormatter DATE_FORMATTER =
            DateTimeFormatter.ofPattern("dd.MM.uuuu").withResolverStyle(ResolverStyle.STRICT);

    public static boolean isValidFullName(String s) {
        if (s == null || s.isBlank()) {
            return false;
        }
        return s.trim().matches("^\\p{L}+(?:[-\\p{L}]+)*(?:\\s+\\p{L}+(?:[-\\p{L}]+)*)+$");
    }

    public static boolean isValidPassportSeries(String s) {
        if (s == null) {
            return false;
        }
        return s.trim().matches("^\\d{4}$");
    }

    public static boolean isValidPassportNumber(String s) {
        if (s == null) {
            return false;
        }
        return s.trim().matches("^\\d{6}$");
    }

    public static boolean isValidDepartmentCode(String s) {
        if (s == null) {
            return false;
        }
        return s.trim().matches("^\\d{3}-\\d{3}$");
    }

    public static boolean isValidPhone(String s) {
        if (s == null) {
            return false;
        }
        return s.trim().matches("^\\+7\\d{10}$");
    }

    public static boolean isValidDate(String s) {
        if (s == null || !s.trim().matches("^\\d{2}\\.\\d{2}\\.\\d{4}$")) {
            return false;
        }
        try {
            LocalDate.parse(s.trim(), DATE_FORMATTER);
            return true;
        } catch (DateTimeParseException ex) {
            return false;
        }
    }
}
