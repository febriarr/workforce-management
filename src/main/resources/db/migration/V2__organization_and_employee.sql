-- Semua primary key UUIDv7, dibuat oleh aplikasi (PostgreSQL < 18 belum punya uuidv7()).
create extension if not exists btree_gist;

create function set_updated_at() returns trigger language plpgsql as $$
begin
    new.updated_at = now();
    return new;
end
$$;

create table client_company (
    id uuid primary key,
    code varchar(30) not null unique,
    name varchar(150) not null,
    is_active boolean not null default true,
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now()
);
create trigger client_company_set_updated_at before update on client_company
    for each row execute function set_updated_at();

create table work_site (
    id uuid primary key,
    client_company_id uuid not null references client_company (id),
    name varchar(150) not null,
    latitude numeric(9,6) not null check (latitude between -90 and 90),
    longitude numeric(9,6) not null check (longitude between -180 and 180),
    radius_m int not null check (radius_m > 0),
    timezone varchar(50) not null default 'Asia/Jakarta',
    is_active boolean not null default true,
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now(),
    unique (client_company_id, name)
);
create trigger work_site_set_updated_at before update on work_site
    for each row execute function set_updated_at();

create table attendance_policy (
    id uuid primary key,
    name varchar(100) not null unique,
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now()
);
create trigger attendance_policy_set_updated_at before update on attendance_policy
    for each row execute function set_updated_at();

create table attendance_policy_version (
    id uuid primary key,
    policy_id uuid not null references attendance_policy (id),
    effective_from date not null,
    in_threshold_min int not null check (in_threshold_min between 0 and 59),
    out_threshold_min int not null check (out_threshold_min between 0 and 59),
    break_threshold_min int not null check (break_threshold_min between 0 and 59),
    rounding_unit_min int not null default 60 check (rounding_unit_min > 0),
    weekly_target_min int not null default 2400 check (weekly_target_min > 0),
    max_open_min int not null check (max_open_min > 0),
    short_day_mode varchar(20) not null default 'UNPAID' check (short_day_mode in ('UNPAID', 'PRORATED')),
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now(),
    unique (policy_id, effective_from)
);
create trigger attendance_policy_version_set_updated_at before update on attendance_policy_version
    for each row execute function set_updated_at();

create table attendance_policy_day (
    version_id uuid not null references attendance_policy_version (id) on delete cascade,
    day_of_week smallint not null check (day_of_week between 1 and 7),
    full_day_min int not null check (full_day_min between 0 and 1440),
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now(),
    primary key (version_id, day_of_week)
);
create trigger attendance_policy_day_set_updated_at before update on attendance_policy_day
    for each row execute function set_updated_at();

create table department (
    id uuid primary key,
    client_company_id uuid not null references client_company (id),
    name varchar(150) not null,
    is_active boolean not null default true,
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now(),
    unique (client_company_id, name)
);
create trigger department_set_updated_at before update on department
    for each row execute function set_updated_at();

create table division (
    id uuid primary key,
    department_id uuid not null references department (id),
    attendance_policy_id uuid references attendance_policy (id),
    name varchar(150) not null,
    is_active boolean not null default true,
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now(),
    unique (department_id, name)
);
create trigger division_set_updated_at before update on division
    for each row execute function set_updated_at();

create table work_day_override (
    id uuid primary key,
    division_id uuid not null references division (id),
    work_date date not null,
    full_day_min int not null check (full_day_min between 0 and 1440),
    note text,
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now(),
    unique (division_id, work_date)
);
create trigger work_day_override_set_updated_at before update on work_day_override
    for each row execute function set_updated_at();

create table employee (
    id uuid primary key,
    employee_no varchar(30) not null unique,
    full_name varchar(150) not null,
    phone varchar(30) not null,
    joined_on date not null,
    status varchar(20) not null default 'ACTIVE' check (status in ('ACTIVE', 'INACTIVE')),
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now()
);
create trigger employee_set_updated_at before update on employee
    for each row execute function set_updated_at();

create table employee_assignment (
    id uuid primary key,
    employee_id uuid not null references employee (id),
    division_id uuid not null references division (id),
    work_site_id uuid not null references work_site (id),
    position varchar(100) not null,
    valid_from date not null,
    valid_to date,
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now(),
    check (valid_to is null or valid_to >= valid_from),
    exclude using gist (employee_id with =, daterange(valid_from, valid_to, '[]') with &&)
);
create trigger employee_assignment_set_updated_at before update on employee_assignment
    for each row execute function set_updated_at();

create index employee_assignment_division_id_idx on employee_assignment (division_id);
