CREATE OR REPLACE PROCEDURE app_create_customer(
    IN p_email VARCHAR,
    IN p_full_name VARCHAR,
    INOUT p_customer_id BIGINT
)
LANGUAGE plpgsql
AS $$
BEGIN
    INSERT INTO customers (email, full_name)
    VALUES (p_email, p_full_name)
    RETURNING customer_id INTO p_customer_id;
END;
$$;

CREATE OR REPLACE PROCEDURE app_get_customer(
    IN p_customer_id BIGINT,
    INOUT p_email VARCHAR,
    INOUT p_full_name VARCHAR
)
LANGUAGE plpgsql
AS $$
BEGIN
    SELECT email, full_name
    INTO p_email, p_full_name
    FROM customers
    WHERE customer_id = p_customer_id;
END;
$$;

CREATE OR REPLACE PROCEDURE app_update_customer(
    IN p_customer_id BIGINT,
    IN p_email VARCHAR,
    IN p_full_name VARCHAR
)
LANGUAGE plpgsql
AS $$
BEGIN
    UPDATE customers
    SET email = p_email, full_name = p_full_name
    WHERE customer_id = p_customer_id;
    IF NOT FOUND THEN
        RAISE EXCEPTION 'Customer % does not exist', p_customer_id;
    END IF;
END;
$$;

CREATE OR REPLACE PROCEDURE app_delete_customer(IN p_customer_id BIGINT)
LANGUAGE plpgsql
AS $$
BEGIN
    DELETE FROM customers WHERE customer_id = p_customer_id;
    IF NOT FOUND THEN
        RAISE EXCEPTION 'Customer % does not exist', p_customer_id;
    END IF;
END;
$$;

CREATE OR REPLACE PROCEDURE app_create_product(
    IN p_sku VARCHAR,
    IN p_product_name VARCHAR,
    IN p_unit_price NUMERIC,
    INOUT p_product_id BIGINT
)
LANGUAGE plpgsql
AS $$
BEGIN
    INSERT INTO products (sku, product_name, unit_price)
    VALUES (p_sku, p_product_name, p_unit_price)
    RETURNING product_id INTO p_product_id;
END;
$$;

CREATE OR REPLACE PROCEDURE app_update_product(
    IN p_product_id BIGINT,
    IN p_product_name VARCHAR,
    IN p_unit_price NUMERIC,
    IN p_active BOOLEAN
)
LANGUAGE plpgsql
AS $$
BEGIN
    UPDATE products
    SET product_name = p_product_name, unit_price = p_unit_price, active = p_active
    WHERE product_id = p_product_id;
    IF NOT FOUND THEN
        RAISE EXCEPTION 'Product % does not exist', p_product_id;
    END IF;
END;
$$;

CREATE OR REPLACE PROCEDURE app_delete_product(IN p_product_id BIGINT)
LANGUAGE plpgsql
AS $$
BEGIN
    DELETE FROM products WHERE product_id = p_product_id;
    IF NOT FOUND THEN
        RAISE EXCEPTION 'Product % does not exist', p_product_id;
    END IF;
END;
$$;

CREATE OR REPLACE PROCEDURE app_create_order(
    IN p_customer_id BIGINT,
    INOUT p_order_id BIGINT
)
LANGUAGE plpgsql
AS $$
BEGIN
    INSERT INTO orders (customer_id) VALUES (p_customer_id)
    RETURNING order_id INTO p_order_id;
END;
$$;

CREATE OR REPLACE PROCEDURE app_add_order_item(
    IN p_order_id BIGINT,
    IN p_product_id BIGINT,
    IN p_quantity INTEGER
)
LANGUAGE plpgsql
AS $$
BEGIN
    INSERT INTO order_items (order_id, product_id, quantity)
    VALUES (p_order_id, p_product_id, p_quantity)
    ON CONFLICT (order_id, product_id)
    DO UPDATE SET quantity = order_items.quantity + EXCLUDED.quantity;
END;
$$;

CREATE OR REPLACE PROCEDURE app_customer_order_report(INOUT p_cursor REFCURSOR)
LANGUAGE plpgsql
AS $$
BEGIN
    OPEN p_cursor FOR
        SELECT c.customer_id, c.full_name, COUNT(DISTINCT o.order_id) AS order_count,
               COALESCE(SUM(i.quantity * p.unit_price), 0) AS total_spend
        FROM customers c
        LEFT JOIN orders o ON o.customer_id = c.customer_id
        LEFT JOIN order_items i ON i.order_id = o.order_id
        LEFT JOIN products p ON p.product_id = i.product_id
        GROUP BY c.customer_id, c.full_name
        ORDER BY total_spend DESC, c.customer_id;
END;
$$;

CREATE OR REPLACE PROCEDURE app_product_sales_report(INOUT p_cursor REFCURSOR)
LANGUAGE plpgsql
AS $$
BEGIN
    OPEN p_cursor FOR
        SELECT p.product_id, p.sku, p.product_name,
               COALESCE(SUM(i.quantity), 0) AS units_sold,
               COALESCE(SUM(i.quantity * p.unit_price), 0) AS revenue
        FROM products p
        LEFT JOIN order_items i ON i.product_id = p.product_id
        GROUP BY p.product_id, p.sku, p.product_name
        ORDER BY revenue DESC, p.product_id;
END;
$$;
