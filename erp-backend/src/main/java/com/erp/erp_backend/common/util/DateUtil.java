package com.erp.erp_backend.common.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class DateUtil {

    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");

    private DateUtil() {
    }

    public static String getCurrentDateTime() {
        return LocalDateTime.now().format(FORMATTER);
    }

}
