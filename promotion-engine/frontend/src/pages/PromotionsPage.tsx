import { PromotionCard } from '../components/promotions/PromotionCard';
import { usePromotions } from '../hooks/usePromotions';
import { ErrorMessage } from '../components/ui/ErrorMessage';
import { LoadingSpinner } from '../components/ui/LoadingSpinner';

export default function PromotionsPage() {
  const { promotions, isLoading, error } = usePromotions();

  return (
    <section className="space-y-6">
      <div>
        <p className="text-xs font-semibold uppercase tracking-[0.2em] text-slate-400">Catalog</p>
        <h2 className="text-2xl font-semibold text-slate-900">Promotions</h2>
      </div>

      {isLoading && <LoadingSpinner />}
      {!isLoading && error && <ErrorMessage message={error} />}

      {!isLoading && !error && (
        <div className="grid gap-5 md:grid-cols-2">
          {promotions.map((promotion) => (
            <PromotionCard key={promotion.id} promotion={promotion} />
          ))}
        </div>
      )}
    </section>
  );
}
