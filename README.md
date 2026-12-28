# Cart service

Spring Boot service that keeps a shopper's cart in Amazon ElastiCache for Redis. Authentication is IAM. The pod identity role `cart-service` calls `elasticache:Connect`, and the application signs a 15-minute token for the replication group. There is no Redis password in Secrets Manager or in Terraform state. External Secrets mounts the endpoint and the IAM user name.

Tests run with `shopsphere.redis.enabled=false` and an in-memory cart. The deployed chart sets `REDIS_ENABLED=true`.

## API

The gateway exposes `/api/cart` and rewrites it to these paths. Every call needs `X-User-Id`.

- `GET /api/v1/cart`
- `POST /api/v1/cart/items`
- `PUT /api/v1/cart/items/{productId}`
- `DELETE /api/v1/cart/items/{productId}`
- `DELETE /api/v1/cart`

## Run

```bash
mvn test
mvn spring-boot:run
```
