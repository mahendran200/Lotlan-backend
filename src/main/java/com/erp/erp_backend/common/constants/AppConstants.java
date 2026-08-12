package com.erp.erp_backend.common.constants;

public final class AppConstants {

    private AppConstants() {}

    public static final String API_BASE = "/api/v1";

    public static final String ROLE_MD = "MD";
    public static final String ROLE_MANAGER = "MANAGER";
    public static final String ROLE_EMPLOYEE = "EMPLOYEE";

    public static final String AUTH_HEADER = "Authorization";
    public static final String BEARER_PREFIX = "Bearer ";

    public static final int DEFAULT_PAGE_SIZE = 10;
    public static final String DEFAULT_SORT_FIELD = "createdAt";
}
