create table employee_pay_rate (
    id uuid primary key,
    employee_id uuid not null references employee (id),
    pay_basis varchar(10) not null check (pay_basis in ('HOURLY', 'DAILY', 'MONTHLY')),
    amount bigint not null check (amount >= 0),
    monthly_divisor int check (monthly_divisor > 0),
    effective_from date not null,
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now(),
    unique (employee_id, effective_from)
);
create trigger employee_pay_rate_set_updated_at before update on employee_pay_rate
    for each row execute function set_updated_at();

create table deduction_type (
    code varchar(30) not null,
    effective_from date not null,
    name varchar(100) not null,
    employee_percent numeric(5,2) not null check (employee_percent between 0 and 100),
    salary_cap bigint check (salary_cap >= 0),
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now(),
    primary key (code, effective_from)
);
create trigger deduction_type_set_updated_at before update on deduction_type
    for each row execute function set_updated_at();

create table employee_deduction (
    id uuid primary key,
    employee_id uuid not null references employee (id),
    deduction_code varchar(30) not null,
    registered_wage bigint not null check (registered_wage >= 0),
    valid_from date not null,
    valid_to date,
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now(),
    check (valid_to is null or valid_to >= valid_from),
    exclude using gist (employee_id with =, deduction_code with =, daterange(valid_from, valid_to, '[]') with &&)
);
create trigger employee_deduction_set_updated_at before update on employee_deduction
    for each row execute function set_updated_at();

create table payroll_period (
    id uuid primary key,
    client_company_id uuid not null references client_company (id),
    name varchar(100) not null,
    start_date date not null,
    end_date date not null,
    pay_date date not null,
    status varchar(20) not null default 'DRAFT' check (status in ('DRAFT', 'CALCULATED', 'RELEASED')),
    released_by uuid references app_user (id),
    released_at timestamptz,
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now(),
    check (end_date >= start_date),
    exclude using gist (client_company_id with =, daterange(start_date, end_date, '[]') with &&)
);
create trigger payroll_period_set_updated_at before update on payroll_period
    for each row execute function set_updated_at();

create table payslip (
    id uuid primary key,
    payroll_period_id uuid not null references payroll_period (id),
    employee_id uuid not null references employee (id),
    revision int not null default 1 check (revision > 0),
    pay_basis varchar(10) not null check (pay_basis in ('HOURLY', 'DAILY', 'MONTHLY')),
    rate bigint not null,
    paid_days numeric(6,2) not null default 0,
    paid_minutes int not null default 0,
    gross bigint not null,
    total_deduction bigint not null,
    net bigint not null,
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now(),
    unique (payroll_period_id, employee_id)
);
create trigger payslip_set_updated_at before update on payslip
    for each row execute function set_updated_at();

create index payslip_employee_id_idx on payslip (employee_id);

create table payslip_line (
    id uuid primary key,
    payslip_id uuid not null references payslip (id) on delete cascade,
    kind varchar(20) not null check (kind in ('EARNING', 'DEDUCTION', 'ADJUSTMENT')),
    code varchar(30) not null,
    label varchar(150) not null,
    quantity numeric(10,2) not null,
    rate bigint not null,
    amount bigint not null,
    source_date date,
    note text,
    created_by uuid references app_user (id),
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now()
);
create trigger payslip_line_set_updated_at before update on payslip_line
    for each row execute function set_updated_at();

create index payslip_line_payslip_id_idx on payslip_line (payslip_id);

create table payroll_adjustment (
    id uuid primary key,
    employee_id uuid not null references employee (id),
    source_period_id uuid not null references payroll_period (id),
    applied_line_id uuid references payslip_line (id) on delete set null,
    amount bigint not null,
    reason text not null,
    source_date date not null,
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now()
);
create trigger payroll_adjustment_set_updated_at before update on payroll_adjustment
    for each row execute function set_updated_at();

create index payroll_adjustment_employee_id_idx on payroll_adjustment (employee_id);
