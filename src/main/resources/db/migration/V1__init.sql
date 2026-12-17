CREATE TABLE franchises (
    id BINARY(16) NOT NULL,
    name VARCHAR(100) NOT NULL,
    CONSTRAINT pk_franchises PRIMARY KEY (id),
    CONSTRAINT uk_franchises_name UNIQUE (name)
);

CREATE TABLE branches (
    id BINARY(16) NOT NULL,
    name VARCHAR(120) NOT NULL,
    franchise_id BINARY(16) NOT NULL,
    CONSTRAINT pk_branches PRIMARY KEY (id),
    CONSTRAINT uk_branch_franchise_name UNIQUE (franchise_id, name),
    CONSTRAINT fk_branches_franchise FOREIGN KEY (franchise_id) REFERENCES franchises (id)
);

CREATE TABLE products (
    id BINARY(16) NOT NULL,
    name VARCHAR(120) NOT NULL,
    stock INT NOT NULL,
    branch_id BINARY(16) NOT NULL,
    CONSTRAINT pk_products PRIMARY KEY (id),
    CONSTRAINT uk_product_branch_name UNIQUE (branch_id, name),
    CONSTRAINT fk_products_branch FOREIGN KEY (branch_id) REFERENCES branches (id)
);
