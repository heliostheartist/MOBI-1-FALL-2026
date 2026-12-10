-- T3 member API indexes for the shared Blow Nexus PostgreSQL schema.
-- Member data lives in users, department_members, departments, and
-- event_registrations. This script preserves the shared tables and data.

CREATE INDEX IF NOT EXISTS users_full_name_idx ON public.users (full_name);
CREATE INDEX IF NOT EXISTS users_mssv_idx ON public.users (mssv);
CREATE INDEX IF NOT EXISTS users_role_status_name_idx ON public.users (role, status, full_name, id);
CREATE INDEX IF NOT EXISTS department_members_department_user_idx ON public.department_members (department_id, user_id);
CREATE INDEX IF NOT EXISTS event_registrations_user_event_idx ON public.event_registrations (user_id, event_id);
