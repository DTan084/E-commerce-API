UPDATE roles
SET name = 'ROLE_CUSTOMER',
    description = 'Customer with access to their own cart and orders'
WHERE name = 'ROLE_USER';

INSERT INTO roles (name, description, system_role) VALUES
    ('ROLE_CATALOG_MANAGER', 'Manages products and categories', TRUE),
    ('ROLE_ORDER_MANAGER', 'Manages order processing', TRUE),
    ('ROLE_SUPPORT', 'Reads customers and orders for support', TRUE),
    ('ROLE_RBAC_ADMIN', 'Manages roles, permissions, and user role assignments', TRUE);

INSERT INTO user_roles (user_id, role_id)
SELECT ur.user_id, target.id
FROM user_roles ur
JOIN roles legacy ON legacy.id = ur.role_id
CROSS JOIN roles target
WHERE legacy.name = 'ROLE_MANAGER'
  AND target.name = 'ROLE_CATALOG_MANAGER';

INSERT INTO user_roles (user_id, role_id)
SELECT ur.user_id, target.id
FROM user_roles ur
JOIN roles legacy ON legacy.id = ur.role_id
CROSS JOIN roles target
WHERE legacy.name = 'ROLE_MANAGER'
  AND target.name = 'ROLE_ORDER_MANAGER';

DELETE FROM user_roles
WHERE role_id = (SELECT id FROM roles WHERE name = 'ROLE_MANAGER');

DELETE FROM role_permissions
WHERE role_id = (SELECT id FROM roles WHERE name = 'ROLE_MANAGER');

DELETE FROM roles
WHERE name = 'ROLE_MANAGER';

UPDATE permissions SET name = 'CART_READ_OWN',
    description = 'Read the current user cart'
WHERE name = 'CART_READ';
UPDATE permissions SET name = 'CART_ITEM_ADD_OWN',
    description = 'Add an item to the current user cart'
WHERE name = 'CART_ITEM_ADD';
UPDATE permissions SET name = 'CART_ITEM_REMOVE_OWN',
    description = 'Remove an item from the current user cart'
WHERE name = 'CART_ITEM_REMOVE';
UPDATE permissions SET name = 'ORDER_CREATE_OWN',
    description = 'Checkout the current user cart'
WHERE name = 'ORDER_CHECKOUT';
UPDATE permissions SET name = 'ORDER_READ_OWN',
    description = 'Read the current user order history'
WHERE name = 'ORDER_HISTORY_READ';

INSERT INTO permissions (name, description) VALUES
    ('PRODUCT_READ', 'Read products'),
    ('CATEGORY_READ', 'Read categories'),
    ('ORDER_READ_ANY', 'Read orders belonging to any customer'),
    ('USER_READ', 'Read user profiles'),
    ('USER_UPDATE', 'Update user profiles'),
    ('USER_DISABLE', 'Disable user accounts');

DELETE FROM role_permissions
WHERE role_id IN (
    SELECT id
    FROM roles
    WHERE system_role = TRUE
);

INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM roles r
JOIN permissions p ON p.name IN (
    'CART_READ_OWN',
    'CART_ITEM_ADD_OWN',
    'CART_ITEM_REMOVE_OWN',
    'ORDER_CREATE_OWN',
    'ORDER_READ_OWN'
)
WHERE r.name = 'ROLE_CUSTOMER';

INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM roles r
JOIN permissions p ON p.name IN (
    'PRODUCT_READ',
    'PRODUCT_CREATE',
    'PRODUCT_UPDATE',
    'PRODUCT_DELETE',
    'CATEGORY_READ',
    'CATEGORY_CREATE',
    'CATEGORY_UPDATE',
    'CATEGORY_DELETE'
)
WHERE r.name = 'ROLE_CATALOG_MANAGER';

INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM roles r
JOIN permissions p ON p.name IN (
    'ORDER_READ_ANY',
    'ORDER_STATUS_UPDATE'
)
WHERE r.name = 'ROLE_ORDER_MANAGER';

INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM roles r
JOIN permissions p ON p.name IN (
    'USER_READ',
    'ORDER_READ_ANY'
)
WHERE r.name = 'ROLE_SUPPORT';

INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM roles r
JOIN permissions p ON p.name IN (
    'ROLE_READ',
    'ROLE_CREATE',
    'ROLE_UPDATE',
    'ROLE_DELETE',
    'PERMISSION_READ',
    'USER_ROLE_READ',
    'USER_ROLE_ASSIGN',
    'USER_READ'
)
WHERE r.name = 'ROLE_RBAC_ADMIN';

INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM roles r
CROSS JOIN permissions p
WHERE r.name = 'ROLE_ADMIN';
