create table attendance (
    id uuid primary key,
    employee_id uuid not null references employee (id),
    work_date date not null,
    division_id uuid not null references division (id),
    work_site_id uuid not null references work_site (id),
    policy_version_id uuid not null references attendance_policy_version (id),
    clock_in_at timestamptz not null,
    clock_out_at timestamptz,
    rounded_in_at timestamptz not null,
    rounded_out_at timestamptz,
    full_day_min int not null check (full_day_min >= 0),
    break_minutes int not null default 0 check (break_minutes >= 0),
    worked_minutes int not null default 0 check (worked_minutes >= 0),
    excess_minutes int not null default 0 check (excess_minutes >= 0),
    status varchar(20) not null check (status in ('OPEN', 'COMPLETED', 'NEEDS_CORRECTION')),
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now(),
    unique (employee_id, work_date),
    check (clock_out_at is null or clock_out_at >= clock_in_at)
);
create trigger attendance_set_updated_at before update on attendance
    for each row execute function set_updated_at();

create index attendance_division_id_work_date_idx on attendance (division_id, work_date);

create table attendance_event (
    id uuid primary key,
    attendance_id uuid references attendance (id),
    device_id uuid not null references user_device (id),
    type varchar(20) not null check (type in ('CLOCK_IN', 'CLOCK_OUT', 'BREAK_START', 'BREAK_END')),
    occurred_at timestamptz not null,
    latitude numeric(9,6) not null,
    longitude numeric(9,6) not null,
    accuracy_m int not null,
    distance_m int not null,
    is_mock boolean not null,
    client_event_id uuid not null unique,
    result varchar(20) not null check (result in ('ACCEPTED', 'REJECTED')),
    reject_reason varchar(255),
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now()
);
create trigger attendance_event_set_updated_at before update on attendance_event
    for each row execute function set_updated_at();

create index attendance_event_attendance_id_idx on attendance_event (attendance_id);

create table break_record (
    id uuid primary key,
    attendance_id uuid not null references attendance (id) on delete cascade,
    started_at timestamptz not null,
    ended_at timestamptz,
    rounded_start_at timestamptz not null,
    duration_min int check (duration_min >= 0),
    note text,
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now(),
    check (ended_at is null or ended_at >= started_at)
);
create trigger break_record_set_updated_at before update on break_record
    for each row execute function set_updated_at();

create index break_record_attendance_id_idx on break_record (attendance_id);

create unique index break_record_one_open on break_record (attendance_id) where ended_at is null;

create table attendance_correction (
    id uuid primary key,
    attendance_id uuid not null references attendance (id),
    requested_by uuid not null references app_user (id),
    reviewed_by uuid references app_user (id),
    evidence_file_id uuid references file_object (id),
    proposed_changes jsonb not null,
    before_data jsonb not null,
    reason text not null,
    status varchar(20) not null default 'PENDING' check (status in ('PENDING', 'APPROVED', 'REJECTED', 'CANCELLED')),
    reviewed_at timestamptz,
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now()
);
create trigger attendance_correction_set_updated_at before update on attendance_correction
    for each row execute function set_updated_at();

create index attendance_correction_attendance_id_idx on attendance_correction (attendance_id);

create index attendance_correction_status_idx on attendance_correction (status);
