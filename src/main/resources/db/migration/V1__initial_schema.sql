-- Schema compatível com Hibernate 7.2 (ddl-auto: validate)
-- Gerado por Hibernate 7.2.12.Final + PostgreSQL

CREATE TABLE categories (
    id uuid NOT NULL,
    created_at timestamp(6) without time zone,
    description varchar(255),
    name varchar(255),
    updated_at timestamp(6) without time zone,
    CONSTRAINT categories_pkey PRIMARY KEY (id)
);

CREATE TABLE movements (
    id uuid NOT NULL,
    created_at timestamp(6) without time zone,
    quantity integer NOT NULL,
    reason varchar(255),
    type varchar(255),
    product_id uuid NOT NULL,
    CONSTRAINT movements_pkey PRIMARY KEY (id),
    CONSTRAINT movements_type_check CHECK ((type)::text = ANY ((ARRAY['ENTRY'::character varying, 'EXIT'::character varying])::text[]))
);

CREATE TABLE products (
    id uuid NOT NULL,
    created_at timestamp(6) without time zone,
    description varchar(255),
    name varchar(255),
    price numeric(38,2),
    quantity integer NOT NULL,
    sku varchar(255) NOT NULL,
    updated_at timestamp(6) without time zone,
    version bigint,
    category_id uuid,
    supplier_id uuid,
    CONSTRAINT products_pkey PRIMARY KEY (id),
    CONSTRAINT idx_product_sku UNIQUE (sku)
);

CREATE TABLE suppliers (
    id uuid NOT NULL,
    cnpj varchar(255) NOT NULL,
    contact varchar(255),
    created_at timestamp(6) without time zone,
    email varchar(255),
    name varchar(255),
    phone varchar(255),
    updated_at timestamp(6) without time zone,
    CONSTRAINT suppliers_pkey PRIMARY KEY (id),
    CONSTRAINT uk3ly07lsb43d0focsisfxcetja UNIQUE (cnpj)
);

CREATE TABLE users (
    id uuid NOT NULL,
    created_at timestamp(6) without time zone,
    enabled boolean NOT NULL,
    password varchar(255) NOT NULL,
    role varchar(50),
    username varchar(100) NOT NULL,
    CONSTRAINT users_pkey PRIMARY KEY (id),
    CONSTRAINT idx_user_username UNIQUE (username)
);

-- Índices
CREATE INDEX idx_movement_created_at ON movements USING btree (created_at);
CREATE INDEX idx_movement_product ON movements USING btree (product_id);
CREATE INDEX idx_product_category ON products USING btree (category_id);
CREATE INDEX idx_product_created_at ON products USING btree (created_at);
CREATE INDEX idx_product_supplier ON products USING btree (supplier_id);

-- Foreign keys
ALTER TABLE products
    ADD CONSTRAINT fk6i174ixi9087gcvvut45em7fd FOREIGN KEY (supplier_id) REFERENCES suppliers(id);
ALTER TABLE products
    ADD CONSTRAINT fkog2rp4qthbtt2lfyhfo32lsw9 FOREIGN KEY (category_id) REFERENCES categories(id);
ALTER TABLE movements
    ADD CONSTRAINT fksa9yjx1fbsv0amnaa0ffrdu33 FOREIGN KEY (product_id) REFERENCES products(id);
