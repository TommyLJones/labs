SET search_path TO inventory;

create sequence inventory_id_seq start with 2000 increment by 1;

create table inventory
(
    id           bigint not null default nextval('inventory.inventory_id_seq'),
    product_code text   not null unique,
    quantity     bigint not null,
    primary key (id)
);
