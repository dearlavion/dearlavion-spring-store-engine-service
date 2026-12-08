package com.dearlavion.storeengine.security;

import java.util.List;

/**
 * The built-in permissions that gate /admin/**, by request method, the same mapping auth-service
 * applies to its own admin routes: GET reads, DELETE deletes, POST, PUT and PATCH update.
 * Only admins are ever given these authorities.
 */
public final class AdminPermissions {

    public static final String READ = "PERM_BASIC_READ";
    public static final String UPDATE = "PERM_BASIC_UPDATE";
    public static final String DELETE = "PERM_BASIC_DELETE";

    public static final List<String> ALL = List.of(READ, UPDATE, DELETE);

    private AdminPermissions() {
    }
}
