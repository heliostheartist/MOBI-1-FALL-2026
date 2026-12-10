-- Apply these indexes to keep member search and pagination responsive.
CREATE INDEX IF NOT EXISTS users_full_name_idx ON users (full_name);
CREATE INDEX IF NOT EXISTS users_mssv_idx ON users (mssv);
CREATE INDEX IF NOT EXISTS users_role_status_name_idx ON users (role, status, full_name, id);
CREATE INDEX IF NOT EXISTS department_members_department_user_idx ON department_members (department_id, user_id);
CREATE INDEX IF NOT EXISTS event_registrations_user_event_idx ON event_registrations (user_id, event_id);
