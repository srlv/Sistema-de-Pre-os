import { useCallback, useEffect, useState } from "react";
import { categoriesService } from "../services/categories";
import type { Category } from "../types/api";
import { getErrorMessage } from "../utils/errors";

export function useCategories() {
  const [categories, setCategories] = useState<Category[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [revision, setRevision] = useState(0);

  const refresh = useCallback(() => setRevision((value) => value + 1), []);

  useEffect(() => {
    let active = true;
    setLoading(true);
    setError(null);
    categoriesService
      .list()
      .then((items) => {
        if (active) setCategories(items);
      })
      .catch((cause: unknown) => {
        if (active) setError(getErrorMessage(cause, "Não foi possível carregar as categorias."));
      })
      .finally(() => {
        if (active) setLoading(false);
      });
    return () => {
      active = false;
    };
  }, [revision]);

  return { categories, loading, error, refresh };
}
