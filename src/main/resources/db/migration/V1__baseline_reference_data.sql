create table if not exists roles (
    id bigserial primary key,
    name varchar(40) not null unique,
    label varchar(255),
    description varchar(255),
    system_role boolean not null default true,
    created_at timestamp not null default now(),
    updated_at timestamp,
    version bigint
);
create table if not exists system_settings (
    id bigserial primary key,
    setting_key varchar(255) not null unique,
    setting_value varchar(255) not null,
    value_type varchar(40) not null,
    category varchar(255),
    description varchar(255),
    editable boolean not null default true,
    updated_at_business timestamp,
    created_at timestamp not null default now(),
    updated_at timestamp,
    version bigint
);
insert into roles(name,label,description,system_role,created_at) values
('CLIENT','Client','Accès client',true,now()),('AGENT','Agent','Accès agent',true,now()),('ADMIN','Administrateur','Administration',true,now()) on conflict (name) do nothing;
insert into system_settings(setting_key,setting_value,value_type,category,description,editable,updated_at_business,created_at) values
('INITIAL_BALANCE','25000','DECIMAL','BANKING','Solde initial',true,now(),now()),('DEFAULT_CURRENCY','XOF','STRING','BANKING','Devise',true,now(),now()),('TRANSFER_FEE','500','DECIMAL','TRANSACTION','Frais',true,now(),now()),('DAILY_TRANSFER_LIMIT','2000000','DECIMAL','TRANSACTION','Plafond',true,now(),now()),('STRONG_VALIDATION_THRESHOLD','500000','DECIMAL','SECURITY','Seuil OTP',true,now(),now()),('EXTERNAL_TRANSFERS_ENABLED','true','BOOLEAN','TRANSACTION','Virements externes',true,now(),now()) on conflict (setting_key) do nothing;
