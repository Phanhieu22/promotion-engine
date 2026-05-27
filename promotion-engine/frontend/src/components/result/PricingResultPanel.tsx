import type { OrderCalculateResponse } from '../../types';
import { DiscountBreakdown } from './DiscountBreakdown';
import { ErrorMessage } from '../ui/ErrorMessage';
import { LoadingSpinner } from '../ui/LoadingSpinner';

interface PricingResultPanelProps {
  result: OrderCalculateResponse | null;
  isLoading: boolean;
  error: string | null;
}

export function PricingResultPanel({ result, isLoading, error }: PricingResultPanelProps) {
  return (
    <div className="rounded-3xl border border-slate-200 bg-white p-6 shadow-sm">
      <div className="mb-6">
        <p className="text-xs font-semibold uppercase tracking-[0.2em] text-slate-400">Result</p>
        <h2 className="text-2xl font-semibold text-slate-900">Pricing Summary</h2>
      </div>

      {isLoading && <LoadingSpinner />}
      {!isLoading && error && <ErrorMessage message={error} />}
      {!isLoading && !error && result && (
        <DiscountBreakdown
          discounts={result.appliedDiscounts}
          subtotal={result.subtotal}
          totalDiscount={result.totalDiscount}
          finalPrice={result.finalPrice}
        />
      )}
      {!isLoading && !error && !result && (
        <p className="text-sm text-slate-500">Add items and calculate to see pricing details.</p>
      )}
    </div>
  );
}
