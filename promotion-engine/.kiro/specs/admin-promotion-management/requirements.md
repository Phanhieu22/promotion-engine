# Requirements Document

## Introduction

The Admin Panel - Promotion Management feature provides administrators with a comprehensive web interface to manage promotions and coupons dynamically in the existing Order Pricing & Promotion Engine. This feature enables administrators to create, update, activate/deactivate, and delete promotion rules and coupons without requiring code changes or database migrations. Additionally, it provides analytics on promotion usage and a testing capability to validate promotion configurations before activation.

## Glossary

- **Admin_Panel**: The web-based user interface accessible only to users with ADMIN role
- **Promotion_Engine**: The existing backend system that calculates order prices using Strategy and Chain of Responsibility patterns
- **Promotion_Entity**: A database record representing a promotion rule with type, configuration, priority, and activation status
- **Coupon_Entity**: A database record representing a coupon code with discount amount, expiration date, and activation status
- **Admin_User**: A user with ADMIN role who can manage promotions and coupons
- **Customer_User**: A user with CUSTOMER role who can only use the order calculation endpoint
- **Promotion_Config**: A JSON object containing type-specific configuration for a promotion (e.g., discount rate, buy/get quantities)
- **Audit_Log**: A database record tracking who created or modified a promotion or coupon and when
- **Analytics_Dashboard**: A UI component displaying statistics on promotion usage and effectiveness
- **Test_Mode**: A feature allowing administrators to simulate promotion application without persisting results

## Requirements

### Requirement 1: Admin Authentication and Authorization

**User Story:** As a system administrator, I want role-based access control, so that only authorized users can manage promotions and coupons.

#### Acceptance Criteria

1. THE Authentication_Service SHALL support two user roles: ADMIN and CUSTOMER
2. WHEN an unauthenticated user attempts to access admin endpoints, THE API_Gateway SHALL return HTTP 401 Unauthorized
3. WHEN a CUSTOMER user attempts to access admin endpoints, THE API_Gateway SHALL return HTTP 403 Forbidden
4. WHEN an ADMIN user authenticates successfully, THE Authentication_Service SHALL issue a JWT token containing the ADMIN role
5. THE Admin_Panel SHALL display admin management features only when the authenticated user has ADMIN role

### Requirement 2: Create Promotion

**User Story:** As an admin, I want to create new promotions through the UI, so that I can launch marketing campaigns without code changes.

#### Acceptance Criteria

1. WHEN an ADMIN user submits a valid promotion creation form, THE Promotion_Service SHALL persist the new Promotion_Entity to the database
2. THE Promotion_Form SHALL require name, description, type, configuration JSON, and priority fields
3. THE Promotion_Service SHALL validate that the configuration JSON matches the schema for the selected promotion type
4. WHEN a promotion is created, THE Promotion_Entity SHALL have is_active set to false by default
5. WHEN a promotion is created, THE Audit_Service SHALL record the admin username, action type CREATE, and timestamp
6. IF the configuration JSON is invalid for the promotion type, THEN THE Promotion_Service SHALL return HTTP 400 with a descriptive error message

### Requirement 3: Read Promotions

**User Story:** As an admin, I want to view all promotions with filtering and sorting, so that I can manage existing campaigns effectively.

#### Acceptance Criteria

1. WHEN an ADMIN user requests the promotions list, THE Promotion_Service SHALL return all Promotion_Entity records with pagination support
2. THE Admin_Panel SHALL display promotions in a table showing name, type, priority, activation status, and action buttons
3. WHERE the admin applies a filter by promotion type, THE Promotion_Service SHALL return only promotions matching that type
4. WHERE the admin applies a filter by activation status, THE Promotion_Service SHALL return only active or inactive promotions accordingly
5. THE Admin_Panel SHALL support sorting by priority, creation date, and name

### Requirement 4: Update Promotion

**User Story:** As an admin, I want to edit existing promotions, so that I can adjust campaign parameters without creating new promotions.

#### Acceptance Criteria

1. WHEN an ADMIN user submits valid updates to a promotion, THE Promotion_Service SHALL update the Promotion_Entity in the database
2. THE Promotion_Service SHALL allow updating name, description, configuration JSON, and priority fields
3. THE Promotion_Service SHALL validate that the updated configuration JSON matches the schema for the promotion type
4. WHEN a promotion is updated, THE Audit_Service SHALL record the admin username, action type UPDATE, changed fields, and timestamp
5. IF the promotion ID does not exist, THEN THE Promotion_Service SHALL return HTTP 404 Not Found
6. THE Promotion_Service SHALL not allow changing the promotion type after creation

### Requirement 5: Delete Promotion

**User Story:** As an admin, I want to delete promotions that are no longer needed, so that I can keep the system clean and organized.

#### Acceptance Criteria

1. WHEN an ADMIN user requests deletion of a promotion, THE Promotion_Service SHALL remove the Promotion_Entity from the database
2. WHEN a promotion is deleted, THE Audit_Service SHALL record the admin username, action type DELETE, and timestamp
3. IF the promotion ID does not exist, THEN THE Promotion_Service SHALL return HTTP 404 Not Found
4. THE Admin_Panel SHALL display a confirmation dialog before deleting a promotion
5. THE Promotion_Service SHALL perform soft delete by setting a deleted_at timestamp rather than hard delete

### Requirement 6: Activate and Deactivate Promotions

**User Story:** As an admin, I want to temporarily disable promotions without deleting them, so that I can pause campaigns and reactivate them later.

#### Acceptance Criteria

1. WHEN an ADMIN user activates a promotion, THE Promotion_Service SHALL set is_active to true for that Promotion_Entity
2. WHEN an ADMIN user deactivates a promotion, THE Promotion_Service SHALL set is_active to false for that Promotion_Entity
3. WHEN a promotion activation status changes, THE Audit_Service SHALL record the admin username, action type ACTIVATE or DEACTIVATE, and timestamp
4. WHILE a promotion is inactive, THE Promotion_Engine SHALL exclude it from the promotion chain during order calculation
5. THE Admin_Panel SHALL display a toggle switch for activation status on each promotion row

### Requirement 7: Manage Promotion Priority

**User Story:** As an admin, I want to configure the order in which promotions are applied, so that I can control discount stacking behavior.

#### Acceptance Criteria

1. WHEN an ADMIN user updates a promotion priority, THE Promotion_Service SHALL update the priority field in the Promotion_Entity
2. THE Promotion_Engine SHALL apply promotions in ascending order of priority during order calculation
3. THE Admin_Panel SHALL allow drag-and-drop reordering of promotions to adjust priority values
4. WHEN promotion priority changes, THE Audit_Service SHALL record the admin username, old priority, new priority, and timestamp
5. THE Promotion_Service SHALL ensure priority values are positive integers

### Requirement 8: Create Coupon

**User Story:** As an admin, I want to create coupon codes, so that I can distribute discount codes to customers for marketing campaigns.

#### Acceptance Criteria

1. WHEN an ADMIN user submits a valid coupon creation form, THE Coupon_Service SHALL persist the new Coupon_Entity to the database
2. THE Coupon_Form SHALL require code, discount amount, and optional expiration date fields
3. THE Coupon_Service SHALL validate that the coupon code is unique
4. WHEN a coupon is created, THE Coupon_Entity SHALL have is_active set to true by default
5. WHEN a coupon is created, THE Audit_Service SHALL record the admin username, action type CREATE, and timestamp
6. IF the coupon code already exists, THEN THE Coupon_Service SHALL return HTTP 409 Conflict

### Requirement 9: Bulk Create Coupons

**User Story:** As an admin, I want to generate multiple coupon codes in bulk, so that I can efficiently create codes for large marketing campaigns.

#### Acceptance Criteria

1. WHEN an ADMIN user requests bulk coupon creation with quantity N, THE Coupon_Service SHALL generate N unique coupon codes
2. THE Coupon_Service SHALL use a configurable prefix and random alphanumeric suffix for generated codes
3. THE Bulk_Coupon_Form SHALL require quantity, discount amount, optional expiration date, and optional prefix fields
4. THE Coupon_Service SHALL validate that quantity is between 1 and 1000
5. WHEN bulk coupons are created, THE Audit_Service SHALL record the admin username, action type BULK_CREATE, quantity, and timestamp
6. THE Admin_Panel SHALL display a progress indicator during bulk creation

### Requirement 10: Update Coupon

**User Story:** As an admin, I want to edit existing coupons, so that I can adjust discount amounts or expiration dates.

#### Acceptance Criteria

1. WHEN an ADMIN user submits valid updates to a coupon, THE Coupon_Service SHALL update the Coupon_Entity in the database
2. THE Coupon_Service SHALL allow updating discount amount, expiration date, and activation status fields
3. WHEN a coupon is updated, THE Audit_Service SHALL record the admin username, action type UPDATE, changed fields, and timestamp
4. IF the coupon ID does not exist, THEN THE Coupon_Service SHALL return HTTP 404 Not Found
5. THE Coupon_Service SHALL not allow changing the coupon code after creation

### Requirement 11: Deactivate Coupon

**User Story:** As an admin, I want to deactivate coupons without deleting them, so that I can prevent further use while preserving historical data.

#### Acceptance Criteria

1. WHEN an ADMIN user deactivates a coupon, THE Coupon_Service SHALL set is_active to false for that Coupon_Entity
2. WHEN a coupon is deactivated, THE Audit_Service SHALL record the admin username, action type DEACTIVATE, and timestamp
3. WHILE a coupon is inactive, THE Promotion_Engine SHALL reject it during order calculation with error message indicating the coupon is inactive
4. THE Admin_Panel SHALL display activation status for each coupon with a toggle control

### Requirement 12: Coupon Expiration Handling

**User Story:** As an admin, I want coupons to automatically expire after a set date, so that time-limited promotions are enforced without manual intervention.

#### Acceptance Criteria

1. WHEN a coupon has an expiration date in the past, THE Promotion_Engine SHALL reject it during order calculation with error message indicating the coupon has expired
2. THE Coupon_Service SHALL check expiration date before applying coupon discount
3. THE Admin_Panel SHALL display expired coupons with a visual indicator
4. WHERE a coupon has no expiration date, THE Promotion_Engine SHALL treat it as never expiring

### Requirement 13: Promotion Analytics Dashboard

**User Story:** As an admin, I want to see which promotions are being used most frequently, so that I can optimize marketing strategies and budget allocation.

#### Acceptance Criteria

1. THE Analytics_Service SHALL track each time a promotion is applied to an order calculation
2. THE Analytics_Dashboard SHALL display promotion usage count for each promotion over a selected time period
3. THE Analytics_Dashboard SHALL display total discount amount provided by each promotion over a selected time period
4. THE Analytics_Dashboard SHALL support filtering by date range with presets for last 7 days, last 30 days, and custom range
5. THE Analytics_Dashboard SHALL display a chart showing promotion usage trends over time
6. THE Analytics_Service SHALL calculate average discount per order for each promotion

### Requirement 14: Coupon Analytics

**User Story:** As an admin, I want to see coupon usage statistics, so that I can measure the effectiveness of coupon campaigns.

#### Acceptance Criteria

1. THE Analytics_Service SHALL track each time a coupon is successfully applied to an order calculation
2. THE Analytics_Dashboard SHALL display usage count for each coupon
3. THE Analytics_Dashboard SHALL display total discount amount provided by each coupon
4. THE Analytics_Dashboard SHALL show the number of unused coupons
5. THE Analytics_Dashboard SHALL calculate redemption rate as percentage of used versus total coupons created

### Requirement 15: Test Promotion Configuration

**User Story:** As an admin, I want to test a promotion configuration before activating it, so that I can verify it works correctly without affecting live orders.

#### Acceptance Criteria

1. WHEN an ADMIN user submits a test request with promotion configuration and sample order data, THE Test_Service SHALL simulate promotion application without persisting results
2. THE Test_Service SHALL return the calculated discount amount and final price for the test order
3. THE Test_Form SHALL accept promotion type, configuration JSON, and sample order items as input
4. THE Test_Service SHALL use the same promotion strategies as the live Promotion_Engine
5. IF the configuration JSON is invalid, THEN THE Test_Service SHALL return HTTP 400 with validation errors
6. THE Admin_Panel SHALL display test results showing subtotal, applied discount, and final price

### Requirement 16: Promotion Configuration Validation

**User Story:** As an admin, I want the system to validate promotion configurations, so that I cannot create invalid promotions that would cause runtime errors.

#### Acceptance Criteria

1. WHEN a promotion configuration is submitted, THE Validation_Service SHALL verify the JSON structure matches the schema for the promotion type
2. FOR PERCENTAGE promotion type, THE Validation_Service SHALL verify the rate field is present and is a number between 0 and 1
3. FOR BUY_X_GET_Y promotion type, THE Validation_Service SHALL verify buyQty and getQty fields are present and are positive integers
4. FOR VIP promotion type, THE Validation_Service SHALL verify the rate field is present and is a number between 0 and 1
5. IF validation fails, THEN THE Validation_Service SHALL return HTTP 400 with specific error messages for each invalid field
6. THE Admin_Panel SHALL display inline validation errors on the configuration form

### Requirement 17: Audit Log Viewing

**User Story:** As an admin, I want to view a history of who created or modified promotions and coupons, so that I can track changes for compliance and troubleshooting.

#### Acceptance Criteria

1. WHEN an ADMIN user requests the audit log, THE Audit_Service SHALL return all audit records with pagination support
2. THE Audit_Log_View SHALL display timestamp, admin username, action type, entity type, entity ID, and changed fields for each record
3. THE Audit_Log_View SHALL support filtering by date range, admin username, action type, and entity type
4. THE Audit_Service SHALL store audit records in a separate audit_logs table
5. THE Audit_Service SHALL capture before and after values for UPDATE actions

### Requirement 18: Backward Compatibility with Order Calculation Endpoint

**User Story:** As a system integrator, I want the existing order calculation endpoint to continue working unchanged, so that existing clients are not disrupted.

#### Acceptance Criteria

1. THE Promotion_Engine SHALL continue to support the existing POST /api/orders/calculate endpoint with the same request and response format
2. THE Promotion_Engine SHALL load active promotions from the database dynamically for each order calculation
3. THE Promotion_Engine SHALL apply promotions in priority order as configured by admins
4. THE Promotion_Engine SHALL handle cases where no active promotions exist without errors
5. THE Promotion_Engine SHALL maintain the same performance characteristics as the original implementation

### Requirement 19: Admin Panel Responsive Design

**User Story:** As an admin, I want the admin panel to work on desktop and tablet devices, so that I can manage promotions from different devices.

#### Acceptance Criteria

1. THE Admin_Panel SHALL display a responsive layout that adapts to screen widths from 768px to 1920px
2. WHEN viewed on tablet devices (768px to 1024px), THE Admin_Panel SHALL display tables with horizontal scrolling if needed
3. WHEN viewed on desktop devices (greater than 1024px), THE Admin_Panel SHALL display full tables without scrolling
4. THE Admin_Panel SHALL use Tailwind CSS responsive utilities for layout adaptation
5. THE Admin_Panel SHALL maintain usability and readability at all supported screen sizes

### Requirement 20: Form Validation and Error Handling

**User Story:** As an admin, I want clear validation messages when I make mistakes in forms, so that I can quickly correct errors and complete my tasks.

#### Acceptance Criteria

1. WHEN an admin submits a form with invalid data, THE Admin_Panel SHALL display inline error messages next to each invalid field
2. THE Admin_Panel SHALL disable submit buttons while a request is in progress
3. WHEN a server error occurs, THE Admin_Panel SHALL display a user-friendly error message with the error details
4. THE Admin_Panel SHALL use Zod schema validation for client-side validation before submitting to the server
5. THE Admin_Panel SHALL highlight invalid fields with red borders and error text
6. THE Admin_Panel SHALL prevent form submission when validation errors exist

### Requirement 21: Promotion Configuration JSON Editor

**User Story:** As an admin, I want a JSON editor with syntax highlighting for promotion configurations, so that I can easily edit complex configurations without errors.

#### Acceptance Criteria

1. THE Promotion_Form SHALL provide a JSON editor component for the configuration field
2. THE JSON_Editor SHALL provide syntax highlighting for JSON
3. THE JSON_Editor SHALL validate JSON syntax in real-time and display parsing errors
4. THE JSON_Editor SHALL provide auto-formatting with proper indentation
5. WHERE the promotion type is selected, THE Admin_Panel SHALL display a configuration template for that type

### Requirement 22: Real-time Promotion Preview

**User Story:** As an admin, I want to see a preview of how a promotion will be applied to sample orders, so that I can verify the configuration before saving.

#### Acceptance Criteria

1. WHEN an admin enters promotion configuration in the form, THE Admin_Panel SHALL provide a preview section with sample order inputs
2. THE Preview_Component SHALL allow entering sample order items with SKU, price, and quantity
3. WHEN the admin clicks preview, THE Preview_Component SHALL call the test endpoint and display the calculated discount
4. THE Preview_Component SHALL display subtotal, discount amount, and final price
5. THE Preview_Component SHALL update in real-time as the configuration changes

### Requirement 23: Database Migration for Admin Features

**User Story:** As a developer, I want database migrations for admin features, so that the schema changes are versioned and reproducible.

#### Acceptance Criteria

1. THE Migration_Script SHALL create a users table with id, username, password_hash, role, and timestamps
2. THE Migration_Script SHALL create an audit_logs table with id, admin_username, action_type, entity_type, entity_id, old_value, new_value, and timestamp
3. THE Migration_Script SHALL add a deleted_at column to the promotions table for soft delete support
4. THE Migration_Script SHALL create indexes on audit_logs for timestamp, admin_username, and entity_type
5. THE Migration_Script SHALL seed a default admin user with username admin and a secure hashed password

### Requirement 24: API Rate Limiting for Admin Endpoints

**User Story:** As a system administrator, I want rate limiting on admin endpoints, so that the system is protected from abuse and accidental overload.

#### Acceptance Criteria

1. THE API_Gateway SHALL enforce a rate limit of 100 requests per minute per admin user for all admin endpoints
2. WHEN the rate limit is exceeded, THE API_Gateway SHALL return HTTP 429 Too Many Requests
3. THE API_Gateway SHALL include rate limit headers in responses showing remaining requests and reset time
4. THE Rate_Limiter SHALL use a sliding window algorithm for accurate rate limiting
5. THE Rate_Limiter SHALL store rate limit state in Redis for distributed deployment support
