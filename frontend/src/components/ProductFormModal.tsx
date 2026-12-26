import { useState, type FormEvent } from "react";
import { LoaderCircle, Save } from "lucide-react";
import type { Category, Product, ProductInput } from "../types/api";
import Modal from "./Modal";

const defaultUnits = ["UN", "KG", "L", "CX", "PACOTE"];

export default function ProductFormModal({
  product,
  categories,
  onClose,
  onSave,
}: {
  product: Product | null;
  categories: Category[];
  onClose: () => void;
  onSave: (input: ProductInput) => Promise<void>;
}) {
  const [name, setName] = useState(product?.nome ?? "");
  const [price, setPrice] = useState(product ? String(product.preco).replace(".", ",") : "");
  const [unit, setUnit] = useState(product?.unidade ?? "UN");
  const [categoryId, setCategoryId] = useState(product?.categoriaId ? String(product.categoriaId) : "");
  const [saving, setSaving] = useState(false);
  const [formError, setFormError] = useState("");

  const units = [...new Set([...defaultUnits, ...(product?.unidade ? [product.unidade] : [])])];

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setFormError("");
    const normalizedPrice = price.trim().replace(",", ".");
    const numericPrice = Number(normalizedPrice);
    if (!name.trim() || !price.trim() || !Number.isFinite(numericPrice) || !unit || !categoryId) {
      setFormError("Preencha todos os campos com valores válidos.");
      return;
    }
    setSaving(true);
    try {
      await onSave({
        nome: name.trim(),
        preco: numericPrice,
        unidade: unit,
        categoriaId: Number(categoryId),
      });
    } catch {
      setSaving(false);
    }
  }

  return (
    <Modal
      title={product ? "Editar produto" : "Novo produto"}
      description={product ? "Atualize as informações deste item." : "Adicione um item ao seu catálogo."}
      onClose={onClose}
    >
      <form className="form-content" onSubmit={handleSubmit}>
        <label className="field">
          <span>Nome do produto</span>
          <input autoFocus value={name} onChange={(event) => setName(event.target.value)} placeholder="Ex.: Café em grãos" required />
        </label>
        <div className="form-grid">
          <label className="field">
            <span>Preço</span>
            <div className="input-prefix"><span>R$</span><input inputMode="decimal" value={price} onChange={(event) => setPrice(event.target.value)} placeholder="0,00" required /></div>
          </label>
          <label className="field">
            <span>Unidade</span>
            <select value={unit} onChange={(event) => setUnit(event.target.value)} required>
              {units.map((item) => <option key={item} value={item}>{item}</option>)}
            </select>
          </label>
        </div>
        <label className="field">
          <span>Categoria</span>
          <select value={categoryId} onChange={(event) => setCategoryId(event.target.value)} required>
            <option value="" disabled>Selecione uma categoria</option>
            {categories.map((category) => <option key={category.id} value={category.id}>{category.nome}</option>)}
          </select>
          {categories.length === 0 && <small className="field-hint">Cadastre uma categoria antes de criar produtos.</small>}
        </label>
        {formError && <p className="form-error" role="alert">{formError}</p>}
        <div className="modal-actions">
          <button type="button" className="button button-quiet" onClick={onClose} disabled={saving}>Cancelar</button>
          <button type="submit" className="button button-primary" disabled={saving || categories.length === 0}>
            {saving ? <LoaderCircle className="spin" size={17} /> : <Save size={16} />}
            {saving ? "Salvando..." : "Salvar produto"}
          </button>
        </div>
      </form>
    </Modal>
  );
}
