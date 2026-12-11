-- Apply once to PostgreSQL databases created before event CRUD was connected to /api/v1.
ALTER TABLE public.events ADD COLUMN IF NOT EXISTS register_deadline TIMESTAMPTZ;
ALTER TABLE public.events ADD COLUMN IF NOT EXISTS cancelled_at TIMESTAMPTZ;
ALTER TABLE public.events ADD COLUMN IF NOT EXISTS cancel_reason TEXT;
UPDATE public.events SET register_deadline = start_time WHERE register_deadline IS NULL;

ALTER TABLE public.event_registrations ADD COLUMN IF NOT EXISTS cancelled_at TIMESTAMPTZ;
