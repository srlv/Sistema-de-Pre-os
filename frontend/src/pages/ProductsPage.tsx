import { useEffect, useMemo, useState } from "react";
import { ChevronDown, CircleAlert, Edit3, PackagePlus, Plus, Search, Trash2 } from "lucide-react";
import { Link } from "react-router-dom";
import ConfirmDialog from "../components/ConfirmDialog";
import EmptyState from "../components/EmptyState";
import ErrorState from "../components/ErrorState";
import LoadingState from "../components/LoadingState";
import PageHeader from "../components/PageHeader";
import ProductFormModal from "../components/ProductFormModal";
import { useCategories } from "../hooks/useCategories";
import { useToast } from "../hooks/useToast";
import { useProducts } from "../hooks/useProducts";
import { productsService } from "../services/products";
import type { Product, ProductInput } from "../types/api";
import { getErrorMessage } from "../utils/errors";
import { currencyFormatter } from "../utils/format";

export default function ProductsPage() {
  const [search, setSearch] = useState("");
  const [debouncedSearch, setDebouncedSearch] = useState("");
  const [categoryId, setCategoryId] = useState("");
  const [revision, setRevision] = useState(0);
  const [editing, setEditing] = useState<Product | null | undefined>(undefined);
  const [deleting, setDeleting] = useState<Product | null>(null);
  const [deleteBusy, setDeleteBusy] = useState(false);
  const { categories, loading: categoriesLoading, error: categoriesError, refresh: refreshCategories } = useCategories();
  const { products, loading, error, } = useProducts(
    { search: debouncedSearch, categoriaId: categoryId ? Number(categoryId) : undefined },
    revision,
  );
  const { showToast } = useToast();
  const refreshProducts = () => setRevision((value) => value + 1);
  const isFiltered = Boolean(debouncedSearch || categoryId);

  useEffect(() => {
    const timer = window.setTimeout(() => setDebouncedSearch(search.trim()), 280);
    return () => window.clearTimeout(timer);
  }, [search]);

  const emptyDescription = useMemo(
    () => isFiltered ? "Tente mudar a pesquisa ou remover o filtro de categoria." : "Adicione seu primeiro produto para começar a montar o catálogo.",
    [isFiltered],
  );

  async function saveProduct(input: ProductInput) {
    try {
      if (editing) {
        await productsService.update(editing.id, input);
        showToast("Produto atualizado com sucesso.");
      } else {
        await productsService.create(input);
        showToast("Produto cadastrado com sucesso.");
      }
      setEditing(undefined);
      refreshProducts();
    } catch (cause) {
      showToast(getErrorMessage(cause, "Não foi possível salvar o produto."), "error");
      throw cause;
    }
  }

  async function removeProduct() {
    if (!deleting) return;
    setDeleteBusy(true);
    try {
      await productsService.remove(deleting.id);
      showToast("Produto excluído.");
      setDeleting(null);
      refreshProducts();
    } catch (cause) {
      showToast(getErrorMessage(cause, "Não foi possível excluir o produto."), "error");
    } finally {
      setDeleteBusy(false);
    }
  }

  function retry() {
    refreshProducts();
    refreshCategories();
  }

  const openNewProduct = () => setEditing(null);
  const isFormOpen = editing !== undefined;

  return (
    <>
      <PageHeader
        eyebrow="CATÁLOGO"
        title="Produtos"
        description="Pesquise, organize e atualize os preços dos seus produtos."
        action={<button className="button button-primary" onClick={openNewProduct} disabled={categoriesLoading || Boolean(categoriesError)}><Plus size={17} /> Novo produto</button>}
      />

      <section className="panel product-panel">
        <div className="table-toolbar">
          <div className="search-field">
            <Search size={18} />
            <input value={search} onChange={(event) => setSearch(event.target.value)} placeholder="Buscar por nome..." aria-label="Buscar produtos por nome" />
            {search && <button type="button" onClick={() => setSearch("")} aria-label="Limpar pesquisa">Limpar</button>}
          </div>
          <label className="filter-select">
            <span className="sr-only">Filtrar por categoria</span>
            <select value={categoryId} onChange={(event) => setCategoryId(event.target.value)} disabled={categoriesLoading}>
              <option value="">Todas as categorias</option>
              {categories.map((category) => <option key={category.id} value={category.id}>{category.nome}</option>)}
            </select>
            <ChevronDown size={16} />
          </label>
          <span className="result-count">{loading ? " " : `${products.length} ${products.length === 1 ? "produto" : "produtos"}`}</span>
        </div>

        {categoriesError && <div className="inline-error"><CircleAlert size={16} />{categoriesError}<button onClick={refreshCategories}>Tentar novamente</button></div>}
        {!categoriesLoading && !categoriesError && categories.length === 0 && (
          <div className="inline-notice">Cadastre uma categoria antes de adicionar produtos. <Link to="/categorias">Gerenciar categorias</Link></div>
        )}
        {error ? <ErrorState message={error} onRetry={retry} /> : loading ? <LoadingState label="Carregando produtos..." /> : products.length === 0 ? (
          <EmptyState title={isFiltered ? "Nenhum resultado encontrado" : "Ainda não há produtos"} description={emptyDescription}>
            <PackagePlus size={22} />
          </EmptyState>
        ) : (
          <div className="table-scroll">
            <table className="data-table">
              <thead><tr><th>PRODUTO</th><th>CATEGORIA</th><th>PREÇO</th><th>UNIDADE</th><th className="actions-heading">AÇÕES</th></tr></thead>
              <tbody>
                {products.map((product) => (
                  <tr key={product.id}>
                    <td><div className="table-product"><span className="product-avatar">{product.nome.slice(0, 1).toLocaleUpperCase("pt-BR")}</span><strong>{product.nome}</strong></div></td>
                    <td><span className="category-chip">{product.categoriaNome || "Sem categoria"}</span></td>
                    <td className="price-cell">{currencyFormatter.format(product.preco)}</td>
                    <td><span className="unit-label">{product.unidade}</span></td>
                    <td>
                      <div className="row-actions">
                        <button className="icon-button" type="button" onClick={() => setEditing(product)} aria-label={`Editar ${product.nome}`} title="Editar"><Edit3 size={16} /></button>
                        <button className="icon-button icon-button-danger" type="button" onClick={() => setDeleting(product)} aria-label={`Excluir ${product.nome}`} title="Excluir"><Trash2 size={16} /></button>
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </section>

      {isFormOpen && !categoriesLoading && !categoriesError && (
        <ProductFormModal product={editing || null} categories={categories} onClose={() => setEditing(undefined)} onSave={saveProduct} />
      )}
      {deleting && <ConfirmDialog title="Excluir produto?" message={`O produto “${deleting.nome}” será removido permanentemente do catálogo.`} busy={deleteBusy} onCancel={() => setDeleting(null)} onConfirm={removeProduct} />}
    </>
  );
}
