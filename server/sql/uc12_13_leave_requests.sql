-- Persistent member leave requests and an optional reason for account status changes.
ALTER TABLE public.users
  ADD COLUMN IF NOT EXISTS status_reason TEXT,
  ADD COLUMN IF NOT EXISTS updated_at TIMESTAMPTZ NOT NULL DEFAULT now();

CREATE TABLE IF NOT EXISTS public.member_leave_requests (
  id BIGSERIAL PRIMARY KEY,
  user_id BIGINT NOT NULL REFERENCES public.users(id) ON DELETE RESTRICT,
  reason TEXT NOT NULL CHECK (char_length(trim(reason)) BETWEEN 1 AND 2000),
  status TEXT NOT NULL DEFAULT 'pending'
    CHECK (status IN ('pending', 'approved', 'rejected')),
  submitted_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  decided_at TIMESTAMPTZ,
  decided_by BIGINT REFERENCES public.users(id) ON DELETE SET NULL,
  decision_note TEXT
);

CREATE UNIQUE INDEX IF NOT EXISTS member_leave_one_pending_per_user_idx
  ON public.member_leave_requests (user_id)
  WHERE status = 'pending';

CREATE INDEX IF NOT EXISTS member_leave_requests_status_submitted_idx
  ON public.member_leave_requests (status, submitted_at DESC);
