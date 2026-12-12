CREATE TABLE IF NOT EXISTS public.club_ownership_transfers (
  id BIGSERIAL PRIMARY KEY,
  previous_owner_id BIGINT NOT NULL REFERENCES public.users(id),
  new_owner_id BIGINT NOT NULL REFERENCES public.users(id),
  transferred_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  CHECK (previous_owner_id <> new_owner_id)
);

CREATE INDEX IF NOT EXISTS club_ownership_transfers_history_idx
  ON public.club_ownership_transfers (transferred_at DESC, id DESC);
