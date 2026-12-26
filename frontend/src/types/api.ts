export interface Category {
  id: number;
  nome: string;
}

export interface CategoryInput {
  nome: string;
}

export interface Product {
  id: number;
  nome: string;
  preco: number;
  unidade: string;
  categoriaId: number | null;
  categoriaNome: string | null;
  ativo: boolean;
}

export interface ProductInput {
  nome: string;
  preco: number;
  unidade: string;
  categoriaId: number;
}

export interface ApiError {
  message?: string;
  fieldErrors?: Record<string, string>;
}
