create table leave_type (
    id uuid primary key,
    code varchar(30) not null unique,
    name varchar(100) not null,
    is_paid boolean not null default false,
    annual_quota_days int check (annual_quota_days >= 0),
    requires_attachment boolean not null default false,
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now()
);
create trigger leave_type_set_updated_at before update on leave_type
    for each row execute function set_updated_at();

create table leave_request (
    id uuid primary key,
    employee_id uuid not null references employee (id),
    leave_type_id uuid not null references leave_type (id),
    attachment_file_id uuid references file_object (id),
    start_date date not null,
    end_date date not null,
    total_days int not null check (total_days > 0),
    reason text not null,
    is_paid boolean not null,
    status varchar(20) not null default 'PENDING' check (status in ('PENDING', 'APPROVED', 'REJECTED', 'CANCELLED')),
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now(),
    check (end_date >= start_date)
);
create trigger leave_request_set_updated_at before update on leave_request
    for each row execute function set_updated_at();

create index leave_request_employee_id_start_date_idx on leave_request (employee_id, start_date);

create table hour_bank_request (
    id uuid primary key,
    employee_id uuid not null references employee (id),
    use_date date not null,
    minutes int not null check (minutes > 0),
    reason text not null,
    status varchar(20) not null default 'PENDING' check (status in ('PENDING', 'APPROVED', 'REJECTED', 'CANCELLED')),
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now()
);
create trigger hour_bank_request_set_updated_at before update on hour_bank_request
    for each row execute function set_updated_at();

create index hour_bank_request_employee_id_idx on hour_bank_request (employee_id);

create table hour_bank_entry (
    id uuid primary key,
    employee_id uuid not null references employee (id),
    attendance_id uuid references attendance (id),
    request_id uuid references hour_bank_request (id),
    work_date date not null,
    minutes int not null check (minutes <> 0),
    kind varchar(20) not null check (kind in ('ACCRUAL', 'USAGE', 'ADJUSTMENT')),
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now()
);
create trigger hour_bank_entry_set_updated_at before update on hour_bank_entry
    for each row execute function set_updated_at();

create index hour_bank_entry_employee_id_work_date_idx on hour_bank_entry (employee_id, work_date);

create table approval_flow (
    id uuid primary key,
    division_id uuid not null references division (id),
    request_type varchar(20) not null check (request_type in ('LEAVE', 'HOUR_BANK')),
    mode varchar(10) not null check (mode in ('ALL', 'ANY')),
    is_active boolean not null default true,
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now()
);
create trigger approval_flow_set_updated_at before update on approval_flow
    for each row execute function set_updated_at();

create unique index approval_flow_one_active on approval_flow (division_id, request_type) where is_active;

create table approval_flow_approver (
    flow_id uuid not null references approval_flow (id) on delete cascade,
    user_id uuid not null references app_user (id),
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now(),
    primary key (flow_id, user_id)
);
create trigger approval_flow_approver_set_updated_at before update on approval_flow_approver
    for each row execute function set_updated_at();

create table approval (
    id uuid primary key,
    leave_request_id uuid references leave_request (id),
    hour_bank_request_id uuid references hour_bank_request (id),
    approver_id uuid not null references app_user (id),
    mode varchar(10) not null check (mode in ('ALL', 'ANY')),
    decision varchar(20) not null default 'PENDING' check (decision in ('PENDING', 'APPROVED', 'REJECTED')),
    decided_at timestamptz,
    note text,
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now(),
    check (num_nonnulls(leave_request_id, hour_bank_request_id) = 1),
    unique (leave_request_id, approver_id),
    unique (hour_bank_request_id, approver_id)
);
create trigger approval_set_updated_at before update on approval
    for each row execute function set_updated_at();

create index approval_approver_id_decision_idx on approval (approver_id, decision);
