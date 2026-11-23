-- Bookstore initial schema (PostgreSQL)
-- Matches JPA entities: UserEntity, BookEntity, CartItemEntity, OrderEntity, OrderItemEntity

CREATE TABLE users (
    id          UUID         NOT NULL,
    email       VARCHAR(255) NOT NULL,
    username    VARCHAR(255) NOT NULL,
    password    VARCHAR(72)  NOT NULL,
    created_by  VARCHAR(255) NOT NULL,
    created_at  TIMESTAMP    NOT NULL,
    updated_at  TIMESTAMP    NOT NULL,
    CONSTRAINT users_pkey PRIMARY KEY (id),
    CONSTRAINT users_email_key UNIQUE (email),
    CONSTRAINT users_username_key UNIQUE (username)
);

CREATE TABLE books (
    id          UUID           NOT NULL,
    title       VARCHAR(255)   NOT NULL,
    author      VARCHAR(255)   NOT NULL,
    isbn        VARCHAR(20)    NOT NULL,
    price       NUMERIC(10, 2) NOT NULL,
    stock       INTEGER        NOT NULL,
    description VARCHAR(2000),
    created_by  VARCHAR(255)   NOT NULL,
    created_at  TIMESTAMP      NOT NULL,
    updated_at  TIMESTAMP      NOT NULL,
    CONSTRAINT books_pkey PRIMARY KEY (id),
    CONSTRAINT books_isbn_key UNIQUE (isbn)
);

CREATE TABLE cart_items (
    id         UUID         NOT NULL,
    user_id    UUID         NOT NULL,
    book_id    UUID         NOT NULL,
    quantity   INTEGER      NOT NULL,
    created_by VARCHAR(255) NOT NULL,
    created_at TIMESTAMP    NOT NULL,
    updated_at TIMESTAMP    NOT NULL,
    CONSTRAINT cart_items_pkey PRIMARY KEY (id),
    CONSTRAINT cart_items_user_id_book_id_key UNIQUE (user_id, book_id),
    CONSTRAINT cart_items_user_id_fkey FOREIGN KEY (user_id)
        REFERENCES users (id),
    CONSTRAINT cart_items_book_id_fkey FOREIGN KEY (book_id)
        REFERENCES books (id)
);

CREATE INDEX cart_items_user_id_idx ON cart_items (user_id);
CREATE INDEX cart_items_book_id_idx ON cart_items (book_id);

CREATE TABLE orders (
    id          UUID           NOT NULL,
    user_id     UUID           NOT NULL,
    ordered_at  TIMESTAMP      NOT NULL,
    total_price NUMERIC(10, 2) NOT NULL,
    created_by  VARCHAR(255)   NOT NULL,
    created_at  TIMESTAMP      NOT NULL,
    updated_at  TIMESTAMP      NOT NULL,
    CONSTRAINT orders_pkey PRIMARY KEY (id),
    CONSTRAINT orders_user_id_fkey FOREIGN KEY (user_id)
        REFERENCES users (id)
);

CREATE INDEX orders_user_id_idx ON orders (user_id);

CREATE TABLE order_items (
    id         UUID           NOT NULL,
    order_id   UUID           NOT NULL,
    book_id    UUID           NOT NULL,
    quantity   INTEGER        NOT NULL,
    unit_price NUMERIC(10, 2) NOT NULL,
    created_by VARCHAR(255)   NOT NULL,
    created_at TIMESTAMP      NOT NULL,
    updated_at TIMESTAMP      NOT NULL,
    CONSTRAINT order_items_pkey PRIMARY KEY (id),
    CONSTRAINT order_items_order_id_fkey FOREIGN KEY (order_id)
        REFERENCES orders (id)
        ON DELETE CASCADE,
    CONSTRAINT order_items_book_id_fkey FOREIGN KEY (book_id)
        REFERENCES books (id)
);

CREATE INDEX order_items_order_id_idx ON order_items (order_id);
CREATE INDEX order_items_book_id_idx ON order_items (book_id);