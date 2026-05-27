import { useEffect, useState } from 'react';
import { OrderBuilder } from '../components/order/OrderBuilder';
import { PricingResultPanel } from '../components/result/PricingResultPanel';
import { useCalculateOrder } from '../hooks/useCalculateOrder';
import type { OrderCalculateRequest } from '../types';

export default function OrderPage() {
  const { result, isLoading, error, calculate, reset } = useCalculateOrder();
  const [couponError, setCouponError] = useState<string | null>(null);

  useEffect(() => {
    if (error && error.toLowerCase().includes('coupon')) {
      setCouponError(error);
    } else {
      setCouponError(null);
    }
  }, [error]);

  const handleSubmit = async (data: OrderCalculateRequest) => {
    await calculate(data);
  };

  return (
    <div className="grid gap-8 lg:grid-cols-[1.1fr_0.9fr]">
      <OrderBuilder
        onSubmit={handleSubmit}
        onApplyCoupon={handleSubmit}
        isLoading={isLoading}
        couponError={couponError}
      />
      <PricingResultPanel result={result} isLoading={isLoading} error={error} />
      <button
        type="button"
        onClick={reset}
        className="lg:col-span-2 text-xs font-semibold uppercase tracking-wide text-slate-400 hover:text-slate-600"
      >
        Reset Result
      </button>
    </div>
  );
}
