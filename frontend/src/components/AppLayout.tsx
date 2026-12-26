import { useState } from "react";
import { NavLink, Outlet, useLocation } from "react-router-dom";
import { Boxes, ChartNoAxesCombined, LogOut, Menu, PackageSearch, Tags, X } from "lucide-react";
import { useAuth } from "../hooks/useAuth";

const navigation = [
  { to: "/", label: "Visão geral", icon: ChartNoAxesCombined, end: true },
  { to: "/produtos", label: "Produtos", icon: PackageSearch },
  { to: "/categorias", label: "Categorias", icon: Tags },
];

export default function AppLayout() {
  const [menuOpen, setMenuOpen] = useState(false);
  const location = useLocation();
  const { logout } = useAuth();

  const closeMenu = () => setMenuOpen(false);

  return (
    <div className="app-shell">
      {menuOpen && <button className="sidebar-backdrop" aria-label="Fechar navegação" onClick={closeMenu} />}
      <aside className={`sidebar ${menuOpen ? "sidebar-open" : ""}`}>
        <div className="brand">
          <div className="brand-mark"><Boxes size={22} strokeWidth={2.2} /></div>
          <div>
            <strong>Preço<span>Claro</span></strong>
            <small>GESTÃO DE CATÁLOGO</small>
          </div>
          <button className="mobile-close" onClick={closeMenu} aria-label="Fechar menu"><X size={19} /></button>
        </div>

        <div className="nav-caption">ESPAÇO DE TRABALHO</div>
        <nav className="side-nav" aria-label="Navegação principal">
          {navigation.map(({ to, label, icon: Icon, end }) => (
            <NavLink
              key={to}
              to={to}
              end={end}
              onClick={closeMenu}
              className={({ isActive }) => `nav-link ${isActive ? "nav-link-active" : ""}`}
            >
              <Icon size={19} strokeWidth={1.9} />
              <span>{label}</span>
              {location.pathname === to && <span className="nav-indicator" />}
            </NavLink>
          ))}
        </nav>

        <div className="sidebar-bottom">
          <div className="sidebar-note">
            <div className="note-icon"><Boxes size={17} /></div>
            <p>Seu catálogo, organizado e sempre à mão.</p>
          </div>
          <span className="sidebar-version">SISTEMA DE PREÇOS · WEB</span>
        </div>
      </aside>

      <div className="main-column">
        <header className="topbar">
          <button className="mobile-menu" onClick={() => setMenuOpen(true)} aria-label="Abrir menu">
            <Menu size={21} />
          </button>
          <div className="breadcrumbs">Sistema <span>/</span> <strong>{navigation.find((item) => item.to === location.pathname)?.label || "Página"}</strong></div>
          <div className="topbar-actions">
            <div className="topbar-status"><span className="status-dot" /> Sessão protegida</div>
            <button type="button" className="logout-button" onClick={logout}><LogOut size={15} /><span>Sair</span></button>
          </div>
        </header>
        <main className="page-content"><Outlet /></main>
      </div>
    </div>
  );
}
