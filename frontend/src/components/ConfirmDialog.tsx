import { LoaderCircle, Trash2 } from "lucide-react";
import Modal from "./Modal";

export default function ConfirmDialog({
  title,
  message,
  busy = false,
  onCancel,
  onConfirm,
}: {
  title: string;
  message: string;
  busy?: boolean;
  onCancel: () => void;
  onConfirm: () => void;
}) {
  return (
    <Modal title={title} onClose={onCancel}>
      <div className="confirm-content">
        <div className="confirm-icon"><Trash2 size={20} /></div>
        <p>{message}</p>
      </div>
      <div className="modal-actions">
        <button type="button" className="button button-quiet" onClick={onCancel} disabled={busy}>Cancelar</button>
        <button type="button" className="button button-danger" onClick={onConfirm} disabled={busy}>
          {busy ? <LoaderCircle className="spin" size={17} /> : <Trash2 size={16} />}
          {busy ? "Excluindo..." : "Excluir"}
        </button>
      </div>
    </Modal>
  );
}
