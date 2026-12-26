import { useState, type FormEvent } from "react";
import { LoaderCircle, Save } from "lucide-react";
import type { Category, CategoryInput } from "../types/api";
import Modal from "./Modal";

export default function CategoryFormModal({
  category,
  onClose,
  onSave,
}: {
  category: Category | null;
  onClose: () => void;
  onSave: (input: CategoryInput) => Promise<void>;
}) {
  const [name, setName] = useState(category?.nome ?? "");
  const [saving, setSaving] = useState(false);

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    if (!name.trim()) return;
    setSaving(true);
    try {
      await onSave({ nome: name.trim() });
    } catch {
      setSaving(false);
    }
  }

  return (
    <Modal
      title={category ? "Editar categoria" : "Nova categoria"}
      description="Use um nome simples para identificar os produtos desta categoria."
      onClose={onClose}
    >
      <form className="form-content" onSubmit={handleSubmit}>
        <label className="field">
          <span>Nome da categoria</span>
          <input autoFocus value={name} onChange={(event) => setName(event.target.value)} placeholder="Ex.: Mercearia" required />
        </label>
        <div className="modal-actions">
          <button type="button" className="button button-quiet" onClick={onClose} disabled={saving}>Cancelar</button>
          <button type="submit" className="button button-primary" disabled={saving || !name.trim()}>
            {saving ? <LoaderCircle className="spin" size={17} /> : <Save size={16} />}
            {saving ? "Salvando..." : "Salvar categoria"}
          </button>
        </div>
      </form>
    </Modal>
  );
}
