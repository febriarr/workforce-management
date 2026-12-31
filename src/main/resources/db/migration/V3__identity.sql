create table app_user (
    id uuid primary key,
    employee_id uuid unique references employee (id),
    full_name varchar(150) not null,
    login_id varchar(50) not null unique check (login_id = lower(login_id)),
    email varchar(255),
    password_hash varchar(200) not null,
    status varchar(20) not null default 'ACTIVE' check (status in ('ACTIVE', 'DISABLED')),
    must_change_password boolean not null default true,
    failed_login_attempts int not null default 0,
    locked_until timestamptz,
    active_session_id varchar(64),
    active_device_hash varchar(64),
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now()
);
create trigger app_user_set_updated_at before update on app_user
    for each row execute function set_updated_at();

create unique index app_user_email_key on app_user (lower(email)) where email is not null;

create table role (
    id uuid primary key,
    code varchar(50) not null unique,
    name varchar(100) not null,
    description varchar(255),
    system_role boolean not null default false,
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now()
);
create trigger role_set_updated_at before update on role
    for each row execute function set_updated_at();

create table permission (
    id uuid primary key,
    code varchar(100) not null unique,
    description varchar(255) not null,
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now()
);
create trigger permission_set_updated_at before update on permission
    for each row execute function set_updated_at();

create table user_role (
    user_id uuid not null references app_user (id) on delete cascade,
    role_id uuid not null references role (id),
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now(),
    primary key (user_id, role_id)
);
create trigger user_role_set_updated_at before update on user_role
    for each row execute function set_updated_at();

create index user_role_role_id_idx on user_role (role_id);

create table role_permission (
    role_id uuid not null references role (id) on delete cascade,
    permission_id uuid not null references permission (id) on delete cascade,
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now(),
    primary key (role_id, permission_id)
);
create trigger role_permission_set_updated_at before update on role_permission
    for each row execute function set_updated_at();

create table user_scope (
    id uuid primary key,
    user_id uuid not null references app_user (id) on delete cascade,
    department_id uuid references department (id),
    division_id uuid references division (id),
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now(),
    check (num_nonnulls(department_id, division_id) = 1),
    unique (user_id, department_id),
    unique (user_id, division_id)
);
create trigger user_scope_set_updated_at before update on user_scope
    for each row execute function set_updated_at();

create table user_device (
    id uuid primary key,
    user_id uuid not null references app_user (id) on delete cascade,
    device_key_hash varchar(64) not null,
    public_key text,
    platform varchar(20) not null check (platform in ('ANDROID', 'IOS', 'WEB', 'UNKNOWN')),
    model varchar(100),
    status varchar(20) not null default 'PENDING' check (status in ('PENDING', 'ACTIVE', 'REVOKED')),
    approved_by uuid references app_user (id),
    approved_at timestamptz,
    last_seen_at timestamptz,
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now(),
    unique (user_id, device_key_hash)
);
create trigger user_device_set_updated_at before update on user_device
    for each row execute function set_updated_at();

-- Satu akun hanya punya satu device aktif, dan satu device hanya aktif untuk satu akun.
create unique index user_device_one_active_per_user on user_device (user_id) where status = 'ACTIVE';
create unique index user_device_one_active_owner on user_device (device_key_hash) where status = 'ACTIVE';

create table file_object (
    id uuid primary key,
    r2_key varchar(255) not null unique,
    content_type varchar(100) not null,
    size bigint not null check (size >= 0),
    sha256 char(64) not null,
    uploaded_by uuid not null references app_user (id),
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now()
);
create trigger file_object_set_updated_at before update on file_object
    for each row execute function set_updated_at();

-- Append only: tidak punya updated_at. actor_id null untuk kejadian tanpa user (mis. login gagal).
create table audit_log (
    id uuid primary key,
    actor_id uuid references app_user (id),
    action varchar(60) not null,
    entity varchar(60) not null,
    entity_id uuid,
    before_data jsonb,
    after_data jsonb,
    reason text,
    ip_address varchar(64),
    created_at timestamptz not null default now()
);
create index audit_log_entity_idx on audit_log (entity, entity_id, created_at);
create index audit_log_actor_idx on audit_log (actor_id, created_at);

insert into role (id, code, name, description, system_role) values
    ('019b0000-0000-7000-8000-000000000001', 'SUPER_ADMIN', 'Super Admin', 'Akses penuh ke seluruh sistem', true),
    ('019b0000-0000-7000-8000-000000000002', 'ADMIN', 'Admin', 'Mengelola data master dan user', true);
