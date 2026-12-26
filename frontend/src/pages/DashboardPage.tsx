import { useCallback, useEffect, useState } from "react";
import { ArrowRight, Boxes, CircleDollarSign, Package, Tags } from "lucide-react";
import { Link } from "react-router-dom";
import ErrorState from "../components/ErrorState";
import LoadingState from "../components/LoadingState";
import PageHeader from "../components/PageHeader";
import { categoriesService } from "../services/categories";
import { productsService } from "../services/products";
import type { Category, Product } from "../types/api";
import { getErrorMessage } from "../utils/errors";
import { currencyFormatter } from "../utils/format";

export default function DashboardPage() {
  const [products, setProducts] = useState<Product[]>([]);
  const [categories, setCategories] = useState<Category[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [revision, setRevision] = useState(0);

  const load = useCallback(() => setRevision((value) => value + 1), []);

  useEffect(() => {
    let active = true;
    setLoading(true);
    setError(null);
    Promise.all([productsService.list(), categoriesService.list()])
      .then(([productList, categoryList]) => {
        if (active) {
          setProducts(productList);
          setCategories(categoryList);
        }
      })
      .catch((cause: unknown) => {
        if (active) setError(getErrorMessage(cause, "Não foi possível carregar o resumo."));
      })
      .finally(() => {
        if (active) setLoading(false);
      });
    return () => {
      active = false;
    };
  }, [revision]);

  const average = products.length
    ? products.reduce((sum, product) => sum + product.preco, 0) / products.length
    : 0;
  const recentProducts = [...products].slice(0, 5);

  return (
    <>
      <PageHeader
        eyebrow="SEU NEGÓCIO EM UM SÓ LUGAR"
        title="Visão geral"
        description="Acompanhe seu catálogo e mantenha os preços sempre atualizados."
      />
      {error ? <ErrorState message={error} onRetry={load} /> : loading ? <LoadingState label="Atualizando seu painel..." /> : (
        <>
          <section className="stats-grid" aria-label="Resumo do catálogo">
            <article className="stat-card">
              <div className="stat-card-top"><div className="stat-icon stat-blue"><Package size={19} /></div><span className="stat-label">CATÁLOGO</span></div>
              <strong className="stat-value">{products.length}</strong><span className="stat-caption">produtos cadastrados</span>
            </article>
            <article className="stat-card">
              <div className="stat-card-top"><div className="stat-icon stat-violet"><Tags size={19} /></div><span className="stat-label">ORGANIZAÇÃO</span></div>
              <strong className="stat-value">{categories.length}</strong><span className="stat-caption">categorias disponíveis</span>
            </article>
            <article className="stat-card stat-card-featured">
              <div className="stat-card-top"><div className="stat-icon stat-mint"><CircleDollarSign size={19} /></div><span className="stat-label">PREÇO MÉDIO</span></div>
              <strong className="stat-value stat-currency">{currencyFormatter.format(average)}</strong><span className="stat-caption">considerando todos os produtos</span>
            </article>
          </section>

          <section className="dashboard-grid">
            <div className="panel recent-panel">
              <div className="panel-heading">
                <div><h2>Produtos do catálogo</h2><p>Confira alguns itens do seu catálogo.</p></div>
                <Link to="/produtos" className="text-link">Ver todos <ArrowRight size={15} /></Link>
              </div>
              {recentProducts.length === 0 ? (
                <div className="dashboard-empty"><div className="empty-icon"><Boxes size={21} /></div><strong>Seu catálogo começa aqui</strong><p>Cadastre produtos para ver seu resumo nesta página.</p><Link className="button button-primary" to="/produtos">Ir para produtos</Link></div>
              ) : (
                <div className="recent-list">
                  {recentProducts.map((product) => (
                    <div className="recent-row" key={product.id}>
                      <div className="product-avatar">{product.nome.slice(0, 1).toLocaleUpperCase("pt-BR")}</div>
                      <div className="recent-name"><strong>{product.nome}</strong><span>{product.categoriaNome || "Sem categoria"} · {product.unidade}</span></div>
                      <strong className="recent-price">{currencyFormatter.format(product.preco)}</strong>
                    </div>
                  ))}
                </div>
              )}
            </div>
            <aside className="panel quick-panel">
              <div className="quick-badge"><Boxes size={21} /></div>
              <span className="eyebrow">ATALHOS</span>
              <h2>Organize seu catálogo</h2>
              <p>Cadastre novos itens ou organize seus produtos em categorias.</p>
              <Link to="/produtos" className="quick-link"><span><Package size={17} /> Gerenciar produtos</span><ArrowRight size={16} /></Link>
              <Link to="/categorias" className="quick-link"><span><Tags size={17} /> Gerenciar categorias</span><ArrowRight size={16} /></Link>
            </aside>
          </section>
        </>
      )}
    </>
  );
}
