import { useState } from 'react';
import apiClient from '../api/client';
import type { OrderCalculateRequest, OrderCalculateResponse } from '../types';

export function useCalculateOrder() {
  const [result, setResult] = useState<OrderCalculateResponse | null>(null);
  const [isLoading, setIsLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const calculate = async (request: OrderCalculateRequest) => {
    setIsLoading(true);
    setError(null);
    try {
      const { data } = await apiClient.post<OrderCalculateResponse>('/orders/calculate', request);
      setResult(data);
      return data;
    } catch (e) {
      setError((e as Error).message);
      return null;
    } finally {
      setIsLoading(false);
    }
  };

  const reset = () => {
    setResult(null);
    setError(null);
  };

  return { result, isLoading, error, calculate, reset };
}
