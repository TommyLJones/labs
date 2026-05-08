SET search_path TO orders;

insert into orders(id, order_number, customer_name, customer_email, customer_phone, delivery_address, product_code, product_name, product_price, quantity, status, comments, created_at) values
    (1, '1728100e-c1b6-4aef-b1dc-9e8eca8d3e85', 'Linus Torvalds','linus@kernel.org', '9876543210', 'Helsinki, Finland', 1000, 'Apple AirPods Pro (2nd Gen)', 249.99, 1, 'NEW', null, CURRENT_TIMESTAMP),
    (2, '4d54c584-1229-4171-9039-a8b02991797b', 'Ada Lovelace','ada@analytical.com', '9811122233', 'London, UK', 1005, 'Lodge Cast Iron Skillet 12-inch', 29.95, 2, 'NEW', null, CURRENT_TIMESTAMP),
    (3, '4f93ae9c-8c2d-471a-aa6d-cee4b8234686', 'Grace Hopper','grace@navy.mil', '9811122244', 'Arlington, Virginia, USA', 1006, 'Sony WH-1000XM5', 398.00, 1, 'NEW', null, CURRENT_TIMESTAMP),
    (4, '99a5be57-5ce8-4f6b-bea8-84f3ff46055f', 'Guido van Rossum','guido@python.org', '9811122255', 'Amsterdam, Netherlands', 1014, 'Logitech MX Master 3S Mouse', 99.99, 3, 'NEW', null, CURRENT_TIMESTAMP),
    (5, '358b2c53-d44f-4353-88b1-541c231663af', 'Margaret Hamilton','margaret@nasa.gov', '9811122266', 'Cambridge, Massachusetts, USA', 1012, 'Amazon Echo Dot (5th Gen)', 49.99, 2, 'NEW', null, CURRENT_TIMESTAMP),
    (6, '6769ee3c-6944-431a-9156-a483fb204617', 'Bjarne Stroustrup','bjarne@cpp.org', '9811122277', 'Aarhus, Denmark', 1003, 'Samsung Galaxy Watch 6', 299.99, 1, 'NEW', null, CURRENT_TIMESTAMP)
;
