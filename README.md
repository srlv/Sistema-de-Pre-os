# Sistema de Preços

Aplicação web para organizar categorias e manter um catálogo de produtos e preços. O frontend e a API são independentes; a API persiste os dados em PostgreSQL e executa as migrações Flyway na inicialização.

## Tecnologias e arquitetura

- **Frontend:** React 19, Vite, TypeScript, Tailwind CSS, Axios e React Router 7.
- **Backend:** Java 21, Spring Boot 3.5, Spring Web, Spring Data JPA/Hibernate, Bean Validation e Maven.
- **Banco:** PostgreSQL com migrações versionadas pelo Flyway.
- **Deploy:** frontend estático na Vercel, API Docker no Render e PostgreSQL no Neon.

```text
frontend/                         React SPA e cliente da API
  src/components/                 Navegação, formulários, tabelas, diálogos e estados
  src/pages/                      Visão geral, produtos e categorias
  src/services/                   Cliente Axios e operações REST
  src/hooks/                      Carregamento de recursos
  src/contexts/                    Notificações globais
  src/types/                       Contratos TypeScript da API
  src/utils/                       Formatação e mensagens de erro
backend/
  src/main/java/.../controller/    Endpoints REST
  src/main/java/.../service/       Regras de negócio
  src/main/java/.../repository/    Persistência JPA
  src/main/java/.../entity/        Entidades PostgreSQL
  src/main/java/.../dto/           Contratos de entrada e saída
  src/main/java/.../config/        CORS e configurações
  src/main/resources/db/migration/ Migrações Flyway
  src/test/                        Testes de integração da API
  scripts/                         Exportação SQLite somente leitura
compose.yaml                       PostgreSQL local opcional
render.yaml                        Blueprint do backend no Render
frontend/vercel.json               Fallback SPA para React Router
```

O preço é persistido como `NUMERIC` e representado por `BigDecimal`. Os IDs antigos, o campo `ativo`, a unidade e a chave estrangeira são preservados na exportação/importação. Produtos legados sem categoria podem continuar sem categoria no banco; os formulários novos exigem categoria. Categorias em uso não podem ser excluídas: a API responde `409 Conflict` em vez de apagar ou desvincular produtos silenciosamente.

## Pré-requisitos

- JDK 21 e Maven 3.9 ou superior.
- Node.js 20 ou superior e npm.
- PostgreSQL local (ou uma instância Neon).
- Docker Desktop apenas se quiser iniciar o PostgreSQL local via Compose.
- Python 3 apenas para exportar dados do SQLite legado.
- `psql` apenas para importar o CSV exportado.

## Configuração local

### PostgreSQL local com Docker (opcional)

Na raiz do repositório, copie `.env.example` para `.env` e substitua `POSTGRES_PASSWORD` e `DB_PASSWORD` por uma senha local. O arquivo `.env` é ignorado pelo Git.

```powershell
Copy-Item .env.example .env
docker compose up -d postgres
```

O volume `sistema-precos-postgres` mantém os dados do PostgreSQL entre reinicializações. Para usar PostgreSQL instalado ou Neon, não é necessário iniciar o Compose.

### Backend

Configure as variáveis no terminal que executará o Maven. `DB_URL` deve ser uma URL JDBC.

```powershell
$env:DB_URL = "jdbc:postgresql://localhost:5432/sistema_precos"
$env:DB_USERNAME = "sistema_precos"
$env:DB_PASSWORD = "senha-local"
$env:CORS_ALLOWED_ORIGINS = "http://localhost:5173"
$env:APP_ADMIN_USERNAME = "admin"
$env:APP_ADMIN_PASSWORD = "uma-senha-local-forte"
mvn -f backend\pom.xml spring-boot:run
```

A API inicia em `http://localhost:8080`. Flyway cria o esquema e as quatro categorias padrão na primeira inicialização. O Hibernate valida o esquema, mas não o modifica (`ddl-auto=validate`). A porta de produção é lida de `PORT`, com padrão `8080`.

### Frontend

```powershell
Copy-Item frontend\.env.example frontend\.env.local
Push-Location frontend
npm ci
npm run dev
Pop-Location
```

Abra `http://localhost:5173`. `frontend\.env.local` deve apontar para `VITE_API_URL=http://localhost:8080/api`. Variáveis `VITE_*` são incorporadas ao bundle público; não coloque segredos nelas.

### Variáveis de ambiente

| Variável | Onde | Descrição |
|---|---|---|
| `DB_URL` | Backend | URL JDBC completa, por exemplo `jdbc:postgresql://host:5432/db?sslmode=require` |
| `DB_USERNAME` | Backend | Usuário do PostgreSQL |
| `DB_PASSWORD` | Backend | Senha do PostgreSQL |
| `PORT` | Backend/Render | Porta HTTP; definida pelo Render em produção |
| `CORS_ALLOWED_ORIGINS` | Backend | Origens exatas separadas por vírgula, sem caminho final |
| `APP_ADMIN_USERNAME` | Backend | Usuário administrativo único da aplicação |
| `APP_ADMIN_PASSWORD` | Backend | Senha administrativa; armazenada em hash BCrypt pelo backend |
| `VITE_API_URL` | Frontend/Vercel | URL base da API, incluindo `/api` |
| `POSTGRES_DB` | Compose | Nome do banco local |
| `POSTGRES_USER` | Compose | Usuário local |
| `POSTGRES_PASSWORD` | Compose | Senha local |

Os exemplos no repositório contêm apenas valores de desenvolvimento/placeholders. Nunca use essas senhas em serviços publicados.

## Autenticação e segurança

A API exige autenticação HTTP Basic com um único usuário administrativo configurado por `APP_ADMIN_USERNAME` e `APP_ADMIN_PASSWORD`; a senha é mantida em hash BCrypt. O frontend solicita o login, mantém as credenciais somente em memória durante a sessão da página e envia o cabeçalho `Authorization` à API. Apenas `/actuator/health` e as requisições CORS `OPTIONS` são públicas. Em produção, use HTTPS (fornecido pelo Render) e uma senha forte guardada nas variáveis do serviço. Não coloque credenciais em `VITE_*`: os valores do frontend são públicos.

Esse modelo atende um único operador compartilhado; não fornece múltiplas contas, permissões por usuário, trilha de auditoria, recuperação de senha ou limitação de tentativas. Se esses requisitos forem necessários, implemente gestão de identidade e proteção contra tentativas abusivas antes de uso multiusuário. CORS limita origens de navegador, mas não substitui autenticação.

## API REST

Todos os recursos ficam sob `/api`:

| Método | Rota | Operação |
|---|---|---|
| `GET` | `/api/produtos?search=arroz&categoriaId=1` | Lista e filtra por nome e/ou categoria |
| `GET` | `/api/produtos/{id}` | Consulta um produto |
| `POST` | `/api/produtos` | Cadastra produto |
| `PUT` | `/api/produtos/{id}` | Atualiza produto |
| `DELETE` | `/api/produtos/{id}` | Exclui produto |
| `GET` | `/api/categorias` | Lista categorias |
| `POST` | `/api/categorias` | Cadastra categoria |
| `PUT` | `/api/categorias/{id}` | Atualiza categoria |
| `DELETE` | `/api/categorias/{id}` | Exclui categoria sem produtos associados |
| `GET` | `/actuator/health` | Health check usado pelo Render |

Exemplo de criação de produto:

```json
{
  "nome": "Arroz",
  "preco": 7.99,
  "unidade": "KG",
  "categoriaId": 1
}
```

Erros de validação retornam `400`, recursos inexistentes `404`, conflitos de integridade `409` e exclusões bem-sucedidas `204`. O corpo de erro contém `message` e, para validação, `fieldErrors`.

## Migração de dados do SQLite

O aplicativo antigo usava `precos.db` relativo ao diretório de execução. Esse arquivo é ignorado pelo Git e não estava presente no workspace durante a análise; confira o computador/instalação onde o desktop foi usado. **A exportação abre o banco original em modo somente leitura e não o altera.** Faça backup do arquivo antes como precaução operacional.

1. Localize o `precos.db` original e escolha um diretório de saída novo.
2. Gere CSVs e um roteiro psql:

   ```powershell
   py -3 backend\scripts\export_sqlite.py `
     --database "C:\caminho\para\precos.db" `
     --output ".\sqlite-export"
   ```

   O roteiro preserva IDs, preços, unidades, vínculos e valores `ativo`/`inativo`. Ele não substitui arquivos existentes no diretório de saída.
3. Crie um PostgreSQL **novo e exclusivo para a migração** e inicie a API uma vez para o Flyway aplicar `V1`. O roteiro só prossegue se `produto` estiver vazia e `categoria` contiver apenas as quatro categorias semeadas pelo Flyway (ou estiver vazia). Se o destino não cumprir essas condições, a transação é cancelada sem apagar registros existentes.
4. Configure `NEON_PSQL_URL` com a URL de conexão PostgreSQL fornecida pelo Neon (formato `postgresql://...`, não JDBC) e execute o importador gerado:

   ```powershell
   $env:NEON_PSQL_URL = "postgresql://usuario:senha@host/banco?sslmode=require"
   psql $env:NEON_PSQL_URL -v ON_ERROR_STOP=1 -f .\sqlite-export\import.psql
   ```

   O arquivo `import.psql` remove somente as categorias padrão do banco novo dentro da transação, importa os CSVs e ajusta as sequências para continuar após os IDs preservados. **Não execute contra um banco que já tenha produtos/categorias próprios.**
5. Confira as contagens no PostgreSQL e compare com as contagens exibidas pelo exportador antes de apontar o frontend ao novo sistema.

O banco SQLite de origem nunca é usado pela aplicação nova nem alterado pelo exportador. Se o schema local tiver sido customizado, revise as colunas antes de importar; o exportador interrompe a execução se faltarem os campos esperados.

## Testes

Na raiz:

```powershell
mvn -f backend\pom.xml test
Push-Location frontend
npm ci
$env:VITE_API_URL = "http://localhost:8080/api"
npm run build
Pop-Location
```

Os testes do backend usam H2 em perfil isolado e exercitam o ciclo REST de produtos, pesquisa, filtro, validação, operações de categorias, autenticação, CORS e contrato de produto legado sem categoria. As migrações PostgreSQL e a conexão de produção devem ser verificadas contra um PostgreSQL real ao configurar Neon; não é possível validar credenciais externas sem elas.

O build de produção do frontend exige `VITE_API_URL`; isso evita publicar acidentalmente uma aplicação configurada para chamar `localhost`.

## Publicação

### Neon (PostgreSQL)

1. Crie um projeto e um banco no Neon. Guarde usuário, senha, host e nome do banco fora do repositório.
2. Use a conexão TLS do Neon. No Render, configure `DB_URL` como JDBC, por exemplo `jdbc:postgresql://<host-neon>:5432/<database>?sslmode=require`; configure `DB_USERNAME` e `DB_PASSWORD` em variáveis separadas.
3. O Flyway aplica migrações versionadas na inicialização da API. O Hibernate não cria nem altera tabelas.
4. Confira os limites, suspensão/retomada e cotas vigentes do plano gratuito do Neon antes de produção; não trate o plano gratuito como capacidade ou disponibilidade ilimitada.

### Render (backend)

O [`render.yaml`](./render.yaml) define serviço Docker, health check e variáveis não sincronizadas para segredos.

1. Conecte o repositório GitHub ao Render e crie o Web Service a partir do Blueprint.
2. Confirme o caminho Docker `backend/Dockerfile` e o contexto de build na raiz.
3. Em **Environment**, configure `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `CORS_ALLOWED_ORIGINS`, `APP_ADMIN_USERNAME` e `APP_ADMIN_PASSWORD`. Para CORS, use a origem exata da Vercel, como `https://seu-projeto.vercel.app`, sem barra ou rota. Inclua `http://localhost:5173` apenas se ainda precisar do frontend local. Defina uma senha longa e exclusiva.
4. O Render fornece `PORT`; o Spring usa essa variável. O health check consulta `/actuator/health`.
5. Depois do deploy, aguarde `/actuator/health` retornar `UP` e copie a URL pública do serviço.

Os serviços gratuitos do Render podem suspender após inatividade e ter cold start, recursos e disponibilidade limitados. Isso afeta a primeira requisição e não substitui um plano com SLA.

### Vercel (frontend)

1. Importe o mesmo repositório no Vercel e defina **Root Directory** como `frontend`.
2. Use `npm run build` como build e `dist` como diretório de saída.
3. Configure `VITE_API_URL` como `https://<servico-render>.onrender.com/api`.
4. Publique o projeto. O [`vercel.json`](./frontend/vercel.json) reencaminha rotas da SPA para o frontend.
5. Adicione a origem de produção da Vercel a `CORS_ALLOWED_ORIGINS` no Render e faça novo deploy da API.

Integração GitHub, criação de contas/projetos, fornecimento das credenciais do Neon e configuração final dos domínios são ações externas que precisam ser feitas nas respectivas contas. Nenhum segredo de produção deve ser adicionado ao Git ou ao bundle do frontend.
