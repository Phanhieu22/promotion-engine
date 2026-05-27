import { useCallback, useEffect, useState } from 'react';
import apiClient from '../api/client';
import type {
  PromotionAdminDto,
  PromotionCreateRequest,
  PromotionTestRequest,
  PromotionTestResponse,
  PromotionUpdateRequest,
  PromotionType,
} from '../types';

interface PromotionQuery {
  type?: PromotionType;
  active?: boolean | 'all';
  page?: number;
  size?: number;
  sort?: string;
}

interface PromotionPage {
  content: PromotionAdminDto[];
  totalElements: number;
  totalPages: number;
  number: number;
  size: number;
}

export function useAdminPromotions(query: PromotionQuery) {
  const [data, setData] = useState<PromotionPage | null>(null);
  const [isLoading, setIsLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const fetchPromotions = useCallback(async () => {
    setIsLoading(true);
    setError(null);
    try {
      const params: Record<string, string | number | boolean> = {};
      if (query.type) params.type = query.type;
      if (query.active !== undefined && query.active !== 'all') params.active = query.active;
      if (query.page !== undefined) params.page = query.page;
      if (query.size !== undefined) params.size = query.size;
      if (query.sort) params.sort = query.sort;
      const { data } = await apiClient.get<PromotionPage>('/admin/promotions', { params });
      setData(data);
    } catch (e) {
      setError((e as Error).message);
    } finally {
      setIsLoading(false);
    }
  }, [query.active, query.page, query.size, query.sort, query.type]);

  useEffect(() => {
    fetchPromotions();
  }, [fetchPromotions]);

  const createPromotion = async (payload: PromotionCreateRequest) => {
    const { data } = await apiClient.post<PromotionAdminDto>('/admin/promotions', payload);
    await fetchPromotions();
    return data;
  };

  const updatePromotion = async (id: number, payload: PromotionUpdateRequest) => {
    const { data } = await apiClient.put<PromotionAdminDto>(`/admin/promotions/${id}`, payload);
    await fetchPromotions();
    return data;
  };

  const deletePromotion = async (id: number) => {
    await apiClient.delete(`/admin/promotions/${id}`);
    await fetchPromotions();
  };

  const setPromotionStatus = async (id: number, isActive: boolean) => {
    const { data } = await apiClient.patch<PromotionAdminDto>(`/admin/promotions/${id}/status`, {
      isActive,
    });
    await fetchPromotions();
    return data;
  };

  const updatePriorities = async (updates: Array<{ id: number; priority: number }>) => {
    await apiClient.put('/admin/promotions/priorities', updates);
    await fetchPromotions();
  };

  const testPromotion = async (payload: PromotionTestRequest) => {
    const { data } = await apiClient.post<PromotionTestResponse>('/admin/promotions/test', payload);
    return data;
  };

  return {
    data,
    isLoading,
    error,
    refresh: fetchPromotions,
    createPromotion,
    updatePromotion,
    deletePromotion,
    setPromotionStatus,
    updatePriorities,
    testPromotion,
  };
}
