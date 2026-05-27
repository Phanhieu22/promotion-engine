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

export interface PromotionAdminDto extends PromotionDto {
  createdAt: string;
}

export interface CouponDto {
  code: string;
  discountAmount: number;
  isActive: boolean;
}

export interface AuthResponse {
  token: string;
  role: string;
  username: string;
}

export interface PromotionCreateRequest {
  name: string;
  description?: string;
  type: PromotionType;
  config: Record<string, unknown>;
  priority: number;
}

export interface PromotionUpdateRequest {
  name: string;
  description?: string;
  config: Record<string, unknown>;
  priority: number;
}

export interface PromotionTestRequest {
  type: PromotionType;
  config: Record<string, unknown>;
  customerType: CustomerType;
  items: OrderItemRequest[];
}

export interface PromotionTestResponse {
  subtotal: number;
  discount: number;
  finalPrice: number;
}
