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

export interface CouponDto {
  code: string;
  discountAmount: number;
  isActive: boolean;
}
