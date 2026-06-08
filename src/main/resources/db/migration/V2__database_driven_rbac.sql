CREATE TABLE roles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL UNIQUE,
    description VARCHAR(255),
    system_role BOOLEAN NOT NULL DEFAULT FALSE
);

CREATE TABLE permissions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    description VARCHAR(255)
);

CREATE TABLE user_roles (
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    PRIMARY KEY (user_id, role_id),
    CONSTRAINT fk_user_roles_user FOREIGN KEY (user_id) REFERENCES users(id),
    CONSTRAINT fk_user_roles_role FOREIGN KEY (role_id) REFERENCES roles(id)
);

CREATE TABLE role_permissions (
    role_id BIGINT NOT NULL,
    permission_id BIGINT NOT NULL,
    PRIMARY KEY (role_id, permission_id),
    CONSTRAINT fk_role_permissions_role FOREIGN KEY (role_id) REFERENCES roles(id),
    CONSTRAINT fk_role_permissions_permission FOREIGN KEY (permission_id) REFERENCES permissions(id)
);

INSERT INTO roles (name, description, system_role) VALUES
    ('ROLE_ADMIN', 'System administrator', TRUE),
    ('ROLE_USER', 'Default customer', TRUE),
    ('ROLE_MANAGER', 'Catalog and order manager', TRUE);

INSERT INTO permissions (name, description) VALUES
    ('CART_READ', 'Read the current user cart'),
    ('CART_ITEM_ADD', 'Add an item to the current user cart'),
    ('CART_ITEM_REMOVE', 'Remove an item from the current user cart'),
    ('ORDER_CHECKOUT', 'Checkout the current user cart'),
    ('ORDER_HISTORY_READ', 'Read the current user order history'),
    ('PRODUCT_CREATE', 'Create products'),
    ('PRODUCT_UPDATE', 'Update products'),
    ('PRODUCT_DELETE', 'Delete products'),
    ('CATEGORY_CREATE', 'Create categories'),
    ('CATEGORY_UPDATE', 'Update categories'),
    ('CATEGORY_DELETE', 'Delete categories'),
    ('ORDER_STATUS_UPDATE', 'Update order status'),
    ('ROLE_READ', 'Read roles'),
    ('ROLE_CREATE', 'Create custom roles'),
    ('ROLE_UPDATE', 'Update roles and role permissions'),
    ('ROLE_DELETE', 'Delete custom roles'),
    ('PERMISSION_READ', 'Read permission catalog'),
    ('USER_ROLE_READ', 'Read users and assigned roles'),
    ('USER_ROLE_ASSIGN', 'Assign roles to users');

INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM roles r
JOIN permissions p ON p.name IN (
    'CART_READ', 'CART_ITEM_ADD', 'CART_ITEM_REMOVE',
    'ORDER_CHECKOUT', 'ORDER_HISTORY_READ'
)
WHERE r.name = 'ROLE_USER';

INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM roles r
JOIN permissions p ON p.name IN (
    'PRODUCT_CREATE', 'PRODUCT_UPDATE', 'PRODUCT_DELETE',
    'CATEGORY_CREATE', 'CATEGORY_UPDATE', 'CATEGORY_DELETE',
    'ORDER_STATUS_UPDATE'
)
WHERE r.name = 'ROLE_MANAGER';

INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM roles r
CROSS JOIN permissions p
WHERE r.name = 'ROLE_ADMIN';

INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id
FROM users u
JOIN roles r ON r.name = u.role;

ALTER TABLE users DROP COLUMN role;
