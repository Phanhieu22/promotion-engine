import type { AppliedDiscountDto } from '../../types';

interface DiscountBreakdownProps {
  discounts: AppliedDiscountDto[];
  subtotal: number;
  totalDiscount: number;
  finalPrice: number;
}

export function DiscountBreakdown({ discounts, subtotal, totalDiscount, finalPrice }: DiscountBreakdownProps) {
  return (
    <div className="space-y-3 text-sm text-slate-700">
      <div className="flex items-center justify-between text-base font-semibold text-slate-900">
        <span>Subtotal</span>
        <span>${subtotal.toFixed(2)}</span>
      </div>
      <div className="h-px bg-slate-200" />
      {discounts.length === 0 && (
        <p className="text-sm text-slate-500">No promotions applied yet.</p>
      )}
      {discounts.map((discount, index) => (
        <div key={`${discount.promotionName}-${index}`} className="flex items-center justify-between">
          <span>{discount.promotionName}</span>
          <span className="text-rose-600">-${discount.amount.toFixed(2)}</span>
        </div>
      ))}
      <div className="h-px bg-slate-200" />
      <div className="flex items-center justify-between text-sm font-semibold text-slate-900">
        <span>Total Discount</span>
        <span className="text-rose-600">-${totalDiscount.toFixed(2)}</span>
      </div>
      <div className="flex items-center justify-between text-lg font-semibold text-slate-900">
        <span>Final Price</span>
        <span>${finalPrice.toFixed(2)}</span>
      </div>
    </div>
  );
}
