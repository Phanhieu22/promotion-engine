import { useEffect, useState } from 'react';
import apiClient from '../api/client';
import type { PromotionDto } from '../types';

export function usePromotions() {
  const [promotions, setPromotions] = useState<PromotionDto[]>([]);
  const [isLoading, setIsLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    setIsLoading(true);
    apiClient
      .get<PromotionDto[]>('/promotions')
      .then(({ data }) => setPromotions(data))
      .catch((e) => setError((e as Error).message))
      .finally(() => setIsLoading(false));
  }, []);

  return { promotions, isLoading, error };
}
