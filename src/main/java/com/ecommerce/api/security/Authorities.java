package com.ecommerce.api.security;

import java.util.Set;

public final class Authorities {

    public static final String ROLE_ADMIN = "ROLE_ADMIN";
    public static final String ROLE_CUSTOMER = "ROLE_CUSTOMER";
    public static final String ROLE_CATALOG_MANAGER = "ROLE_CATALOG_MANAGER";
    public static final String ROLE_ORDER_MANAGER = "ROLE_ORDER_MANAGER";
    public static final String ROLE_SUPPORT = "ROLE_SUPPORT";
    public static final String ROLE_RBAC_ADMIN = "ROLE_RBAC_ADMIN";

    public static final String CART_READ_OWN = "CART_READ_OWN";
    public static final String CART_ITEM_ADD_OWN = "CART_ITEM_ADD_OWN";
    public static final String CART_ITEM_REMOVE_OWN = "CART_ITEM_REMOVE_OWN";
    public static final String ORDER_CREATE_OWN = "ORDER_CREATE_OWN";
    public static final String ORDER_READ_OWN = "ORDER_READ_OWN";
    public static final String ORDER_READ_ANY = "ORDER_READ_ANY";
    public static final String PRODUCT_READ = "PRODUCT_READ";
    public static final String PRODUCT_CREATE = "PRODUCT_CREATE";
    public static final String PRODUCT_UPDATE = "PRODUCT_UPDATE";
    public static final String PRODUCT_DELETE = "PRODUCT_DELETE";
    public static final String CATEGORY_READ = "CATEGORY_READ";
    public static final String CATEGORY_CREATE = "CATEGORY_CREATE";
    public static final String CATEGORY_UPDATE = "CATEGORY_UPDATE";
    public static final String CATEGORY_DELETE = "CATEGORY_DELETE";
    public static final String ORDER_STATUS_UPDATE = "ORDER_STATUS_UPDATE";
    public static final String USER_READ = "USER_READ";
    public static final String USER_UPDATE = "USER_UPDATE";
    public static final String USER_DISABLE = "USER_DISABLE";
    public static final String ROLE_READ = "ROLE_READ";
    public static final String ROLE_CREATE = "ROLE_CREATE";
    public static final String ROLE_UPDATE = "ROLE_UPDATE";
    public static final String ROLE_DELETE = "ROLE_DELETE";
    public static final String PERMISSION_READ = "PERMISSION_READ";
    public static final String USER_ROLE_READ = "USER_ROLE_READ";
    public static final String USER_ROLE_ASSIGN = "USER_ROLE_ASSIGN";

    private static final Set<String> SYSTEM_ROLES = Set.of(
            ROLE_ADMIN,
            ROLE_CUSTOMER,
            ROLE_CATALOG_MANAGER,
            ROLE_ORDER_MANAGER,
            ROLE_SUPPORT,
            ROLE_RBAC_ADMIN);

    public static Set<String> systemRoles() {
        return SYSTEM_ROLES;
    }

    private Authorities() {
    }
}
