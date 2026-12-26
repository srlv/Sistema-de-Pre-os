import { Link } from "react-router-dom";

export default function NotFoundPage() {
  return (
    <div className="not-found">
      <span className="eyebrow">PÁGINA NÃO ENCONTRADA</span>
      <h1>Este caminho não existe.</h1>
      <p>Volte ao painel para continuar gerenciando seu catálogo.</p>
      <Link to="/" className="button button-primary">Voltar ao início</Link>
    </div>
  );
}
