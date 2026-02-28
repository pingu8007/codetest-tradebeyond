# Coding test for TradeBeyond

Requirement: Please use **Spring Boot** to create API server with following API

## Entities

Reference entity relation diagram

```plantuml
@startchen
entity User {
  user_id <<key>>
  username
}
entity ProductCategory {
  category_id <<key>>
  category_name
  tax_rate
}
entity Product {
  product_id <<key>>
  product_category_id
  unit_price
}
entity Order {
  order_id <<key>>
  user_id
  product_id
  order_amount
}

relationship USER_PUT_ORDER {
}
USER_PUT_ORDER -1- User
USER_PUT_ORDER -N- Order

relationship ORDER_OF_PRODUCT {
}
ORDER_OF_PRODUCT -1- Product
ORDER_OF_PRODUCT -N- Order

relationship PRODUCT_OF_CATEGORY {
}
PRODUCT_OF_CATEGORY -1- ProductCategory
PRODUCT_OF_CATEGORY -N- Product
@endchen
```

- The `Users` entity is renamed to `User` to match with naming convenson.
- The `UserID` field is renamed to `user_id` to match with naming convenson.
- The `ProductCategory` was on the N-side, it's swapped to match the `product_category_id` field.

## Base API design

1. `GET /api/product/{product_id}` Get Product by Id
2. `POST /api/order` Create Order
3. `PATCH /api/order/{order_id}` Patch Order by order_id
4. `DELETE /api/order/{order_id}` Delete Order by order_id
5. `DELETE /api/user/{userId}` Delete Users (Cascade delete Orders)
6. `GET /api/order/{userId}` Get Order by User

**Remarks:** Need to calculate totalCost for each Order's by following: `order_amount * unit_price * (1+tax_rate)`

```json
// UserDTO
{
  "userId": <integer>, // key
  "username": <string>
}
// ProductCategoryDTO
{
  "categoryId": <integer>, // key
  "categoryName": <string>,
  "taxRate": <string> // map to BigDecimal
}
// ProductDTO
{
  "productId": <integer>, // key
  "productCategoryId": <integer>,
  "unitPrice": <string> // map to BigDecimal
}
// OrderDTO
{
  "orderId": <integer>, // key
  "userId": <integer>,
  "productId": <integer>,
  "orderAmount": <string>, // map to BigDecimal
  "totalCost": <string> // read only, map to BigDecimal, calculated on the fly
}
// OrderCreateDTO
{
  "userId": <integer>,
  "productId": <integer>,
  "orderAmount": <string> // map to BigDecimal
}
```

```sql
INSERT INTO store_user (user_id, username) VALUES (101, 'GUEST_1');
INSERT INTO store_user (user_id, username) VALUES (102, 'GUEST_2');
INSERT INTO store_category (category_id, category_name, tax_rate) VALUES (401, 'cat_1', '0.00');
INSERT INTO store_category (category_id, category_name, tax_rate) VALUES (402, 'cat_2', '0.12');
INSERT INTO store_category (category_id, category_name, tax_rate) VALUES (403, 'cat_3', '0.07');
INSERT INTO store_product (product_id, category_id, unit_price) VALUES (301, 401, '3190.0');
INSERT INTO store_product (product_id, category_id, unit_price) VALUES (302, 401, '299.8');
INSERT INTO store_product (product_id, category_id, unit_price) VALUES (303, 402, '531.0');
INSERT INTO store_product (product_id, category_id, unit_price) VALUES (304, 403, '304.8');
INSERT INTO store_product (product_id, category_id, unit_price) VALUES (305, 403, '26.8');
INSERT INTO store_order (order_id, user_id, product_id, order_amount) VALUES (201, 101, 301, '3');
INSERT INTO store_order (order_id, user_id, product_id, order_amount) VALUES (202, 101, 303, '7');
INSERT INTO store_order (order_id, user_id, product_id, order_amount) VALUES (203, 101, 304, '5');
INSERT INTO store_order (order_id, user_id, product_id, order_amount) VALUES (204, 101, 305, '19');
INSERT INTO store_order (order_id, user_id, product_id, order_amount) VALUES (205, 102, 301, '1');
INSERT INTO store_order (order_id, user_id, product_id, order_amount) VALUES (206, 102, 302, '2');
```
