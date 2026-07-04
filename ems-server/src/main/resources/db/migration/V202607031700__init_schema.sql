create table if not exists customer_unit (
    id bigint auto_increment primary key,
    customer_code varchar(64) not null,
    customer_name varchar(128) not null,
    credit_code varchar(64),
    contact_name varchar(64),
    contact_phone varchar(32),
    address varchar(255),
    status varchar(32) not null,
    remark varchar(500),
    created_by bigint,
    created_at datetime not null default current_timestamp,
    updated_by bigint,
    updated_at datetime not null default current_timestamp,
    deleted tinyint not null default 0,
    constraint uk_customer_code_deleted unique (customer_code, deleted)
);

create table if not exists project_site (
    id bigint auto_increment primary key,
    customer_id bigint not null,
    project_code varchar(64) not null,
    project_name varchar(128) not null,
    address varchar(255),
    contact_name varchar(64),
    contact_phone varchar(32),
    status varchar(32) not null,
    remark varchar(500),
    created_by bigint,
    created_at datetime not null default current_timestamp,
    updated_by bigint,
    updated_at datetime not null default current_timestamp,
    deleted tinyint not null default 0,
    constraint uk_project_code_deleted unique (project_code, deleted)
);

create index idx_project_customer on project_site (customer_id, deleted);
create index idx_project_name on project_site (project_name);

create table if not exists elevator_type (
    id bigint auto_increment primary key,
    type_code varchar(64) not null,
    type_name varchar(64) not null,
    status varchar(32) not null,
    remark varchar(500),
    created_by bigint,
    created_at datetime not null default current_timestamp,
    updated_by bigint,
    updated_at datetime not null default current_timestamp,
    deleted tinyint not null default 0,
    constraint uk_elevator_type_code_deleted unique (type_code, deleted)
);

create table if not exists elevator (
    id bigint auto_increment primary key,
    elevator_code varchar(64) not null,
    elevator_name varchar(128) not null,
    customer_id bigint not null,
    project_id bigint not null,
    location_text varchar(255),
    type_id bigint not null,
    brand varchar(64),
    model varchar(64),
    register_code varchar(128),
    factory_code varchar(128),
    commissioned_date date,
    maintenance_cycle_days int not null,
    next_maintenance_date date,
    status varchar(32) not null,
    remark varchar(500),
    created_by bigint,
    created_at datetime not null default current_timestamp,
    updated_by bigint,
    updated_at datetime not null default current_timestamp,
    deleted tinyint not null default 0,
    constraint uk_elevator_code_deleted unique (elevator_code, deleted)
);

create index idx_elevator_customer_project on elevator (customer_id, project_id, deleted);
create index idx_elevator_type_status on elevator (type_id, status, deleted);

create table if not exists maintainer_profile (
    id bigint auto_increment primary key,
    user_id bigint,
    employee_no varchar(64) not null,
    real_name varchar(64) not null,
    mobile varchar(32),
    team_name varchar(64),
    certificate_no varchar(128),
    skill_tags varchar(255),
    status varchar(32) not null,
    remark varchar(500),
    created_by bigint,
    created_at datetime not null default current_timestamp,
    updated_by bigint,
    updated_at datetime not null default current_timestamp,
    deleted tinyint not null default 0,
    constraint uk_maintainer_employee_no_deleted unique (employee_no, deleted)
);
