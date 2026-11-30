package com.dearlavion.storeengine.security;

import java.util.List;

/**
 * The built-in permissions that gate /admin/**, by request method, the same mapping auth-service
 * applies to its own admin routes: GET reads, POST creates, DELETE deletes, PUT and PATCH update.
 * Only admins are ever given these authorities.
 */
public final class AdminPermissions {

    public static final String READ = "PERM_read";
    public static final String CREATE = "PERM_create";
    public static final String UPDATE = "PERM_update";
    public static final String DELETE = "PERM_delete";

    public static final List<String> ALL = List.of(READ, CREATE, UPDATE, DELETE);

    private AdminPermissions() {
    }
}
