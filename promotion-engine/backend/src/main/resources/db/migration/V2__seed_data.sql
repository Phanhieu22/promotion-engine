INSERT INTO products (sku, name, price) VALUES
  ('A100', 'Product A', 100.00),
  ('B200', 'Product B', 50.00),
  ('C300', 'Product C', 75.00);

INSERT INTO promotions (name, description, type, config, priority) VALUES
  ('VIP Discount',       'Extra 5% off for VIP customers', 'VIP',          '{"rate":0.05}',                   1),
  ('10% Off',            '10% percentage discount',        'PERCENTAGE',   '{"rate":0.10}',                   2),
  ('Buy 2 Get 1 Free',   'Buy 2 items, get 1 free',        'BUY_X_GET_Y',  '{"buyQty":2,"getQty":1}',         3),
  ('Coupon',             'Flat discount via coupon code',  'COUPON',       '{}',                               4);

INSERT INTO coupons (code, discount_amount) VALUES
  ('SUMMER10', 10.00);
