import api from "./api";
import type { Category, CategoryInput } from "../types/api";

export const categoriesService = {
  async list() {
    const response = await api.get<Category[]>("/categorias");
    return response.data;
  },

  async create(input: CategoryInput) {
    const response = await api.post<Category>("/categorias", input);
    return response.data;
  },

  async update(id: number, input: CategoryInput) {
    const response = await api.put<Category>(`/categorias/${id}`, input);
    return response.data;
  },

  async remove(id: number) {
    await api.delete(`/categorias/${id}`);
  },
};
