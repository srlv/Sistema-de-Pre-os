import { CircleAlert, RotateCw } from "lucide-react";

export default function ErrorState({ message, onRetry }: { message: string; onRetry: () => void }) {
  return (
    <div className="error-state" role="alert">
      <div className="empty-icon empty-icon-error"><CircleAlert size={22} /></div>
      <strong>Não foi possível carregar</strong>
      <p>{message}</p>
      <button className="button button-quiet" type="button" onClick={onRetry}><RotateCw size={16} /> Tentar novamente</button>
    </div>
  );
}
