create table report_schedule (
    id uuid primary key,
    client_company_id uuid references client_company (id),
    report_type varchar(50) not null,
    cron varchar(100) not null,
    format varchar(10) not null,
    is_active boolean not null default true,
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now()
);
create trigger report_schedule_set_updated_at before update on report_schedule
    for each row execute function set_updated_at();

create table report_run (
    id uuid primary key,
    schedule_id uuid not null references report_schedule (id),
    file_id uuid references file_object (id),
    status varchar(20) not null check (status in ('PENDING', 'SUCCESS', 'FAILED')),
    error text,
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now()
);
create trigger report_run_set_updated_at before update on report_run
    for each row execute function set_updated_at();
