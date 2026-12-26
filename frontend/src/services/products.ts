import api from "./api";
import type { Product, ProductInput } from "../types/api";

export interface ProductFilters {
  search?: string;
  categoriaId?: number;
}

export const productsService = {
  async list(filters: ProductFilters = {}) {
    const response = await api.get<Product[]>("/produtos", {
      params: {
        search: filters.search || undefined,
        categoriaId: filters.categoriaId || undefined,
      },
    });
    return response.data;
  },

  async create(input: ProductInput) {
    const response = await api.post<Product>("/produtos", input);
    return response.data;
  },

  async update(id: number, input: ProductInput) {
    const response = await api.put<Product>(`/produtos/${id}`, input);
    return response.data;
  },

  async remove(id: number) {
    await api.delete(`/produtos/${id}`);
  },
};
