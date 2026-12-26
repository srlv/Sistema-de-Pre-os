import { useState, type FormEvent } from "react";
import { ArrowRight, Boxes, CircleAlert, LoaderCircle, LockKeyhole } from "lucide-react";
import { useAuth } from "../hooks/useAuth";
import { getErrorMessage } from "../utils/errors";

export default function LoginPage() {
  const { login } = useAuth();
  const [username, setUsername] = useState("");
  const [password, setPassword] = useState("");
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setError("");
    setLoading(true);
    try {
      await login(username.trim(), password);
    } catch (cause) {
      setError(getErrorMessage(cause, "Usuário ou senha incorretos."));
    } finally {
      setLoading(false);
    }
  }

  return (
    <main className="login-page">
      <section className="login-card">
        <div className="login-brand">
          <div className="brand-mark"><Boxes size={22} strokeWidth={2.2} /></div>
          <div><strong>Preço<span>Claro</span></strong><small>GESTÃO DE CATÁLOGO</small></div>
        </div>
        <div className="login-title">
          <div className="login-lock"><LockKeyhole size={19} /></div>
          <span className="eyebrow">ACESSO RESTRITO</span>
          <h1>Entre no seu painel</h1>
          <p>Use as credenciais administrativas configuradas para este sistema.</p>
        </div>
        <form className="login-form" onSubmit={handleSubmit}>
          <label className="field">
            <span>Usuário</span>
            <input autoComplete="username" autoFocus value={username} onChange={(event) => setUsername(event.target.value)} required />
          </label>
          <label className="field">
            <span>Senha</span>
            <input type="password" autoComplete="current-password" value={password} onChange={(event) => setPassword(event.target.value)} required />
          </label>
          {error && <p className="login-error" role="alert"><CircleAlert size={16} />{error}</p>}
          <button className="button button-primary login-submit" type="submit" disabled={loading}>
            {loading ? <LoaderCircle className="spin" size={17} /> : null}
            {loading ? "Verificando..." : "Entrar"}
            {!loading && <ArrowRight size={16} />}
          </button>
        </form>
        <p className="login-security"><LockKeyhole size={13} /> Acesso protegido · as credenciais não são salvas neste dispositivo</p>
      </section>
    </main>
  );
}
