# Cidade Atenta API

Backend MVP do aplicativo Cidade Atenta, construído com **FastAPI** e hospedado sobre o **Supabase** (Postgres + Auth + Storage).

## Projeto Supabase

- **Nome**: Cidade melhor
- **Project ID**: `ujbzfjthnyhrvudfrveu`
- **URL**: `https://ujbzfjthnyhrvudfrveu.supabase.co`
- **Região**: us-west-2

## Stack

| Componente | Tecnologia |
|---|---|
| Linguagem | Python 3.12 |
| Framework | FastAPI |
| Banco | Supabase Postgres |
| Auth | Supabase Auth (JWT) |
| Storage | Supabase Storage |
| Deploy | Docker / Uvicorn |
| Testes | Pytest |

## Arquitetura de Pastas

```
cidade-atenta-api/
├── app/
│   ├── api/
│   │   ├── dependencies.py       # Guards: get_current_user, require_operator, require_admin
│   │   └── v1/
│   │       ├── categories.py     # GET /api/v1/categories
│   │       ├── reports.py        # Endpoints cidadão
│   │       └── admin.py          # Endpoints admin/operador
│   ├── core/
│   │   ├── config.py             # Settings (Pydantic BaseSettings)
│   │   └── exceptions.py         # Erros padronizados
│   ├── schemas/                  # Pydantic models (in/out)
│   ├── services/                 # Regras de negócio
│   ├── repositories/             # Acesso ao banco
│   ├── integrations/supabase/    # client.py, auth.py, storage.py
│   ├── utils/protocol.py         # Gerador CA-YYYY-NNNNNN
│   └── main.py
├── tests/
├── Dockerfile
├── docker-compose.yml
├── requirements.txt
└── .env.example
```

## Como Executar Localmente

### 1. Pré-requisitos
- Python 3.12+
- Docker (opcional)
- Conta no Supabase com o projeto **"Cidade melhor"**

### 2. Configurar variáveis de ambiente

```bash
cp .env.example .env
```

Edite o `.env` com os valores reais do painel do Supabase:
- **SUPABASE_URL** → Project → Settings → API → Project URL
- **SUPABASE_ANON_KEY** → Project → Settings → API → anon public
- **SUPABASE_SERVICE_ROLE_KEY** → Project → Settings → API → service_role (secret!)
- **SUPABASE_JWT_SECRET** → Project → Settings → API → JWT Secret

### 3. Executar com Python puro

```bash
python -m venv venv
venv\Scripts\activate   # Windows
pip install -r requirements.txt
uvicorn app.main:app --reload --port 8000
```

### 4. Executar com Docker

```bash
docker-compose up --build
```

A API estará disponível em: `http://localhost:8000`
Docs (Swagger): `http://localhost:8000/docs` (apenas em DEBUG=true)

## Supabase Storage

Crie os dois buckets no painel do Supabase antes do primeiro upload:
1. **Settings → Storage → New Bucket**: `report-images` (público: sim)
2. **Settings → Storage → New Bucket**: `resolution-images` (público: sim)

## Endpoints da API

### Públicos / Cidadão

| Método | Rota | Autenticação |
|---|---|---|
| `GET` | `/api/v1/categories` | Não |
| `POST` | `/api/v1/reports` | Opcional (anônimo ok) |
| `GET` | `/api/v1/reports/my` | Sim (citizen) |
| `GET` | `/api/v1/reports/{id}` | Opcional |
| `GET` | `/api/v1/reports/public-map` | Não |
| `GET` | `/api/v1/reports/{id}/history` | Não |

### Admin / Operador

| Método | Rota | Papel |
|---|---|---|
| `GET` | `/api/v1/admin/reports` | operator+ |
| `GET` | `/api/v1/admin/reports/{id}` | operator+ |
| `PATCH` | `/api/v1/admin/reports/{id}/status` | operator+ |
| `POST` | `/api/v1/admin/reports/{id}/resolution-images` | operator+ |
| `POST` | `/api/v1/admin/reports/{id}/assign` | admin |
| `GET` | `/api/v1/admin/metrics/overview` | operator+ |

## Transições de Status

```
submitted → received → in_analysis → in_progress → resolved
```

Tentativas de transição inválida retornam `HTTP 400` com código `INVALID_STATUS_TRANSITION`.

## Exemplo de Request

```bash
# Criar ocorrência
curl -X POST http://localhost:8000/api/v1/reports \
  -F "category_id=<uuid>" \
  -F "description=Buraco na calçada principal" \
  -F "latitude=-10.9111" \
  -F "longitude=-37.0717" \
  -F "address=Rua Exemplo, 42" \
  -F "anonymous=false" \
  -F "images=@/path/to/foto.jpg"
```

## Executar Testes

```bash
pytest tests/ -v
```

## Exemplo de Resposta — Report

```json
{
  "id": "uuid",
  "protocol": "CA-2026-000001",
  "category_id": "uuid",
  "category_name": "Buraco na rua",
  "description": "Enorme buraco na pista",
  "status": "submitted",
  "latitude": -10.9111,
  "longitude": -37.0717,
  "address": "Rua Exemplo, 42",
  "anonymous": false,
  "created_at": "2026-03-19T18:00:00Z",
  "updated_at": "2026-03-19T18:00:00Z",
  "image_urls": ["https://cdn.supabase.co/..."],
  "resolution_image_urls": [],
  "status_history": [
    { "status": "submitted", "label": "Enviado", "changed_at": "2026-03-19T18:00:00Z", "note": null }
  ]
}
```

## Papéis e Permissões

| Role | Permissões |
|---|---|
| `citizen` | Criar ocorrência, listar as próprias, ver detalhe |
| `operator` | Listar todas, atualizar status, fazer upload de resolução |
| `admin` | Tudo acima + atribuir operadores e ver métricas |

> O `role` é definido na tabela `app_users`. Um trigger do Postgres cria automaticamente o perfil ao criar usuário no Supabase Auth.

## Banco de Dados (Supabase)

Tabelas criadas via migration (MCP):
- `app_users` — perfis e roles
- `categories` — categorias ativas
- `reports` — ocorrências
- `report_images` — imagens de relato e resolução
- `report_status_history` — histórico de status
- `operator_assignments` — atribuição de operadores

## Próximos Passos para Produção

1. **Row Level Security (RLS)** — Habilitar RLS nas tabelas e criar policies granulares no Supabase.
2. **Rate Limiting** — Aplicar `slowapi` ou middleware para limitar requisições por IP/usuário.
3. **Paginação Padronizada** — Adicionar `X-Total-Count` e `Link` headers para cursor pagination.
4. **Notificações Push** — Integrar FCM/APNs quando o status mudar.
5. **Geocoding Reverso** — Preencher `address` automaticamente a partir de lat/lng via Google Maps API.
6. **Caching** — Adicionar Redis para cachear `/categories` e `/public-map`.
7. **CI/CD** — Pipeline GitHub Actions: lint, testes, build Docker, deploy.
8. **Observabilidade** — Integrar OpenTelemetry + Sentry para traces e erros.
9. **Testes de Carga** — Usar Locust para validar capacidade antes do lançamento.
10. **Webhook** — Supabase Realtime ou webhooks para notificar frontend mobile em tempo real.
