INSERT INTO app_user (id, username, password, email, role, is_active, is_suspend, failed_attempts) VALUES
(1, 'superadmin', '$2a$10$h9wQC8d4f01K9acceVkAZejHs.TolWjQ6SzBEmlu.9PcPwIET.mVS', 'superadmin@auth.local', 'SUPER_ADMIN', TRUE, FALSE, 0),
(2, 'adminview', '$2a$10$h9wQC8d4f01K9acceVkAZejHs.TolWjQ6SzBEmlu.9PcPwIET.mVS', 'adminview@auth.local', 'ADMIN_VIEW_ONLY', TRUE, FALSE, 0),
(3, 'member1', '$2a$10$h9wQC8d4f01K9acceVkAZejHs.TolWjQ6SzBEmlu.9PcPwIET.mVS', 'member1@auth.local', 'MEMBER', TRUE, FALSE, 0),
(4, 'member2', '$2a$10$h9wQC8d4f01K9acceVkAZejHs.TolWjQ6SzBEmlu.9PcPwIET.mVS', 'member2@auth.local', 'MEMBER', TRUE, FALSE, 0),
(5, 'member3', '$2a$10$h9wQC8d4f01K9acceVkAZejHs.TolWjQ6SzBEmlu.9PcPwIET.mVS', 'member3@auth.local', 'MEMBER', FALSE, FALSE, 0),
(6, 'member4', '$2a$10$h9wQC8d4f01K9acceVkAZejHs.TolWjQ6SzBEmlu.9PcPwIET.mVS', 'member4@auth.local', 'MEMBER', FALSE, TRUE, 0),
(7, 'member5', '$2a$10$h9wQC8d4f01K9acceVkAZejHs.TolWjQ6SzBEmlu.9PcPwIET.mVS', 'member5@auth.local', 'MEMBER', TRUE, FALSE, 2);