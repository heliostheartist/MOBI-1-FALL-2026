-- T5: Allow 'pending' in public.users.status alongside active, left, locked.
ALTER TABLE public.users
  DROP CONSTRAINT IF EXISTS users_status_check;

ALTER TABLE public.users
  ADD CONSTRAINT users_status_check
  CHECK (status IN ('active', 'pending', 'left', 'locked'));

