-- Apply once to the shared Blow Nexus PostgreSQL database.
-- Keeps QR secrets server-side; expired/revoked tokens cannot be reused.
CREATE TABLE IF NOT EXISTS public.attendance_qr_tokens (
    id BIGSERIAL PRIMARY KEY,
    event_id INTEGER NOT NULL REFERENCES public.events(id) ON DELETE CASCADE,
    token CHAR(48) NOT NULL UNIQUE,
    expires_at TIMESTAMPTZ NOT NULL,
    created_by INTEGER NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    revoked_at TIMESTAMPTZ
);

CREATE INDEX IF NOT EXISTS attendance_qr_tokens_active_event_idx
    ON public.attendance_qr_tokens (event_id, expires_at)
    WHERE revoked_at IS NULL;

CREATE UNIQUE INDEX IF NOT EXISTS event_registrations_one_per_event_user_idx
    ON public.event_registrations (event_id, user_id);

ALTER TABLE public.event_registrations
    ADD COLUMN IF NOT EXISTS checked_in_at TIMESTAMPTZ;

ALTER TABLE public.event_registrations
    ADD COLUMN IF NOT EXISTS check_in_method TEXT;
