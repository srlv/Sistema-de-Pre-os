import { useState } from "react";
import { Edit3, FolderPlus, Plus, Tag, Trash2 } from "lucide-react";
import CategoryFormModal from "../components/CategoryFormModal";
import ConfirmDialog from "../components/ConfirmDialog";
import EmptyState from "../components/EmptyState";
import ErrorState from "../components/ErrorState";
import LoadingState from "../components/LoadingState";
import PageHeader from "../components/PageHeader";
import { useCategories } from "../hooks/useCategories";
import { useToast } from "../hooks/useToast";
import { categoriesService } from "../services/categories";
import type { Category, CategoryInput } from "../types/api";
import { getErrorMessage } from "../utils/errors";

export default function CategoriesPage() {
  const { categories, loading, error, refresh } = useCategories();
  const { showToast } = useToast();
  const [editing, setEditing] = useState<Category | null | undefined>(undefined);
  const [deleting, setDeleting] = useState<Category | null>(null);
  const [deleteBusy, setDeleteBusy] = useState(false);
  const isFormOpen = editing !== undefined;

  async function saveCategory(input: CategoryInput) {
    try {
      if (editing) {
        await categoriesService.update(editing.id, input);
        showToast("Categoria atualizada com sucesso.");
      } else {
        await categoriesService.create(input);
        showToast("Categoria cadastrada com sucesso.");
      }
      setEditing(undefined);
      refresh();
    } catch (cause) {
      showToast(getErrorMessage(cause, "Não foi possível salvar a categoria."), "error");
      throw cause;
    }
  }

  async function removeCategory() {
    if (!deleting) return;
    setDeleteBusy(true);
    try {
      await categoriesService.remove(deleting.id);
      showToast("Categoria excluída.");
      setDeleting(null);
      refresh();
    } catch (cause) {
      showToast(getErrorMessage(cause, "Não foi possível excluir a categoria."), "error");
    } finally {
      setDeleteBusy(false);
    }
  }

  return (
    <>
      <PageHeader
        eyebrow="ORGANIZAÇÃO"
        title="Categorias"
        description="Agrupe seus produtos e mantenha seu catálogo fácil de navegar."
        action={<button className="button button-primary" onClick={() => setEditing(null)}><Plus size={17} /> Nova categoria</button>}
      />

      <section className="panel category-panel">
        <div className="panel-heading category-heading">
          <div><h2>Suas categorias</h2><p>Os produtos vinculados são preservados ao editar o nome.</p></div>
          {!loading && !error && <span className="count-pill">{categories.length} {categories.length === 1 ? "categoria" : "categorias"}</span>}
        </div>
        {error ? <ErrorState message={error} onRetry={refresh} /> : loading ? <LoadingState label="Carregando categorias..." /> : categories.length === 0 ? (
          <EmptyState title="Nenhuma categoria cadastrada" description="Crie categorias para agrupar os produtos do seu catálogo.">
            <FolderPlus size={22} />
          </EmptyState>
        ) : (
          <div className="category-grid">
            {categories.map((category, index) => (
              <article className="category-card" key={category.id}>
                <div className={`category-card-icon category-color-${index % 5}`}><Tag size={19} /></div>
                <div className="category-card-content">
                  <span className="category-overline">CATEGORIA {String(index + 1).padStart(2, "0")}</span>
                  <h3>{category.nome}</h3>
                </div>
                <div className="category-card-actions">
                  <button className="icon-button" type="button" onClick={() => setEditing(category)} aria-label={`Editar ${category.nome}`} title="Editar"><Edit3 size={16} /></button>
                  <button className="icon-button icon-button-danger" type="button" onClick={() => setDeleting(category)} aria-label={`Excluir ${category.nome}`} title="Excluir"><Trash2 size={16} /></button>
                </div>
              </article>
            ))}
          </div>
        )}
      </section>

      {isFormOpen && <CategoryFormModal category={editing || null} onClose={() => setEditing(undefined)} onSave={saveCategory} />}
      {deleting && <ConfirmDialog title="Excluir categoria?" message={`“${deleting.nome}” só poderá ser removida se não possuir produtos vinculados.`} busy={deleteBusy} onCancel={() => setDeleting(null)} onConfirm={removeCategory} />}
    </>
  );
}
