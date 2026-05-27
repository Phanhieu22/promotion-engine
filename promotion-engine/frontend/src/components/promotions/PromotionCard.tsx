import type { PromotionDto } from '../../types';

interface PromotionCardProps {
  promotion: PromotionDto;
}

const badgeMap: Record<string, string> = {
  VIP: 'bg-amber-100 text-amber-700',
  PERCENTAGE: 'bg-emerald-100 text-emerald-700',
  BUY_X_GET_Y: 'bg-orange-100 text-orange-700',
  COUPON: 'bg-sky-100 text-sky-700',
};

function formatConfig(promotion: PromotionDto) {
  const rate = promotion.config['rate'];
  if (promotion.type === 'PERCENTAGE' && typeof rate === 'number') {
    return `${Math.round(rate * 100)}% off total`;
  }
  if (promotion.type === 'VIP' && typeof rate === 'number') {
    return `${Math.round(rate * 100)}% off for VIP`;
  }
  if (promotion.type === 'BUY_X_GET_Y') {
    const buyQty = promotion.config['buyQty'] as number | undefined;
    const getQty = promotion.config['getQty'] as number | undefined;
    if (buyQty && getQty) {
      return `Buy ${buyQty}, get ${getQty} free`;
    }
  }
  if (promotion.type === 'COUPON') {
    return 'Flat discount via coupon code';
  }
  return 'Custom configuration';
}

export function PromotionCard({ promotion }: PromotionCardProps) {
  return (
    <div className="rounded-3xl border border-slate-200 bg-white p-6 shadow-sm">
      <div className="flex items-start justify-between gap-3">
        <span className={`rounded-full px-3 py-1 text-xs font-semibold ${badgeMap[promotion.type]}`}>
          {promotion.type}
        </span>
        <span className={`text-xs font-semibold ${promotion.isActive ? 'text-emerald-600' : 'text-slate-400'}`}>
          {promotion.isActive ? 'Active' : 'Inactive'}
        </span>
      </div>
      <h3 className="mt-4 text-lg font-semibold text-slate-900">{promotion.name}</h3>
      <p className="mt-2 text-sm text-slate-600">{promotion.description}</p>
      <div className="mt-4 text-sm font-semibold text-slate-800">{formatConfig(promotion)}</div>
      <div className="mt-2 text-xs text-slate-400">Priority: {promotion.priority}</div>
    </div>
  );
}
