package com.schoolerp.util;

/** Reusable @PreAuthorize expressions. */
public final class Roles {
    private Roles() {}
    public static final String ADMIN = "hasAnyRole('ADMIN','SUPER_ADMIN')";
    public static final String STAFF = "hasAnyRole('ADMIN','SUPER_ADMIN','TEACHER')";
}
