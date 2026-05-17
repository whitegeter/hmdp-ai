# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Build & Run Commands

```bash
# Build and run the application (port 8081)
mvn spring-boot:run

# Run all tests
mvn test

# Run a single test class
mvn test -Dtest=NormalTest

# Run a single test method
mvn test -Dtest=NormalTest#testBitMap
```

**Prerequisites:** MySQL on `localhost:3306` (database: `hmdp`, user: `root`, password: `1234`) and Redis on `localhost:6379`

## Tech Stack

- **Java 8**, **Spring Boot 2.3.12**, **Maven**
- **MyBatis-Plus 3.4.3** — ORM with `ServiceImpl`/`BaseMapper` pattern; entity aliases scan `com.hmdp.entity`
- **Redis** — Lettuce client (connection pooling) + Redisson 3.13.6 for distributed locks
- **MySQL 5.x** — `mysql-connector-java 5.1.47`
- **Hutool 5.7.17** — general-purpose utility library
- **Lombok** — boilerplate reduction (excluded from final JAR)

## Architecture Overview

Standard layered Spring Boot architecture under `com.hmdp`:

```
controller  →  service (interface + impl)  →  mapper (MyBatis-Plus BaseMapper)
```

**Service implementations extend MyBatis-Plus `ServiceImpl<Mapper, Entity>`** — this provides `query()`, `update()`, `save()`, `remove()`, `getById()`, etc., directly on the service class without a separate DAO layer. Controllers inject services via `@Resource`.

## Authentication & Session

Two interceptors registered in `MvcConfig` (config/MvcConfig.java:19-33), executing in this order:

1. **`RefreshTokenInterceptor`** (order 0, all paths): Extracts `authorization` header token → looks up user hash from Redis (`login:token:{token}`) → stores `UserDTO` in ThreadLocal via `UserHolder` → refreshes token TTL. On completion, removes user from ThreadLocal.
2. **`LoginInterceptor`** (order 1, excludes public paths): Checks if `UserHolder.getUser()` is null → returns 401 if not logged in.

**Public paths** (no login required): `/shop/**`, `/voucher/**`, `/shop-type/**`, `/upload/**`, `/blog/hot`, `/user/code`, `/user/login`.

Always use `UserHolder.getUser()` to get the current logged-in user in service code.

## Caching Patterns

`CacheClient` (utils/CacheClient.java) provides three caching strategies, all using `StringRedisTemplate`:

- **`queryWithPassThrough`** — Solves cache penetration: writes empty string with short TTL (`CACHE_NULL_TTL = 2 min`) for missing keys, preventing repeated DB hits for non-existent data.
- **`queryWithMutex`** — Solves cache breakdown: uses Redis `SETNX` to create a mutex lock; only one thread rebuilds cache after expiry, others sleep and retry.
- **`queryWithLogicalExpire`** — Alternative breakdown solution: data stored as `RedisData` wrapper (data + logical expireTime); on expiry returns stale data immediately while submitting an async rebuild task via thread pool.

Currently active for shop queries in `ShopServiceImpl.queryById()`.

## Flash Sale / Seckill Flow

The seckill system uses Redis as the primary coordination layer:

1. **`seckill.lua`** (resources/seckill.lua) — Atomic Lua script executed in Redis:
   - Checks stock (`seckill:stock:{voucherId}`)
   - Checks duplicate order (`seckill:order:{voucherId}` Set via SISMEMBER)
   - Decrements stock, adds user to order set, publishes to `stream.orders` Stream

2. **`VoucherOrderHandler`** — Single-threaded background executor started at `@PostConstruct`:
   - Reads from `stream.orders` via Redis Stream consumer group (`g1`, `c1`)
   - Creates order in MySQL with Redisson distributed lock (`lock:order:{userId}`) for one-order-per-user guarantee
   - On failure, processes pending-list messages

3. **`RedisIdWorker`** — Generates distributed order IDs: `(current_epoch_seconds - base_timestamp) << 32 | redis_increment("icr:order:{date}")`

Redis keys used in seckill: `seckill:stock:{voucherId}`, `seckill:order:{voucherId}`, `stream.orders`.

## Key Redis Key Patterns

Defined in `RedisConstants` (utils/RedisConstants.java):
- `login:code:{phone}` — SMS verification code, TTL 2 min
- `login:token:{token}` — User session hash, TTL 36000 min
- `cache:shop:{id}` — Shop cache, TTL 30 min
- `lock:shop:{id}` — Cache rebuild mutex
- `seckill:stock:{voucherId}` — Flash sale stock counter
- `blog:liked:{blogId}` — ZSet of userIds who liked a blog (score = timestamp)
- `feed:{userId}` — ZSet feed timeline (blogId, score = publish time)
- `follows:{userId}` — Set of followed user IDs
- `shop:geo:{typeId}` — GEO coordinates for nearby shop search
- `sign:{userId}:{yyyyMM}` — BitMap for daily sign-in

## Database

Schema is in `src/main/resources/db/hmdp.sql`. Tables: `tb_shop`, `tb_shop_type`, `tb_blog`, `tb_blog_comments`, `tb_user`, `tb_user_info`, `tb_follow`, `tb_voucher`, `tb_seckill_voucher`, `tb_voucher_order`.

## Key Dependencies & Their Roles

- **Lettuce** — Connection pooling configured in `application.yaml`; explicit version overrides in pom.xml due to Spring Boot starter exclusions
- **Redisson** — Distributed lock (`RLock`) used in seckill order creation; configured in `RedissonConfig` (config/RedissonConfig.java)
- **MyBatis-Plus** — `ServiceImpl` chaining: `query().eq("field", val).page(new Page<>(current, size))`, `update().setSql("stock = stock - 1").eq("id", id).gt("stock", 0).update()`
