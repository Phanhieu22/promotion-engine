# Middle Fullstack Java Engineer Coding Exercise (8-Hour)

## Goal

Choose ONE of the following 3 real business problems and implement a working fullstack service.

Your solution should demonstrate (but not limited):

- Clean architecture
- SOLID principles
- At least 2 design patterns
- Database modeling
- Unit tests
- Frontend implementation
- Clear README

> **Fullstack Note — Dual Input Sources**
>
> In a real system, the same API endpoint can receive requests from two different sources:
>
> - **System / service-to-service** — another backend service or automated job calls the API directly (e.g. an order service triggers a notification, a scheduler triggers a reservation cleanup).
> - **UI / user-facing** — the frontend you build calls the same API in response to a user action.
>
> Your API design should work correctly for both callers. This means: do not rely on session state or browser-only headers for correctness, keep the contract clean and stateless, and ensure error responses are machine-readable (structured JSON) so both a UI and a downstream service can handle failures gracefully.

## Challenge 1 - Order Pricing & Promotion Engine

### Real Business Context

An e-commerce platform must calculate the final order price after applying multiple promotion rules.

This is a common backend challenge in retail and logistics systems.

### Functional Requirements

Build a service that calculates the final order price.

Build a simple UI that allows users to create an order, apply promotions, and view the pricing result.

### Example Input

POST /orders/calculate

```json
{
  "customerType": "VIP",
  "items": [
    { "sku": "A100", "price": 100, "quantity": 2 },
    { "sku": "B200", "price": 50, "quantity": 1 }
  ],
  "couponCode": "SUMMER10"
}
```

### Example Promotions

Promotion rules may include:

Percentage Discount

10% off order total

Buy X Get Y

Buy 2 get 1 free

VIP Customer Discount

VIP customers get 5% extra discount

Coupon Code

SUMMER10 = 10$ discount

### Output

```json
{
  "subtotal": 250,
  "discount": 35,
  "finalPrice": 215
}
```

### Database Tables

Example schema:

- products
- orders
- order_items
- promotions
- coupons

### Suggested Design Patterns

Candidates should naturally use patterns like:

Strategy Pattern

Different promotion rules.

Chain of Responsibility

Promotion pipeline.

### SOLID Expectations

- Open/Closed Principle for new promotions
- Single Responsibility for services
- Dependency Injection

### Frontend Requirements (Challenge 1)

Build a React UI (TypeScript preferred) that includes:

**Order Builder**
- Add / remove line items dynamically (SKU, price, quantity)
- Select customer type (NORMAL / VIP) via dropdown or toggle
- Input field for coupon code with inline apply button

**Pricing Result Panel**
- Display subtotal, applied discounts breakdown (which promotions fired and their amounts), and final price
- Show a loading indicator while the API call is in-flight
- Show a clear error message if the calculation fails

**Promotion & Coupon Management**
- A separate page/tab listing all configured promotions
- Ability to view details of each promotion rule

**UX Expectations**
- Form validation (e.g. price and quantity must be positive numbers)
- Disabled submit button while request is pending
- Responsive layout that works on desktop and tablet
