# SPEC: Order Pricing & Promotion Engine
> Middle Fullstack Java Engineer — 8-Hour Coding Exercise

---

## Mục lục

1. [Tổng quan dự án](#1-tổng-quan-dự-án)
2. [Tech Stack](#2-tech-stack)
3. [Cấu trúc thư mục](#3-cấu-trúc-thư-mục)
4. [Database Schema](#4-database-schema)
5. [Backend — Domain Model](#5-backend--domain-model)
6. [Backend — Design Patterns](#6-backend--design-patterns)
7. [Backend — API Contract](#7-backend--api-contract)
8. [Backend — Business Logic](#8-backend--business-logic)
9. [Backend — Unit Tests](#9-backend--unit-tests)
10. [Frontend — Pages & Components](#10-frontend--pages--components)
11. [Frontend — State & API Integration](#11-frontend--state--api-integration)
12. [Frontend — Validation & UX](#12-frontend--validation--ux)
13. [Infrastructure & DevOps](#13-infrastructure--devops)
14. [README Requirements](#14-readme-requirements)
15. [Checklist hoàn thành](#15-checklist-hoàn-thành)
16. [Kế hoạch 8 tiếng](#16-kế-hoạch-8-tiếng)

---

## 1. Tổng quan dự án

### Mô tả
Xây dựng một **Order Pricing & Promotion Engine** — hệ thống tính giá đơn hàng sau khi áp dụng nhiều loại khuyến mãi, kèm UI cho phép người dùng tạo đơn, áp coupon và xem kết quả.

### Yêu cầu cốt lõi
- API phải phục vụ được cả **service-to-service** lẫn **UI** (stateless, structured JSON error)
- Áp dụng **Clean Architecture**, **SOLID principles**, ít nhất **2 design patterns**
- Có **unit tests** cho promotion engine
- Frontend **React + TypeScript**
- **README** rõ ràng, có hướng dẫn chạy

---

## 2. Tech Stack

### Backend
| Layer | Công nghệ |
|---|---|
| Language | Java 17 |
| Framework | Spring Boot 3.x |
| Build tool | Maven |
| ORM | Spring Data JPA + Hibernate |
| Database | PostgreSQL 15 |
| Migration | Flyway |
| Testing | JUnit 5 + Mockito |
| API docs | SpringDoc OpenAPI (Swagger UI) |
| Containerize | Docker + Docker Compose |

### Frontend
| Layer | Công nghệ |
|---|---|
| Language | TypeScript 5 |
| Framework | React 18 |
| Build tool | Vite |
| UI Library | Tailwind CSS + shadcn/ui |
| HTTP Client | Axios |
| State | React useState / useReducer |
| Form | React Hook Form + Zod |
| Routing | React Router v6 |

---

## 3. Cấu trúc thư mục

```
promotion-engine/
├── backend/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/example/promotion/
│   │   │   │   ├── PromotionApplication.java
│   │   │   │   ├── domain/                        # Entities, Value Objects
│   │   │   │   │   ├── Order.java
│   │   │   │   │   ├── OrderItem.java
│   │   │   │   │   ├── Product.java
│   │   │   │   │   ├── Promotion.java
│   │   │   │   │   ├── Coupon.java
│   │   │   │   │   └── enums/
│   │   │   │   │       ├── CustomerType.java
│   │   │   │   │       └── PromotionType.java
│   │   │   │   ├── dto/                           # Request/Response DTOs
│   │   │   │   │   ├── request/
│   │   │   │   │   │   ├── OrderCalculateRequest.java
│   │   │   │   │   │   └── OrderItemRequest.java
│   │   │   │   │   └── response/
│   │   │   │   │       ├── OrderCalculateResponse.java
│   │   │   │   │       ├── AppliedDiscountDto.java
│   │   │   │   │       └── PromotionDto.java
│   │   │   │   ├── repository/                    # JPA Repositories
│   │   │   │   │   ├── ProductRepository.java
│   │   │   │   │   ├── PromotionRepository.java
│   │   │   │   │   └── CouponRepository.java
│   │   │   │   ├── service/                       # Business Logic
│   │   │   │   │   ├── OrderCalculationService.java
│   │   │   │   │   ├── PromotionService.java
│   │   │   │   │   └── CouponService.java
│   │   │   │   ├── promotion/                     # Strategy + Chain
│   │   │   │   │   ├── PromotionStrategy.java     # interface
│   │   │   │   │   ├── PromotionContext.java       # context object
│   │   │   │   │   ├── PromotionChain.java         # chain runner
│   │   │   │   │   └── strategies/
│   │   │   │   │       ├── PercentageDiscountStrategy.java
│   │   │   │   │       ├── BuyXGetYStrategy.java
│   │   │   │   │       ├── VipDiscountStrategy.java
│   │   │   │   │       └── CouponDiscountStrategy.java
│   │   │   │   ├── controller/                    # REST Controllers
│   │   │   │   │   ├── OrderController.java
│   │   │   │   │   └── PromotionController.java
│   │   │   │   ├── exception/                     # Error handling
│   │   │   │   │   ├── GlobalExceptionHandler.java
│   │   │   │   │   ├── CouponNotFoundException.java
│   │   │   │   │   └── InvalidOrderException.java
│   │   │   │   └── config/
│   │   │   │       ├── PromotionConfig.java        # Bean wiring cho chain
│   │   │   │       └── OpenApiConfig.java
│   │   │   └── resources/
│   │   │       ├── application.yml
│   │   │       └── db/migration/
│   │   │           ├── V1__create_tables.sql
│   │   │           └── V2__seed_data.sql
│   │   └── test/
│   │       └── java/com/example/promotion/
│   │           ├── service/
│   │           │   └── OrderCalculationServiceTest.java
│   │           └── promotion/
│   │               ├── PercentageDiscountStrategyTest.java
│   │               ├── BuyXGetYStrategyTest.java
│   │               ├── VipDiscountStrategyTest.java
│   │               ├── CouponDiscountStrategyTest.java
│   │               └── PromotionChainTest.java
│   ├── pom.xml
│   └── Dockerfile
├── frontend/
│   ├── src/
│   │   ├── main.tsx
│   │   ├── App.tsx
│   │   ├── api/
│   │   │   └── client.ts                          # Axios instance + interceptors
│   │   ├── types/
│   │   │   └── index.ts                           # TypeScript interfaces
│   │   ├── pages/
│   │   │   ├── OrderPage.tsx                      # Trang tạo đơn hàng
│   │   │   └── PromotionsPage.tsx                 # Trang quản lý promotions
│   │   ├── components/
│   │   │   ├── order/
│   │   │   │   ├── OrderBuilder.tsx
│   │   │   │   ├── LineItemRow.tsx
│   │   │   │   └── CouponInput.tsx
│   │   │   ├── result/
│   │   │   │   ├── PricingResultPanel.tsx
│   │   │   │   └── DiscountBreakdown.tsx
│   │   │   ├── promotions/
│   │   │   │   ├── PromotionList.tsx
│   │   │   │   └── PromotionCard.tsx
│   │   │   └── ui/
│   │   │       ├── LoadingSpinner.tsx
│   │   │       └── ErrorMessage.tsx
│   │   └── hooks/
│   │       ├── useCalculateOrder.ts
│   │       └── usePromotions.ts
│   ├── index.html
│   ├── vite.config.ts
│   ├── tsconfig.json
│   ├── tailwind.config.ts
│   └── package.json
├── docker-compose.yml
└── README.md
```

---

## 4. Database Schema

### Bảng `products`
```sql
CREATE TABLE products (
    id          BIGSERIAL PRIMARY KEY,
    sku         VARCHAR(50)    NOT NULL UNIQUE,
    name        VARCHAR(255)   NOT NULL,
    price       NUMERIC(15,2)  NOT NULL CHECK (price >= 0),
    created_at  TIMESTAMP      NOT NULL DEFAULT now()
);
```

### Bảng `promotions`
```sql
CREATE TABLE promotions (
    id              BIGSERIAL PRIMARY KEY,
    name            VARCHAR(255)   NOT NULL,
    description     TEXT,
    type            VARCHAR(50)    NOT NULL,  -- PERCENTAGE | BUY_X_GET_Y | VIP | COUPON
    config          JSONB          NOT NULL,  -- flexible: {"rate":0.1} | {"buy":2,"get":1} ...
    priority        INT            NOT NULL DEFAULT 0,  -- thứ tự áp dụng trong chain
    is_active       BOOLEAN        NOT NULL DEFAULT true,
    created_at      TIMESTAMP      NOT NULL DEFAULT now()
);
```

**Ví dụ `config` JSON theo từng type:**
```json
// PERCENTAGE:   { "rate": 0.10 }
// BUY_X_GET_Y:  { "buyQty": 2, "getQty": 1, "applySku": null }  (null = item rẻ nhất)
// VIP:          { "rate": 0.05 }
// COUPON:       handled via bảng coupons
```

### Bảng `coupons`
```sql
CREATE TABLE coupons (
    id              BIGSERIAL PRIMARY KEY,
    code            VARCHAR(50)    NOT NULL UNIQUE,
    discount_amount NUMERIC(15,2)  NOT NULL CHECK (discount_amount >= 0),
    is_active       BOOLEAN        NOT NULL DEFAULT true,
    expires_at      TIMESTAMP,
    created_at      TIMESTAMP      NOT NULL DEFAULT now()
);
```

### Bảng `orders`
```sql
CREATE TABLE orders (
    id              BIGSERIAL PRIMARY KEY,
    customer_type   VARCHAR(20)    NOT NULL,  -- NORMAL | VIP
    coupon_code     VARCHAR(50),
    subtotal        NUMERIC(15,2)  NOT NULL,
    total_discount  NUMERIC(15,2)  NOT NULL DEFAULT 0,
    final_price     NUMERIC(15,2)  NOT NULL,
    created_at      TIMESTAMP      NOT NULL DEFAULT now()
);
```

### Bảng `order_items`
```sql
CREATE TABLE order_items (
    id          BIGSERIAL PRIMARY KEY,
    order_id    BIGINT         NOT NULL REFERENCES orders(id) ON DELETE CASCADE,
    sku         VARCHAR(50)    NOT NULL,
    price       NUMERIC(15,2)  NOT NULL,
    quantity    INT            NOT NULL CHECK (quantity > 0),
    line_total  NUMERIC(15,2)  NOT NULL
);
```

### Seed Data (V2__seed_data.sql)
```sql
-- Products
INSERT INTO products (sku, name, price) VALUES
  ('A100', 'Product A', 100.00),
  ('B200', 'Product B', 50.00),
  ('C300', 'Product C', 75.00);

-- Promotions
INSERT INTO promotions (name, description, type, config, priority) VALUES
  ('VIP Discount',       'Extra 5% off for VIP customers', 'VIP',          '{"rate":0.05}',                   1),
  ('10% Off',            '10% percentage discount',        'PERCENTAGE',   '{"rate":0.10}',                   2),
  ('Buy 2 Get 1 Free',   'Buy 2 items, get 1 free',        'BUY_X_GET_Y',  '{"buyQty":2,"getQty":1}',         3);

-- Coupons
INSERT INTO coupons (code, discount_amount) VALUES
  ('SUMMER10', 10.00);
```

---

## 5. Backend — Domain Model

### Enums
```java
// CustomerType.java
public enum CustomerType { NORMAL, VIP }

// PromotionType.java
public enum PromotionType { PERCENTAGE, BUY_X_GET_Y, VIP, COUPON }
```

### Entity: Promotion
```java
@Entity @Table(name = "promotions")
public class Promotion {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private String description;
    @Enumerated(EnumType.STRING)
    private PromotionType type;
    @Column(columnDefinition = "jsonb")
    private String config;       // lưu JSON string, parse khi cần
    private int priority;
    private boolean isActive;
}
```

### Entity: Coupon
```java
@Entity @Table(name = "coupons")
public class Coupon {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String code;
    private BigDecimal discountAmount;
    private boolean isActive;
    private LocalDateTime expiresAt;
}
```

### DTOs

**Request:**
```java
// OrderCalculateRequest.java
public record OrderCalculateRequest(
    @NotNull CustomerType customerType,
    @NotEmpty @Valid List<OrderItemRequest> items,
    String couponCode    // nullable
) {}

// OrderItemRequest.java
public record OrderItemRequest(
    @NotBlank String sku,
    @Positive BigDecimal price,
    @Positive @Min(1) int quantity
) {}
```

**Response:**
```java
// OrderCalculateResponse.java
public record OrderCalculateResponse(
    BigDecimal subtotal,
    List<AppliedDiscountDto> appliedDiscounts,
    BigDecimal totalDiscount,
    BigDecimal finalPrice
) {}

// AppliedDiscountDto.java
public record AppliedDiscountDto(
    String promotionName,
    String description,
    BigDecimal amount
) {}
```

---

## 6. Backend — Design Patterns

### Pattern 1: Strategy Pattern

**Interface `PromotionStrategy`:**
```java
public interface PromotionStrategy {
    /**
     * Tính toán discount từ strategy này.
     * @param context chứa toàn bộ thông tin đơn hàng và trạng thái hiện tại
     * @return AppliedDiscountDto nếu strategy áp dụng được, hoặc Optional.empty()
     */
    Optional<AppliedDiscountDto> apply(PromotionContext context);

    PromotionType getSupportedType();
}
```

**`PromotionContext` — đối tượng truyền qua chain:**
```java
public class PromotionContext {
    private final CustomerType customerType;
    private final List<OrderItemRequest> items;
    private final String couponCode;
    private BigDecimal currentTotal;           // cập nhật sau mỗi bước
    private final List<AppliedDiscountDto> appliedDiscounts = new ArrayList<>();

    // Getter + helper methods
    public BigDecimal getSubtotal() { ... }    // tính từ items ban đầu
    public void applyDiscount(AppliedDiscountDto dto) { ... }
}
```

**4 Strategy implementations:**

| Class | Logic |
|---|---|
| `PercentageDiscountStrategy` | Lấy `rate` từ `config`, nhân với `currentTotal` |
| `BuyXGetYStrategy` | Mỗi nhóm `buyQty` item → item rẻ nhất trong nhóm free |
| `VipDiscountStrategy` | Chỉ áp dụng nếu `customerType == VIP`, giảm theo `rate` |
| `CouponDiscountStrategy` | Lookup `couponCode` trong DB, áp `discountAmount` cố định |

---

### Pattern 2: Chain of Responsibility

**`PromotionChain`** — chạy tuần tự các strategies theo `priority`:
```java
@Component
public class PromotionChain {
    private final List<PromotionStrategy> strategies;  // sorted by priority

    public PromotionChain(List<Promotion> activePromotions,
                          Map<PromotionType, PromotionStrategy> strategyMap) {
        this.strategies = activePromotions.stream()
            .sorted(Comparator.comparingInt(Promotion::getPriority))
            .map(p -> strategyMap.get(p.getType()))
            .filter(Objects::nonNull)
            .toList();
    }

    public List<AppliedDiscountDto> execute(PromotionContext context) {
        for (PromotionStrategy strategy : strategies) {
            strategy.apply(context).ifPresent(context::applyDiscount);
        }
        return context.getAppliedDiscounts();
    }
}
```

**Thứ tự xử lý (theo `priority` trong DB):**
1. VIP Discount (priority=1)
2. Percentage Discount (priority=2)
3. Buy X Get Y (priority=3)
4. Coupon (priority=4, luôn cuối)

> **Quyết định thiết kế:** Coupon áp dụng sau cùng, trên `currentTotal` đã giảm để tránh stacking quá nhiều. Document rõ trong README.

---

### SOLID trong codebase

| Principle | Biểu hiện |
|---|---|
| **S** — Single Responsibility | `OrderCalculationService` chỉ orchestrate; mỗi Strategy chỉ tính 1 loại discount |
| **O** — Open/Closed | Thêm promotion mới = thêm 1 class `implements PromotionStrategy` + seed DB, không sửa chain |
| **L** — Liskov Substitution | Mọi Strategy đều thay thế được nhau trong chain |
| **I** — Interface Segregation | `PromotionStrategy` interface nhỏ gọn, không ép implement method thừa |
| **D** — Dependency Inversion | Controller → Service → Chain → Strategy (tất cả inject qua interface) |

---

## 7. Backend — API Contract

### `POST /api/orders/calculate`

**Request:**
```json
{
  "customerType": "VIP",
  "items": [
    { "sku": "A100", "price": 100, "quantity": 2 },
    { "sku": "B200", "price": 50,  "quantity": 1 }
  ],
  "couponCode": "SUMMER10"
}
```

**Response 200:**
```json
{
  "subtotal": 250.00,
  "appliedDiscounts": [
    { "promotionName": "VIP Discount",      "description": "5% off for VIP", "amount": 12.50 },
    { "promotionName": "10% Off",           "description": "10% discount",   "amount": 23.75 },
    { "promotionName": "SUMMER10 Coupon",   "description": "Flat $10 off",   "amount": 10.00 }
  ],
  "totalDiscount": 46.25,
  "finalPrice": 203.75
}
```

**Response 400 (validation fail):**
```json
{
  "status": 400,
  "error": "Bad Request",
  "message": "items[0].quantity must be greater than 0",
  "timestamp": "2024-01-15T10:30:00Z"
}
```

**Response 404 (coupon not found):**
```json
{
  "status": 404,
  "error": "Not Found",
  "message": "Coupon 'INVALID' not found or expired",
  "timestamp": "2024-01-15T10:30:00Z"
}
```

---

### `GET /api/promotions`

**Response 200:**
```json
[
  {
    "id": 1,
    "name": "VIP Discount",
    "description": "Extra 5% off for VIP customers",
    "type": "VIP",
    "config": { "rate": 0.05 },
    "priority": 1,
    "isActive": true
  }
]
```

---

### `GET /api/promotions/{id}`

**Response 200:** single PromotionDto

**Response 404:**
```json
{ "status": 404, "error": "Not Found", "message": "Promotion 1 not found" }
```

---

### `GET /api/coupons`
*(optional — cho frontend dropdown)*

**Response 200:**
```json
[
  { "code": "SUMMER10", "discountAmount": 10.00, "isActive": true }
]
```

---

### Error Response Format (tất cả endpoints)
```java
// GlobalExceptionHandler dùng @RestControllerAdvice
public record ErrorResponse(
    int status,
    String error,
    String message,
    Instant timestamp
) {}
```

---

## 8. Backend — Business Logic

### `OrderCalculationService`

```
1. Validate request (Bean Validation)
2. Tính subtotal = Σ (item.price × item.quantity)
3. Load active promotions từ DB, sort by priority
4. Build PromotionContext với subtotal ban đầu
5. Chạy PromotionChain.execute(context)
6. Trả về OrderCalculateResponse
```

> **Lưu ý:** Endpoint `/calculate` là **stateless** — không lưu vào bảng `orders`. Bảng `orders` có thể dùng cho feature mở rộng sau.

### Buy X Get Y — Logic chi tiết
```
- Gộp tất cả items (expand theo quantity)
- Sort giá tăng dần
- Cứ mỗi nhóm (buyQty + getQty) items → item đầu tiên (rẻ nhất) = free
- Số lượng item free = floor(totalItems / (buyQty + getQty)) × getQty
- Discount = Σ giá của các item free
```

### Precision
- Tất cả tính toán dùng `BigDecimal` với `RoundingMode.HALF_UP`, scale 2.
- Không dùng `double` hay `float`.

---

## 9. Backend — Unit Tests

### Các test class cần viết

#### `PercentageDiscountStrategyTest`
- ✅ Áp 10% trên subtotal 250 → discount = 25
- ✅ Subtotal = 0 → discount = 0
- ✅ Rate config đúng từ DB

#### `VipDiscountStrategyTest`
- ✅ CustomerType = VIP → áp dụng
- ✅ CustomerType = NORMAL → trả `Optional.empty()`
- ✅ Tính đúng 5% trên `currentTotal`

#### `BuyXGetYStrategyTest`
- ✅ 2 items qty=1 → 1 free (item rẻ hơn)
- ✅ 3 items qty=1 → 1 free
- ✅ 1 item → không áp dụng
- ✅ Multiple SKU mix, tính đúng item free

#### `CouponDiscountStrategyTest`
- ✅ Coupon hợp lệ → giảm đúng amount
- ✅ Coupon không tồn tại → throw `CouponNotFoundException`
- ✅ Coupon đã hết hạn → throw exception
- ✅ `couponCode = null` → `Optional.empty()`

#### `PromotionChainTest`
- ✅ Chain rỗng → không giảm gì
- ✅ VIP + Percentage chain → đúng thứ tự, đúng tổng
- ✅ Full chain (4 strategies) với đầu vào từ đề bài → `totalDiscount` đúng

#### `OrderCalculationServiceTest`
- ✅ Input hợp lệ, full chain → response đúng
- ✅ Invalid item (quantity ≤ 0) → `ConstraintViolationException`
- ✅ Coupon không hợp lệ → propagate exception

---

## 10. Frontend — Pages & Components

### Routing (React Router v6)
```
/           → OrderPage      (tạo đơn hàng)
/promotions → PromotionsPage (xem promotions)
```

---

### Page: `OrderPage`

**Layout:**
```
┌─────────────────────────────────────────────────────────┐
│  [Nav: Order Builder | Promotions]                      │
├─────────────────────────────────┬───────────────────────┤
│  ORDER BUILDER (left panel)     │  PRICING RESULT       │
│                                 │  (right panel)        │
│  Customer Type: [NORMAL ▼]      │                       │
│                                 │  Subtotal:    $250.00 │
│  Items:                         │  ─────────────────    │
│  ┌────────────────────────────┐ │  VIP Discount: -$12.50│
│  │ SKU    Price   Qty  [Del]  │ │  10% Off:      -$23.75│
│  │ A100   100     2    [×]    │ │  SUMMER10:     -$10.00│
│  │ B200   50      1    [×]    │ │  ─────────────────    │
│  └────────────────────────────┘ │  Total disc:  -$46.25 │
│  [+ Add Item]                   │  Final Price: $203.75 │
│                                 │                       │
│  Coupon: [__________] [Apply]   │                       │
│                                 │                       │
│  [Calculate Price] (disabled)   │                       │
└─────────────────────────────────┴───────────────────────┘
```

---

### Component: `OrderBuilder`

Props: `onSubmit: (data: OrderFormData) => void`, `isLoading: boolean`

State:
- `customerType: 'NORMAL' | 'VIP'`
- `items: LineItem[]` (mảng động)
- `couponCode: string`

Hành vi:
- **Add Item:** thêm row mới với sku/price/quantity rỗng
- **Remove Item:** xóa row, không cho xóa nếu chỉ còn 1 item
- **Submit:** gọi `onSubmit`, button disabled khi `isLoading = true`

---

### Component: `LineItemRow`

Props: `index: number`, `onRemove: () => void`, `register: UseFormRegister`, `errors`

Fields:
- `sku` — text input, required, tối đa 50 ký tự
- `price` — number input, `min=0.01`, `step=0.01`
- `quantity` — number input, `min=1`, integer only
- `[×]` button — xóa row

---

### Component: `CouponInput`

Props: `onApply: (code: string) => void`

State: `inputValue: string`

Hành vi:
- Nhập code → bấm "Apply" hoặc Enter
- Không validate phía client (để server kiểm tra)
- Nếu server trả 404 → hiện lỗi inline: `"Coupon 'XYZ' not found"`

---

### Component: `PricingResultPanel`

Props: `result: OrderCalculateResponse | null`, `isLoading: boolean`, `error: string | null`

States render:
- `isLoading = true` → hiện `<LoadingSpinner />`
- `error != null` → hiện `<ErrorMessage message={error} />`
- `result != null` → hiện bảng breakdown + final price
- Initial (null, false, null) → hiện placeholder text

---

### Component: `DiscountBreakdown`

Props: `discounts: AppliedDiscountDto[]`, `subtotal: number`, `totalDiscount: number`, `finalPrice: number`

Render danh sách discounts theo format:
```
Subtotal:          $250.00
─────────────────────────
VIP Discount        -$12.50
10% Off             -$23.75
SUMMER10 Coupon     -$10.00
─────────────────────────
Total Discount:    -$46.25
Final Price:       $203.75
```

---

### Page: `PromotionsPage`

Gọi `GET /api/promotions` khi mount.

Hiển thị grid của `PromotionCard`:

**`PromotionCard` props:** `promotion: PromotionDto`

Hiển thị:
- Badge cho `type` (màu khác nhau: VIP=vàng, PERCENTAGE=xanh, BUY_X_GET_Y=cam, COUPON=tím)
- Tên promotion
- Mô tả
- Config dạng human-readable: `"10% off total"`, `"Buy 2, Get 1 Free"`, v.v.
- Badge `Active` / `Inactive`

---

## 11. Frontend — State & API Integration

### TypeScript Interfaces (`src/types/index.ts`)
```typescript
export type CustomerType = 'NORMAL' | 'VIP';
export type PromotionType = 'PERCENTAGE' | 'BUY_X_GET_Y' | 'VIP' | 'COUPON';

export interface OrderItemRequest {
  sku: string;
  price: number;
  quantity: number;
}

export interface OrderCalculateRequest {
  customerType: CustomerType;
  items: OrderItemRequest[];
  couponCode?: string;
}

export interface AppliedDiscountDto {
  promotionName: string;
  description: string;
  amount: number;
}

export interface OrderCalculateResponse {
  subtotal: number;
  appliedDiscounts: AppliedDiscountDto[];
  totalDiscount: number;
  finalPrice: number;
}

export interface PromotionDto {
  id: number;
  name: string;
  description: string;
  type: PromotionType;
  config: Record<string, unknown>;
  priority: number;
  isActive: boolean;
}
```

### Axios Client (`src/api/client.ts`)
```typescript
const apiClient = axios.create({
  baseURL: import.meta.env.VITE_API_URL ?? 'http://localhost:8080/api',
  headers: { 'Content-Type': 'application/json' },
});

// Response interceptor: chuẩn hóa error message từ server
apiClient.interceptors.response.use(
  (res) => res,
  (err) => {
    const message = err.response?.data?.message ?? 'Unexpected error';
    return Promise.reject(new Error(message));
  }
);
```

### Custom Hook: `useCalculateOrder`
```typescript
export function useCalculateOrder() {
  const [result, setResult] = useState<OrderCalculateResponse | null>(null);
  const [isLoading, setIsLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const calculate = async (request: OrderCalculateRequest) => {
    setIsLoading(true);
    setError(null);
    try {
      const { data } = await apiClient.post<OrderCalculateResponse>('/orders/calculate', request);
      setResult(data);
    } catch (e) {
      setError((e as Error).message);
    } finally {
      setIsLoading(false);
    }
  };

  return { result, isLoading, error, calculate };
}
```

### Custom Hook: `usePromotions`
```typescript
export function usePromotions() {
  const [promotions, setPromotions] = useState<PromotionDto[]>([]);
  const [isLoading, setIsLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    setIsLoading(true);
    apiClient.get<PromotionDto[]>('/promotions')
      .then(({ data }) => setPromotions(data))
      .catch((e) => setError((e as Error).message))
      .finally(() => setIsLoading(false));
  }, []);

  return { promotions, isLoading, error };
}
```

---

## 12. Frontend — Validation & UX

### Form Validation (Zod schema)
```typescript
const lineItemSchema = z.object({
  sku:      z.string().min(1, 'SKU required').max(50),
  price:    z.number({ invalid_type_error: 'Must be a number' }).positive('Price > 0'),
  quantity: z.number({ invalid_type_error: 'Must be a number' }).int().min(1, 'Quantity ≥ 1'),
});

const orderFormSchema = z.object({
  customerType: z.enum(['NORMAL', 'VIP']),
  items:        z.array(lineItemSchema).min(1, 'Add at least 1 item'),
  couponCode:   z.string().optional(),
});
```

### UX Rules
- [ ] Submit button disabled khi `isLoading = true`
- [ ] Submit button disabled khi form có validation errors
- [ ] Loading spinner hiển thị trong `PricingResultPanel` khi đang gọi API
- [ ] Error message hiển thị rõ ràng với màu đỏ
- [ ] Coupon error hiển thị inline dưới input field
- [ ] Không thể xóa item cuối cùng (minimum 1 item)
- [ ] Price và quantity chỉ nhận số dương
- [ ] Responsive: layout 2 cột trên desktop (≥768px), 1 cột trên mobile

### Responsive Breakpoints
```
Mobile (<768px):  OrderBuilder full width, PricingResult bên dưới
Tablet (≥768px):  2 cột: 60% OrderBuilder | 40% PricingResult
Desktop (≥1024px): 2 cột: 55% | 45%
```

---

## 13. Infrastructure & DevOps

### `docker-compose.yml`
```yaml
version: '3.9'
services:
  postgres:
    image: postgres:15-alpine
    environment:
      POSTGRES_DB: promotion_db
      POSTGRES_USER: app
      POSTGRES_PASSWORD: secret
    ports:
      - "5432:5432"
    volumes:
      - postgres_data:/var/lib/postgresql/data

  backend:
    build: ./backend
    ports:
      - "8080:8080"
    environment:
      SPRING_DATASOURCE_URL: jdbc:postgresql://postgres:5432/promotion_db
      SPRING_DATASOURCE_USERNAME: app
      SPRING_DATASOURCE_PASSWORD: secret
    depends_on:
      - postgres

  frontend:
    build: ./frontend
    ports:
      - "3000:80"
    environment:
      VITE_API_URL: http://backend:8080/api
    depends_on:
      - backend

volumes:
  postgres_data:
```

### `backend/Dockerfile`
```dockerfile
FROM eclipse-temurin:17-jdk-alpine AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN ./mvnw package -DskipTests

FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
```

### `frontend/Dockerfile`
```dockerfile
FROM node:20-alpine AS build
WORKDIR /app
COPY package*.json .
RUN npm ci
COPY . .
RUN npm run build

FROM nginx:alpine
COPY --from=build /app/dist /usr/share/nginx/html
COPY nginx.conf /etc/nginx/conf.d/default.conf
EXPOSE 80
```

### `application.yml`
```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/promotion_db
    username: app
    password: secret
  jpa:
    hibernate:
      ddl-auto: validate
    show-sql: false
  flyway:
    enabled: true
    locations: classpath:db/migration

server:
  port: 8080

springdoc:
  api-docs:
    path: /api-docs
  swagger-ui:
    path: /swagger-ui.html
```

---

## 14. README Requirements

README phải bao gồm:

```markdown
# Order Pricing & Promotion Engine

## Overview
[Mô tả ngắn dự án, 3-4 dòng]

## Tech Stack
[Bảng backend/frontend tech]

## Architecture Decision
[Giải thích Strategy + Chain pattern, thứ tự áp promotion]

## Getting Started

### Prerequisites
- Java 17
- Node.js 20
- Docker & Docker Compose

### Run with Docker (recommended)
docker-compose up --build

### Run locally

#### Backend
cd backend
./mvnw spring-boot:run

#### Frontend
cd frontend
npm install
npm run dev

## API Documentation
- Swagger UI: http://localhost:8080/swagger-ui.html

## Access Points
- Frontend: http://localhost:3000
- Backend API: http://localhost:8080/api
- Swagger UI: http://localhost:8080/swagger-ui.html

## Promotion Rules & Order
1. VIP Discount (priority 1) — 5% off currentTotal if VIP
2. Percentage Discount (priority 2) — 10% off currentTotal
3. Buy 2 Get 1 Free (priority 3) — cheapest item free per group
4. Coupon (priority 4) — flat discount on currentTotal

## Running Tests
cd backend
./mvnw test

## Design Patterns Used
- **Strategy Pattern**: Each promotion type is a separate strategy implementation
- **Chain of Responsibility**: Promotions run sequentially through a configurable pipeline
```

---

## 15. Checklist hoàn thành

### Backend
- [ ] Spring Boot project khởi tạo với đúng dependencies
- [ ] Flyway migrations: V1 tạo tables, V2 seed data
- [ ] `Promotion`, `Coupon` entities mapping đúng
- [ ] `PromotionStrategy` interface + 4 implementations
- [ ] `PromotionContext` object
- [ ] `PromotionChain` chạy đúng thứ tự theo priority
- [ ] `OrderCalculationService` orchestrate đúng flow
- [ ] `POST /api/orders/calculate` hoạt động
- [ ] `GET /api/promotions` hoạt động
- [ ] `GET /api/promotions/{id}` hoạt động
- [ ] `GlobalExceptionHandler` trả structured JSON
- [ ] Bean Validation trên DTO
- [ ] BigDecimal cho mọi phép tính tiền tệ
- [ ] Swagger UI accessible
- [ ] Unit tests: ≥ 15 test cases pass

### Frontend
- [ ] Vite + React + TypeScript setup
- [ ] React Router cấu hình 2 routes
- [ ] TypeScript interfaces đầy đủ
- [ ] Axios client với error interceptor
- [ ] `useCalculateOrder` hook
- [ ] `usePromotions` hook
- [ ] `OrderBuilder` component với dynamic items
- [ ] `LineItemRow` component
- [ ] `CouponInput` với inline error
- [ ] `PricingResultPanel` với 3 states (loading/error/result)
- [ ] `DiscountBreakdown` hiển thị đúng
- [ ] `PromotionsPage` với `PromotionCard` grid
- [ ] Zod validation schema
- [ ] Submit button disabled khi loading/invalid
- [ ] Responsive layout (mobile + tablet + desktop)
- [ ] Loading spinner component
- [ ] Error message component

### DevOps
- [ ] `docker-compose.yml` chạy toàn bộ stack
- [ ] Backend Dockerfile build thành công
- [ ] Frontend Dockerfile build thành công
- [ ] `.env.example` file

### Documentation
- [ ] README hoàn chỉnh với hướng dẫn chạy
- [ ] Architecture decision được ghi lại
- [ ] API endpoint documented (hoặc qua Swagger)

---

## 16. Kế hoạch 8 tiếng

| Thời gian | Mục tiêu | Tasks |
|---|---|---|
| **0:00 – 1:00** | **Project Setup** | Khởi tạo Spring Boot + React project; Flyway migrations V1 + V2; docker-compose chạy được PostgreSQL |
| **1:00 – 2:30** | **Domain + Strategies** | Entities, DTOs, Repository; `PromotionStrategy` interface + 4 implementations; `PromotionContext` |
| **2:30 – 3:30** | **Chain + Service** | `PromotionChain`; `OrderCalculationService`; `GlobalExceptionHandler` |
| **3:30 – 4:00** | **Controllers + Swagger** | `OrderController`, `PromotionController`; Swagger config; smoke test với curl |
| **4:00 – 5:00** | **Unit Tests** | 15+ test cases cho strategies + chain + service |
| **5:00 – 6:30** | **Frontend Core** | Axios client; TypeScript interfaces; `useCalculateOrder` hook; `OrderBuilder` + `LineItemRow` + `CouponInput`; `PricingResultPanel` |
| **6:30 – 7:30** | **Frontend Polish** | `PromotionsPage` + `PromotionCard`; Zod validation; responsive layout; loading/error states |
| **7:30 – 8:00** | **Docker + README** | Dockerfiles; docker-compose full stack test; README hoàn thiện; final review |

---

*Spec này đủ để implement từng bước không cần đọc lại đề gốc.*
