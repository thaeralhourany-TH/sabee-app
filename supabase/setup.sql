-- Extensya Invoices: shared tables for phone + desktop sync
create table if not exists public.months (
  key text primary key,
  title text,
  opening numeric default 0,
  updated_at timestamptz default now()
);
create table if not exists public.invoices (
  id text primary key,
  month text not null,
  pos int not null default 0,
  name text,
  branch text,
  amount numeric,
  status text,
  note text,
  pages jsonb default '[]'::jsonb,
  updated_at timestamptz default now()
);
create index if not exists invoices_month_idx on public.invoices(month, pos);

alter table public.months enable row level security;
alter table public.invoices enable row level security;
create policy "team all months" on public.months for all to authenticated using (true) with check (true);
create policy "team all invoices" on public.invoices for all to authenticated using (true) with check (true);

insert into storage.buckets (id, name, public) values ('invoices', 'invoices', false) on conflict (id) do nothing;
create policy "team read files" on storage.objects for select to authenticated using (bucket_id = 'invoices');
create policy "team add files" on storage.objects for insert to authenticated with check (bucket_id = 'invoices');
create policy "team change files" on storage.objects for update to authenticated using (bucket_id = 'invoices');
create policy "team delete files" on storage.objects for delete to authenticated using (bucket_id = 'invoices');

alter publication supabase_realtime add table public.months, public.invoices;
