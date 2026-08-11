package com.erp.erp_backend.common.constants;



public final class AppConstants {

    private AppConstants() {
    }

    // ==========================
    // API
    // ==========================

    public static final String API_BASE = "/api";

    public static final String AUTH_API = API_BASE + "/auth";
    public static final String USER_API = API_BASE + "/users";
    public static final String DEPARTMENT_API = API_BASE + "/departments";
    public static final String TASK_API = API_BASE + "/tasks";
    public static final String CHAT_API = API_BASE + "/chat";
    public static final String NOTIFICATION_API = API_BASE + "/notifications";
    public static final String ATTENDANCE_API = API_BASE + "/attendance";
    public static final String LEAVE_API = API_BASE + "/leave";
    public static final String DASHBOARD_API = API_BASE + "/dashboard";
    public static final String REPORT_API = API_BASE + "/reports";

    // ==========================
    // JWT
    // ==========================

    public static final String TOKEN_PREFIX = "Bearer ";
    public static final String HEADER_STRING = "Authorization";

    // ==========================
    // PAGINATION
    // ==========================

    public static final int DEFAULT_PAGE = 0;
    public static final int DEFAULT_SIZE = 10;

    // ==========================
    // STATUS
    // ==========================

    public static final String SUCCESS = "SUCCESS";
    public static final String FAILED = "FAILED";

    // ==========================
    // DATE FORMAT
    // ==========================

    public static final String DATE_FORMAT = "dd-MM-yyyy";
    public static final String DATE_TIME_FORMAT = "dd-MM-yyyy HH:mm:ss";
}
