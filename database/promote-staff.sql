-- Register the intended staff account through the app first.
-- A trusted database administrator must replace the address and role below.
-- Public registration always creates TOURIST accounts; it cannot grant staff roles.
USE explore_lanka;
SET @staff_email = 'replace-with-staff-email@example.com';
SET @staff_role = 'TOURISM_OPERATION_MANAGER';
START TRANSACTION;
DELETE ur FROM user_roles ur JOIN users u ON u.id=ur.user_id
 WHERE u.email=@staff_email AND EXISTS (SELECT 1 FROM roles WHERE name=@staff_role);
INSERT INTO user_roles(user_id,role_id)
 SELECT u.id,r.id FROM users u CROSS JOIN roles r WHERE u.email=@staff_email AND r.name=@staff_role;
COMMIT;
