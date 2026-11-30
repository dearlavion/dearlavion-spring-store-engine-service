package com.dearlavion.storeengine.security;

import lombok.Data;

/** Response shape of auth-service's POST /auth/verify. */
@Data
public class VerifyResponse {
    private boolean valid;
    private String username;
    private String email;
    private String userId;
    private String activeProfile;
    private String customer;
    /** Permission keys of the user's role (read, create, update, delete, ...). Null when the
     * auth-service is an older one that doesn't send them. */
    private java.util.List<String> permissions;
}
