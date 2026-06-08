package com.ecommerce.api.security;

public final class Authorities {

    public static final String ROLE_ADMIN = "ROLE_ADMIN";
    public static final String ROLE_USER = "ROLE_USER";
    public static final String ROLE_MANAGER = "ROLE_MANAGER";

    public static final String CART_READ = "CART_READ";
    public static final String CART_ITEM_ADD = "CART_ITEM_ADD";
    public static final String CART_ITEM_REMOVE = "CART_ITEM_REMOVE";
    public static final String ORDER_CHECKOUT = "ORDER_CHECKOUT";
    public static final String ORDER_HISTORY_READ = "ORDER_HISTORY_READ";
    public static final String PRODUCT_CREATE = "PRODUCT_CREATE";
    public static final String PRODUCT_UPDATE = "PRODUCT_UPDATE";
    public static final String PRODUCT_DELETE = "PRODUCT_DELETE";
    public static final String CATEGORY_CREATE = "CATEGORY_CREATE";
    public static final String CATEGORY_UPDATE = "CATEGORY_UPDATE";
    public static final String CATEGORY_DELETE = "CATEGORY_DELETE";
    public static final String ORDER_STATUS_UPDATE = "ORDER_STATUS_UPDATE";
    public static final String ROLE_READ = "ROLE_READ";
    public static final String ROLE_CREATE = "ROLE_CREATE";
    public static final String ROLE_UPDATE = "ROLE_UPDATE";
    public static final String ROLE_DELETE = "ROLE_DELETE";
    public static final String PERMISSION_READ = "PERMISSION_READ";
    public static final String USER_ROLE_READ = "USER_ROLE_READ";
    public static final String USER_ROLE_ASSIGN = "USER_ROLE_ASSIGN";

    private Authorities() {
    }
}
