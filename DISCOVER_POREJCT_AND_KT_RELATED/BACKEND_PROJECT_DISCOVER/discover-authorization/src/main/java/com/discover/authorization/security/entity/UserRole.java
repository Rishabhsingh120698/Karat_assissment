package com.discover.authorization.security.entity;

/**
 * Application roles in the payment simulator.
 * These are application permissions, not card-network roles.
 */
public enum UserRole {
    CUSTOMER,
    MERCHANT,
    ADMIN,
    OPERATIONS
}
