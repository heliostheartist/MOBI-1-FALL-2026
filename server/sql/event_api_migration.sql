-- Apply once to PostgreSQL databases created before event CRUD was connected to /api/v1.
ALTER TABLE public.events ADD COLUMN IF NOT EXISTS register_deadline TIMESTAMPTZ;
ALTER TABLE public.events ADD COLUMN IF NOT EXISTS cancelled_at TIMESTAMPTZ;
ALTER TABLE public.events ADD COLUMN IF NOT EXISTS cancel_reason TEXT;
ALTER TABLE public.events DROP CONSTRAINT IF EXISTS events_status_check;
ALTER TABLE public.events ADD CONSTRAINT events_status_check
  CHECK (status IN ('active', 'upcoming', 'ongoing', 'ended', 'cancelled'));
UPDATE public.events SET register_deadline = start_time WHERE register_deadline IS NULL;

ALTER TABLE public.event_registrations ADD COLUMN IF NOT EXISTS cancelled_at TIMESTAMPTZ;

ALTER TABLE public.notifications ADD COLUMN IF NOT EXISTS type TEXT NOT NULL DEFAULT 'announcement';
ALTER TABLE public.notifications ADD COLUMN IF NOT EXISTS ref_id BIGINT;

CREATE TABLE IF NOT EXISTS public.device_tokens (
  id BIGSERIAL PRIMARY KEY,
  user_id BIGINT NOT NULL REFERENCES public.users(id) ON DELETE CASCADE,
  fcm_token TEXT NOT NULL UNIQUE,
  created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
