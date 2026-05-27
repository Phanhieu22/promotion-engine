import { zodResolver } from '@hookform/resolvers/zod';
import { useFieldArray, useForm } from 'react-hook-form';
import { z } from 'zod';
import type { OrderCalculateRequest } from '../../types';
import { CouponInput } from './CouponInput';
import { LineItemRow } from './LineItemRow';

const lineItemSchema = z.object({
  sku: z.string().min(1, 'SKU required').max(50),
  price: z.number({ invalid_type_error: 'Must be a number' }).positive('Price > 0'),
  quantity: z.number({ invalid_type_error: 'Must be a number' }).int().min(1, 'Quantity >= 1'),
});

const orderFormSchema = z.object({
  customerType: z.enum(['NORMAL', 'VIP']),
  items: z.array(lineItemSchema).min(1, 'Add at least 1 item'),
  couponCode: z.string().optional(),
});

export type OrderFormData = z.infer<typeof orderFormSchema>;

interface OrderBuilderProps {
  onSubmit: (data: OrderCalculateRequest) => void;
  onApplyCoupon: (data: OrderCalculateRequest) => void;
  isLoading: boolean;
  couponError?: string | null;
}

export function OrderBuilder({ onSubmit, onApplyCoupon, isLoading, couponError }: OrderBuilderProps) {
  const {
    register,
    control,
    handleSubmit,
    watch,
    setValue,
    getValues,
    formState: { errors, isValid },
  } = useForm<OrderFormData>({
    resolver: zodResolver(orderFormSchema),
    mode: 'onChange',
    defaultValues: {
      customerType: 'NORMAL',
      items: [{ sku: '', price: 0, quantity: 1 }],
      couponCode: '',
    },
  });

  const { fields, append, remove } = useFieldArray({ control, name: 'items' });
  const couponCode = watch('couponCode') ?? '';
  const applyCoupon = () => {
    const data = getValues();
    onApplyCoupon({ ...data, couponCode: data.couponCode || undefined });
  };

  return (
    <form
      className="space-y-6"
      onSubmit={handleSubmit((data) => onSubmit({ ...data, couponCode: data.couponCode || undefined }))}
    >
      <section className="rounded-3xl border border-slate-200 bg-white p-6 shadow-sm">
        <div className="flex flex-col gap-4 sm:flex-row sm:items-center sm:justify-between">
          <div>
            <p className="text-xs font-semibold uppercase tracking-[0.2em] text-slate-400">Customer</p>
            <h2 className="text-2xl font-semibold text-slate-900">Order Builder</h2>
          </div>
          <select
            className="rounded-lg border border-slate-200 px-3 py-2 text-sm text-slate-900 focus:border-slate-500 focus:outline-none"
            {...register('customerType')}
          >
            <option value="NORMAL">Normal</option>
            <option value="VIP">VIP</option>
          </select>
        </div>
      </section>

      <section className="space-y-4">
        {fields.map((field, index) => (
          <LineItemRow
            key={field.id}
            index={index}
            onRemove={() => remove(index)}
            canRemove={fields.length > 1}
            register={register}
            errors={errors}
          />
        ))}

        <button
          type="button"
          onClick={() => append({ sku: '', price: 0, quantity: 1 })}
          className="rounded-lg border border-dashed border-slate-300 px-4 py-2 text-xs font-semibold uppercase tracking-wide text-slate-500 transition hover:border-slate-400 hover:text-slate-800"
        >
          Add Item
        </button>
      </section>

      <section className="rounded-3xl border border-slate-200 bg-white p-6 shadow-sm">
        <CouponInput
          value={couponCode}
          onChange={(value) => setValue('couponCode', value, { shouldDirty: true })}
          onApply={applyCoupon}
          error={couponError}
        />
      </section>

      <button
        type="submit"
        disabled={isLoading || !isValid}
        className="w-full rounded-full bg-slate-900 px-6 py-3 text-sm font-semibold uppercase tracking-wide text-white transition hover:bg-slate-800 disabled:cursor-not-allowed disabled:opacity-50"
      >
        {isLoading ? 'Calculating...' : 'Calculate Price'}
      </button>
    </form>
  );
}
