import type { FieldErrors, UseFormRegister } from 'react-hook-form';
import type { OrderFormData } from './OrderBuilder';

interface LineItemRowProps {
  index: number;
  onRemove: () => void;
  canRemove: boolean;
  register: UseFormRegister<OrderFormData>;
  errors: FieldErrors<OrderFormData>;
}

export function LineItemRow({ index, onRemove, canRemove, register, errors }: LineItemRowProps) {
  const skuError = errors.items?.[index]?.sku?.message;
  const priceError = errors.items?.[index]?.price?.message;
  const quantityError = errors.items?.[index]?.quantity?.message;

  return (
    <div className="grid gap-3 rounded-2xl border border-slate-200 bg-white p-4 shadow-sm md:grid-cols-[1.6fr_1fr_1fr_auto]">
      <label className="flex flex-col text-xs font-semibold uppercase tracking-wide text-slate-500">
        SKU
        <input
          className="mt-2 rounded-lg border border-slate-200 px-3 py-2 text-sm text-slate-900 focus:border-slate-500 focus:outline-none"
          placeholder="A100"
          {...register(`items.${index}.sku`)}
        />
        {skuError && <span className="mt-1 text-xs text-rose-600">{skuError}</span>}
      </label>

      <label className="flex flex-col text-xs font-semibold uppercase tracking-wide text-slate-500">
        Price
        <input
          type="number"
          step="0.01"
          min="0.01"
          className="mt-2 rounded-lg border border-slate-200 px-3 py-2 text-sm text-slate-900 focus:border-slate-500 focus:outline-none"
          placeholder="100"
          {...register(`items.${index}.price`, { valueAsNumber: true })}
        />
        {priceError && <span className="mt-1 text-xs text-rose-600">{priceError}</span>}
      </label>

      <label className="flex flex-col text-xs font-semibold uppercase tracking-wide text-slate-500">
        Qty
        <input
          type="number"
          min="1"
          className="mt-2 rounded-lg border border-slate-200 px-3 py-2 text-sm text-slate-900 focus:border-slate-500 focus:outline-none"
          placeholder="1"
          {...register(`items.${index}.quantity`, { valueAsNumber: true })}
        />
        {quantityError && <span className="mt-1 text-xs text-rose-600">{quantityError}</span>}
      </label>

      <div className="flex items-start justify-end md:justify-center">
        <button
          type="button"
          onClick={onRemove}
          disabled={!canRemove}
          className="rounded-full border border-slate-200 px-3 py-2 text-xs font-semibold uppercase tracking-wide text-slate-500 transition hover:border-slate-400 hover:text-slate-800 disabled:cursor-not-allowed disabled:opacity-40"
        >
          Remove
        </button>
      </div>
    </div>
  );
}
