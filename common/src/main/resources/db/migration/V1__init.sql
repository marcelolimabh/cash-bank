create table if not exists processed_messages (
  service varchar(100) not null,
  message_id uuid not null,
  processed_at timestamp with time zone not null,
  primary key (service, message_id)
);

create table if not exists accounts (
  account_id uuid not null,
  balance numeric(19, 2) not null,
  currency varchar(3) not null,
  created_at timestamp with time zone not null,
  updated_at timestamp with time zone not null,
  primary key (account_id)
);

create table if not exists balance_projection (
  account_id uuid not null,
  balance numeric(19, 2) not null,
  currency varchar(3) not null,
  updated_at timestamp with time zone not null,
  primary key (account_id)
);

create table if not exists statement_projection (
  entry_id uuid not null,
  account_id uuid not null,
  type varchar(50) not null,
  amount numeric(19, 2) not null,
  currency varchar(3) not null,
  occurred_at timestamp with time zone not null,
  correlation_id uuid not null,
  message_id uuid not null,
  primary key (entry_id),
  unique (message_id)
);

