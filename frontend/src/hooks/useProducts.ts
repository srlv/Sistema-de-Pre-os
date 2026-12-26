import { useEffect, useState } from "react";
import { productsService, type ProductFilters } from "../services/products";
import type { Product } from "../types/api";
import { getErrorMessage } from "../utils/errors";

export function useProducts(filters: ProductFilters, revision: number) {
  const [products, setProducts] = useState<Product[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    let active = true;
    setLoading(true);
    setError(null);
    productsService
      .list(filters)
      .then((items) => {
        if (active) setProducts(items);
      })
      .catch((cause: unknown) => {
        if (active) setError(getErrorMessage(cause, "Não foi possível carregar os produtos."));
      })
      .finally(() => {
        if (active) setLoading(false);
      });
    return () => {
      active = false;
    };
  }, [filters.search, filters.categoriaId, revision]);

  return { products, loading, error };
}
