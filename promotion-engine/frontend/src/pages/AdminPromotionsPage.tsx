import { useEffect, useMemo, useState } from 'react';
import { useForm } from 'react-hook-form';
import { z } from 'zod';
import { zodResolver } from '@hookform/resolvers/zod';
import { AdminLogin } from '../components/admin/AdminLogin';
import { JsonEditor } from '../components/admin/JsonEditor';
import { useAdminAuth } from '../hooks/useAdminAuth';
import { useAdminPromotions } from '../hooks/useAdminPromotions';
import type { CustomerType, OrderItemRequest, PromotionAdminDto, PromotionType } from '../types';

const CONFIG_TEMPLATES: Record<PromotionType, Record<string, unknown>> = {
  PERCENTAGE: { rate: 0.1 },
  VIP: { rate: 0.05 },
  BUY_X_GET_Y: { buyQty: 2, getQty: 1, applySku: null },
  COUPON: {},
};

const formSchema = z.object({
  name: z.string().min(1, 'Name is required'),
  description: z.string().optional(),
  type: z.enum(['PERCENTAGE', 'VIP', 'BUY_X_GET_Y', 'COUPON']),
  priority: z.coerce.number().int().positive('Priority must be a positive integer'),
  configJson: z.string().min(2, 'Configuration JSON is required'),
});

type FormValues = z.infer<typeof formSchema>;

type PreviewState = {
  customerType: CustomerType;
  items: OrderItemRequest[];
};

const EMPTY_ITEM: OrderItemRequest = { sku: '', price: 0, quantity: 1 };

export default function AdminPromotionsPage() {
  const { isAdmin, login, logout, username } = useAdminAuth();
  const [loginError, setLoginError] = useState<string | null>(null);
  const [queryType, setQueryType] = useState<PromotionType | undefined>();
  const [queryStatus, setQueryStatus] = useState<'all' | boolean>('all');
  const [sort, setSort] = useState('priority,asc');
  const [selected, setSelected] = useState<PromotionAdminDto | null>(null);
  const [configError, setConfigError] = useState<string | null>(null);
  const [priorityEdits, setPriorityEdits] = useState<Record<number, number>>({});
  const [preview, setPreview] = useState<PreviewState>({ customerType: 'NORMAL', items: [EMPTY_ITEM] });
  const [previewResult, setPreviewResult] = useState<{ subtotal: number; discount: number; finalPrice: number } | null>(
    null
  );
  const [autoPreview, setAutoPreview] = useState(true);

  const { data, isLoading, error, createPromotion, updatePromotion, deletePromotion, setPromotionStatus, updatePriorities, testPromotion } =
    useAdminPromotions({ type: queryType, active: queryStatus, size: 25, sort });

  const form = useForm<FormValues>({
    resolver: zodResolver(formSchema),
    defaultValues: {
      name: '',
      description: '',
      type: 'PERCENTAGE',
      priority: 1,
      configJson: JSON.stringify(CONFIG_TEMPLATES.PERCENTAGE, null, 2),
    },
  });

  const configJson = form.watch('configJson');
  const selectedType = form.watch('type');

  useEffect(() => {
    if (!data) return;
    const next: Record<number, number> = {};
    data.content.forEach((promotion) => {
      next[promotion.id] = promotion.priority;
    });
    setPriorityEdits(next);
  }, [data]);

  useEffect(() => {
    if (!selected) return;
    form.reset({
      name: selected.name,
      description: selected.description ?? '',
      type: selected.type,
      priority: selected.priority,
      configJson: JSON.stringify(selected.config, null, 2),
    });
  }, [form, selected]);

  useEffect(() => {
    if (selected) return;
    const template = CONFIG_TEMPLATES[selectedType];
    form.setValue('configJson', JSON.stringify(template, null, 2));
  }, [form, selected, selectedType]);

  useEffect(() => {
    if (!autoPreview) return;
    const timer = setTimeout(async () => {
      const config = parseConfig();
      if (!config) return;
      if (!preview.items.length || preview.items.some((item) => !item.sku)) return;
      try {
        const result = await testPromotion({
          type: selectedType,
          config,
          customerType: preview.customerType,
          items: preview.items,
        });
        setPreviewResult(result);
      } catch {
        setPreviewResult(null);
      }
    }, 500);
    return () => clearTimeout(timer);
  }, [autoPreview, configJson, preview, selectedType, testPromotion]);

  const parsedConfig = useMemo(() => {
    try {
      return JSON.parse(configJson) as Record<string, unknown>;
    } catch {
      return null;
    }
  }, [configJson]);

  const parseConfig = () => {
    try {
      setConfigError(null);
      return JSON.parse(configJson) as Record<string, unknown>;
    } catch (error) {
      setConfigError('Invalid JSON');
      return null;
    }
  };

  const handleLogin = async (usernameInput: string, password: string) => {
    setLoginError(null);
    try {
      await login(usernameInput, password);
    } catch (e) {
      setLoginError((e as Error).message);
    }
  };

  const handleSubmit = form.handleSubmit(async (values) => {
    const config = parseConfig();
    if (!config) return;
    if (selected) {
      await updatePromotion(selected.id, {
        name: values.name,
        description: values.description,
        config,
        priority: values.priority,
      });
    } else {
      await createPromotion({
        name: values.name,
        description: values.description,
        type: values.type,
        config,
        priority: values.priority,
      });
    }
    setSelected(null);
    form.reset({
      name: '',
      description: '',
      type: values.type,
      priority: 1,
      configJson: JSON.stringify(CONFIG_TEMPLATES[values.type], null, 2),
    });
  });

  const handleDelete = async (promotion: PromotionAdminDto) => {
    const confirmed = window.confirm(`Delete promotion "${promotion.name}"?`);
    if (!confirmed) return;
    await deletePromotion(promotion.id);
    if (selected?.id === promotion.id) {
      setSelected(null);
    }
  };

  const handlePrioritySave = async () => {
    const updates = Object.entries(priorityEdits).map(([id, priority]) => ({
      id: Number(id),
      priority,
    }));
    await updatePriorities(updates);
  };

  const handlePreviewClick = async () => {
    const config = parseConfig();
    if (!config) return;
    const result = await testPromotion({
      type: selectedType,
      config,
      customerType: preview.customerType,
      items: preview.items,
    });
    setPreviewResult(result);
  };

  if (!isAdmin) {
    return (
      <section className="space-y-6">
        <div>
          <p className="text-xs font-semibold uppercase tracking-[0.2em] text-slate-400">Admin Panel</p>
          <h2 className="text-2xl font-semibold text-slate-900">Promotion Management</h2>
        </div>
        <AdminLogin onLogin={handleLogin} error={loginError} />
      </section>
    );
  }

  return (
    <section className="space-y-8">
      <div className="flex flex-wrap items-center justify-between gap-4">
        <div>
          <p className="text-xs font-semibold uppercase tracking-[0.2em] text-slate-400">Admin Panel</p>
          <h2 className="text-2xl font-semibold text-slate-900">Promotion Management</h2>
          <p className="mt-1 text-sm text-slate-600">Signed in as {username}</p>
        </div>
        <button
          type="button"
          onClick={logout}
          className="rounded-full border border-slate-200 px-4 py-2 text-xs font-semibold uppercase tracking-wide text-slate-500 hover:text-slate-700"
        >
          Sign out
        </button>
      </div>

      <div className="grid gap-6 lg:grid-cols-[1fr_1.1fr]">
        <form onSubmit={handleSubmit} className="space-y-5 rounded-3xl border border-slate-200 bg-white p-6 shadow-sm">
          <div>
            <p className="text-xs font-semibold uppercase tracking-[0.2em] text-slate-400">Promotion Editor</p>
            <h3 className="text-lg font-semibold text-slate-900">
              {selected ? `Editing ${selected.name}` : 'Create a new promotion'}
            </h3>
          </div>

          <div className="grid gap-4 md:grid-cols-2">
            <label className="block">
              <span className="text-xs font-semibold uppercase tracking-wide text-slate-400">Name</span>
              <input
                {...form.register('name')}
                className={`mt-2 w-full rounded-2xl border px-4 py-3 text-sm focus:outline-none ${
                  form.formState.errors.name ? 'border-rose-500/70' : 'border-slate-200'
                }`}
              />
              {form.formState.errors.name && (
                <p className="mt-2 text-xs font-semibold text-rose-600">
                  {form.formState.errors.name.message}
                </p>
              )}
            </label>
            <label className="block">
              <span className="text-xs font-semibold uppercase tracking-wide text-slate-400">Priority</span>
              <input
                type="number"
                min={1}
                {...form.register('priority')}
                className={`mt-2 w-full rounded-2xl border px-4 py-3 text-sm focus:outline-none ${
                  form.formState.errors.priority ? 'border-rose-500/70' : 'border-slate-200'
                }`}
              />
              {form.formState.errors.priority && (
                <p className="mt-2 text-xs font-semibold text-rose-600">
                  {form.formState.errors.priority.message}
                </p>
              )}
            </label>
          </div>

          <label className="block">
            <span className="text-xs font-semibold uppercase tracking-wide text-slate-400">Description</span>
            <textarea
              {...form.register('description')}
              rows={3}
              className="mt-2 w-full rounded-2xl border border-slate-200 px-4 py-3 text-sm focus:border-slate-400 focus:outline-none"
            />
          </label>

          <label className="block">
            <span className="text-xs font-semibold uppercase tracking-wide text-slate-400">Type</span>
            <select
              {...form.register('type')}
              disabled={!!selected}
              className="mt-2 w-full rounded-2xl border border-slate-200 bg-white px-4 py-3 text-sm focus:border-slate-400 focus:outline-none disabled:cursor-not-allowed"
            >
              <option value="PERCENTAGE">Percentage</option>
              <option value="VIP">VIP</option>
              <option value="BUY_X_GET_Y">Buy X Get Y</option>
              <option value="COUPON">Coupon</option>
            </select>
          </label>

          <JsonEditor label="Configuration" value={configJson} onChange={(value) => form.setValue('configJson', value)} error={configError} />

          <div className="flex flex-wrap gap-3">
            <button
              type="submit"
              className="rounded-full bg-slate-900 px-6 py-3 text-xs font-semibold uppercase tracking-wide text-white hover:bg-slate-800"
            >
              {selected ? 'Update promotion' : 'Create promotion'}
            </button>
            {selected && (
              <button
                type="button"
                onClick={() => {
                  setSelected(null);
                  form.reset({
                    name: '',
                    description: '',
                    type: 'PERCENTAGE',
                    priority: 1,
                    configJson: JSON.stringify(CONFIG_TEMPLATES.PERCENTAGE, null, 2),
                  });
                }}
                className="rounded-full border border-slate-200 px-6 py-3 text-xs font-semibold uppercase tracking-wide text-slate-500 hover:text-slate-700"
              >
                Cancel edit
              </button>
            )}
          </div>
        </form>

        <div className="space-y-5 rounded-3xl border border-slate-200 bg-white p-6 shadow-sm">
          <div>
            <p className="text-xs font-semibold uppercase tracking-[0.2em] text-slate-400">Preview</p>
            <h3 className="text-lg font-semibold text-slate-900">Promotion test mode</h3>
            <p className="mt-1 text-sm text-slate-600">Simulate the current configuration against a sample order.</p>
          </div>

          <div className="space-y-4">
            <label className="block">
              <span className="text-xs font-semibold uppercase tracking-wide text-slate-400">Customer type</span>
              <select
                value={preview.customerType}
                onChange={(event) =>
                  setPreview((prev) => ({ ...prev, customerType: event.target.value as CustomerType }))
                }
                className="mt-2 w-full rounded-2xl border border-slate-200 bg-white px-4 py-3 text-sm focus:border-slate-400 focus:outline-none"
              >
                <option value="NORMAL">Normal</option>
                <option value="VIP">VIP</option>
              </select>
            </label>

            <div className="space-y-3">
              <p className="text-xs font-semibold uppercase tracking-wide text-slate-400">Items</p>
              {preview.items.map((item, index) => (
                <div key={`item-${index}`} className="grid gap-3 md:grid-cols-[1.1fr_0.7fr_0.6fr_auto]">
                  <input
                    value={item.sku}
                    onChange={(event) => {
                      const next = [...preview.items];
                      next[index] = { ...next[index], sku: event.target.value };
                      setPreview((prev) => ({ ...prev, items: next }));
                    }}
                    placeholder="SKU"
                    className="rounded-2xl border border-slate-200 px-4 py-3 text-sm focus:border-slate-400 focus:outline-none"
                  />
                  <input
                    type="number"
                    min={0}
                    value={item.price}
                    onChange={(event) => {
                      const next = [...preview.items];
                      next[index] = { ...next[index], price: Number(event.target.value) };
                      setPreview((prev) => ({ ...prev, items: next }));
                    }}
                    placeholder="Price"
                    className="rounded-2xl border border-slate-200 px-4 py-3 text-sm focus:border-slate-400 focus:outline-none"
                  />
                  <input
                    type="number"
                    min={1}
                    value={item.quantity}
                    onChange={(event) => {
                      const next = [...preview.items];
                      next[index] = { ...next[index], quantity: Number(event.target.value) };
                      setPreview((prev) => ({ ...prev, items: next }));
                    }}
                    placeholder="Qty"
                    className="rounded-2xl border border-slate-200 px-4 py-3 text-sm focus:border-slate-400 focus:outline-none"
                  />
                  <button
                    type="button"
                    onClick={() => {
                      const next = preview.items.filter((_, idx) => idx !== index);
                      setPreview((prev) => ({ ...prev, items: next.length ? next : [EMPTY_ITEM] }));
                    }}
                    className="text-xs font-semibold uppercase tracking-wide text-slate-400 hover:text-slate-600"
                  >
                    Remove
                  </button>
                </div>
              ))}
              <button
                type="button"
                onClick={() => setPreview((prev) => ({ ...prev, items: [...prev.items, EMPTY_ITEM] }))}
                className="text-xs font-semibold uppercase tracking-wide text-slate-500 hover:text-slate-700"
              >
                Add item
              </button>
            </div>

            <div className="flex items-center gap-3">
              <button
                type="button"
                onClick={handlePreviewClick}
                className="rounded-full bg-amber-500 px-5 py-2 text-xs font-semibold uppercase tracking-wide text-slate-900 hover:bg-amber-400"
              >
                Preview
              </button>
              <label className="flex items-center gap-2 text-xs font-semibold uppercase tracking-wide text-slate-400">
                <input
                  type="checkbox"
                  checked={autoPreview}
                  onChange={(event) => setAutoPreview(event.target.checked)}
                />
                Auto preview
              </label>
            </div>

            {previewResult && (
              <div className="rounded-2xl border border-slate-200 bg-slate-50 p-4 text-sm text-slate-700">
                <div className="flex justify-between">
                  <span>Subtotal</span>
                  <span>${previewResult.subtotal.toFixed(2)}</span>
                </div>
                <div className="mt-2 flex justify-between">
                  <span>Discount</span>
                  <span className="text-emerald-600">-${previewResult.discount.toFixed(2)}</span>
                </div>
                <div className="mt-2 flex justify-between font-semibold">
                  <span>Final price</span>
                  <span>${previewResult.finalPrice.toFixed(2)}</span>
                </div>
              </div>
            )}
          </div>
        </div>
      </div>

      <div className="space-y-4">
        <div className="flex flex-wrap items-center justify-between gap-3">
          <div>
            <p className="text-xs font-semibold uppercase tracking-[0.2em] text-slate-400">Promotions</p>
            <h3 className="text-lg font-semibold text-slate-900">Manage existing promotions</h3>
          </div>
          <div className="flex flex-wrap items-center gap-2">
            <select
              value={queryType ?? 'ALL'}
              onChange={(event) =>
                setQueryType(event.target.value === 'ALL' ? undefined : (event.target.value as PromotionType))
              }
              className="rounded-full border border-slate-200 bg-white px-4 py-2 text-xs font-semibold uppercase tracking-wide text-slate-600"
            >
              <option value="ALL">All types</option>
              <option value="PERCENTAGE">Percentage</option>
              <option value="VIP">VIP</option>
              <option value="BUY_X_GET_Y">Buy X Get Y</option>
              <option value="COUPON">Coupon</option>
            </select>
            <select
              value={queryStatus === 'all' ? 'ALL' : queryStatus ? 'ACTIVE' : 'INACTIVE'}
              onChange={(event) => {
                const value = event.target.value;
                if (value === 'ALL') setQueryStatus('all');
                if (value === 'ACTIVE') setQueryStatus(true);
                if (value === 'INACTIVE') setQueryStatus(false);
              }}
              className="rounded-full border border-slate-200 bg-white px-4 py-2 text-xs font-semibold uppercase tracking-wide text-slate-600"
            >
              <option value="ALL">All status</option>
              <option value="ACTIVE">Active</option>
              <option value="INACTIVE">Inactive</option>
            </select>
            <select
              value={sort}
              onChange={(event) => setSort(event.target.value)}
              className="rounded-full border border-slate-200 bg-white px-4 py-2 text-xs font-semibold uppercase tracking-wide text-slate-600"
            >
              <option value="priority,asc">Priority</option>
              <option value="createdAt,desc">Newest</option>
              <option value="name,asc">Name</option>
            </select>
          </div>
        </div>

        <div className="overflow-auto rounded-3xl border border-slate-200 bg-white shadow-sm">
          <table className="min-w-full text-left text-sm">
            <thead className="border-b border-slate-200/80 text-xs uppercase tracking-widest text-slate-400">
              <tr>
                <th className="px-5 py-4">Name</th>
                <th className="px-5 py-4">Type</th>
                <th className="px-5 py-4">Priority</th>
                <th className="px-5 py-4">Status</th>
                <th className="px-5 py-4">Created</th>
                <th className="px-5 py-4">Actions</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-100">
              {isLoading && (
                <tr>
                  <td colSpan={6} className="px-5 py-6 text-center text-slate-500">
                    Loading promotions...
                  </td>
                </tr>
              )}
              {!isLoading && error && (
                <tr>
                  <td colSpan={6} className="px-5 py-6 text-center text-rose-600">
                    {error}
                  </td>
                </tr>
              )}
              {!isLoading && !error && data?.content.length === 0 && (
                <tr>
                  <td colSpan={6} className="px-5 py-6 text-center text-slate-500">
                    No promotions found.
                  </td>
                </tr>
              )}
              {!isLoading && !error &&
                data?.content.map((promotion) => (
                  <tr key={promotion.id} className="hover:bg-slate-50">
                    <td className="px-5 py-4">
                      <div className="font-semibold text-slate-900">{promotion.name}</div>
                      <div className="text-xs text-slate-400">{promotion.description}</div>
                    </td>
                    <td className="px-5 py-4 text-xs font-semibold text-slate-600">{promotion.type}</td>
                    <td className="px-5 py-4">
                      <input
                        type="number"
                        min={1}
                        value={priorityEdits[promotion.id] ?? promotion.priority}
                        onChange={(event) =>
                          setPriorityEdits((prev) => ({
                            ...prev,
                            [promotion.id]: Number(event.target.value),
                          }))
                        }
                        className="w-20 rounded-xl border border-slate-200 px-2 py-1 text-sm"
                      />
                    </td>
                    <td className="px-5 py-4">
                      <button
                        type="button"
                        onClick={() => setPromotionStatus(promotion.id, !promotion.isActive)}
                        className={`rounded-full px-3 py-1 text-xs font-semibold ${
                          promotion.isActive
                            ? 'bg-emerald-100 text-emerald-700'
                            : 'bg-slate-100 text-slate-500'
                        }`}
                      >
                        {promotion.isActive ? 'Active' : 'Inactive'}
                      </button>
                    </td>
                    <td className="px-5 py-4 text-xs text-slate-500">
                      {promotion.createdAt ? new Date(promotion.createdAt).toLocaleDateString() : 'N/A'}
                    </td>
                    <td className="px-5 py-4">
                      <div className="flex flex-wrap gap-2">
                        <button
                          type="button"
                          onClick={() => setSelected(promotion)}
                          className="text-xs font-semibold uppercase tracking-wide text-slate-500 hover:text-slate-700"
                        >
                          Edit
                        </button>
                        <button
                          type="button"
                          onClick={() => handleDelete(promotion)}
                          className="text-xs font-semibold uppercase tracking-wide text-rose-500 hover:text-rose-600"
                        >
                          Delete
                        </button>
                      </div>
                    </td>
                  </tr>
                ))}
            </tbody>
          </table>
        </div>
        <div className="flex items-center justify-between">
          <p className="text-xs text-slate-400">Total: {data?.totalElements ?? 0}</p>
          <button
            type="button"
            onClick={handlePrioritySave}
            className="rounded-full border border-slate-200 px-4 py-2 text-xs font-semibold uppercase tracking-wide text-slate-500 hover:text-slate-700"
          >
            Save priorities
          </button>
        </div>
      </div>
    </section>
  );
}
