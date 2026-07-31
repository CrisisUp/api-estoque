# API Estoque

<p align="center">
  <a href="https://hub.docker.com/r/dockercris01/api-estoque">
    <img src="https://img.shields.io/docker/pulls/dockercris01/api-estoque?label=Docker%20Pulls" alt="Docker Pulls" />
    <img src="https://img.shields.io/docker/stars/dockercris01/api-estoque" alt="Docker Stars" />
    <img src="https://img.shields.io/docker/image-size/dockercris01/api-estoque/latest?label=Image%20Size" alt="Docker Image Size" />
  </a>
  <a href="https://github.com/CrisisUp/api-estoque">
    <img src="https://img.shields.io/github/last-commit/CrisisUp/api-estoque" alt="Último commit" />
  </a>
</p>

Sistema de controle de estoque com gerenciamento de produtos, categorias, fornecedores e movimentações.

## Stack

| Tecnologia | Versão |
|------------|--------|
| Java | 25 |
| Spring Boot | 4.0.6 |
| Spring Security | JWT (Auth0 java-jwt 4.5) |
| Spring Data JPA | Hibernate |
| PostgreSQL | 17+ |
| OpenAPI / Swagger | Springdoc 3.0.3 |
| Build | Maven |
| Testes | JUnit 5 + Mockito + MockMvc |

---

## Pré-requisitos

- **Java 25+**
- **Maven** (ou usar o wrapper `./mvnw`)
- **PostgreSQL** rodando

---

## Configuração

### 1. Banco de dados

Crie um banco PostgreSQL:

```sql
CREATE DATABASE apiestoque;
```

### 2. Variáveis de ambiente (opcional — valores padrão funcionam)

| Variável | Default | Descrição |
|----------|---------|-----------|
| `DB_URL` | `jdbc:postgresql://127.0.0.1:5433/apiestoque` | URL do banco |
| `DB_USER` | `postgres` | Usuário do banco |
| `DB_PASSWORD` | `postgres` | Senha do banco |
| `JWT_SECRET` | **🔴 Obrigatória** | Chave para assinar tokens JWT (**mínimo 32 caracteres** — validado no startup) |
| `JWT_ISSUER` | `api-estoque` | Emissor do token |
| `CORS_ALLOWED_ORIGINS` | `http://localhost:5173,http://localhost:3000,http://localhost:8080` | Origens permitidas (separadas por vírgula) |
| `SERVER_PORT` | `8080` | Porta da aplicação |

> ⚠️ **Produção:** `JWT_SECRET` é **obrigatória** e deve ter **no mínimo 32 caracteres** — a aplicação não inicia caso contrário.

### 3. `application.yaml`

```yaml
spring:
  datasource:
    url: ${DB_URL:jdbc:postgresql://127.0.0.1:5433/apiestoque}
    username: ${DB_USER:postgres}
    password: ${DB_PASSWORD:postgres}
  jpa:
    hibernate:
      ddl-auto: validate   # ⬅ Flyway gerencia o schema
  flyway:
    enabled: true
    locations: classpath:db/migration

jwt:
  secret: ${JWT_SECRET}     # ⬅ Obrigatória — sem fallback!

cors:
  allowed-origins: ${CORS_ALLOWED_ORIGINS:http://localhost:3000,http://localhost:8080}

server:
  port: ${SERVER_PORT:8080}
```

---

## Executando

```bash
# Compilar
./mvnw clean compile

# Executar testes
./mvnw test

# Rodar aplicação
./mvnw spring-boot:run
```

Acesse: [http://localhost:8080](http://localhost:8080)
Swagger: [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)

---

## 🐳 Rodando com Docker (recomendado)

A imagem pública está no Docker Hub: **`dockercris01/api-estoque`**.

| Tag | Descrição |
|-----|-----------|
| `latest` | Última versão estável |
| `v1.0.0` | Release 1.0.0 |

> O `docker-compose.yml` do repositório já sobe **Postgres + app** com dados de demonstração e usuário `admin`/`admin` — sem precisar instalar Java, Maven, Node ou PostgreSQL.

```bash
# 1. (Windows) definir a chave JWT — obrigatória, mínimo 32 caracteres
set JWT_SECRET=sua-chave-secreta-com-mais-de-32-caracteres

# 2. Subir o sistema completo
docker compose up

# 3. Acessar
#    http://localhost:8080            (API / Swagger)
#    http://localhost:5173            (frontend, se rodar com npm run dev)
```

**Dados demo** (criados automaticamente): 4 categorias, 4 fornecedores, 10 produtos e 18 movimentações — perfeito para explorar o sistema.

### Build local (desenvolvedores)

Para buildar a imagem a partir do código fonte:

```bash
docker compose -f docker-compose.build.yml build
docker compose -f docker-compose.build.yml up
```

### Publicar a imagem no Docker Hub

```bash
docker login
docker tag dockercris01/api-estoque:latest dockercris01/api-estoque:latest
docker push dockercris01/api-estoque:latest
```

---

## Executando (modo desenvolvimento)

### Autenticação

| Método | Rota | Descrição | Auth |
|--------|------|-----------|------|
| `POST` | `/auth/login` | Login — retorna JWT (com rate limiting: 5 tentativas / 15 min por IP+usuário) | ❌ |
| `POST` | `/auth/register` | Criar usuário (nasce como **VIEWER**) | ✅ ADMIN |

```bash
curl -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin"}'
```

> ℹ️ **Desenvolvimento (profile `dev`):** usuário `admin` / senha `admin`, criado via seed do Flyway.
> **Produção:** o seed NÃO roda — crie o usuário via `/auth/register` (apenas um ADMIN existente pode criar usuários) ou insira diretamente no banco.
> 🔒 O registro ignora o campo `role` do cliente: **todo novo usuário nasce como VIEWER** (somente leitura). Promoção a ADMIN é manual.

---

### Produtos

| Método | Rota | Descrição | Auth |
|--------|------|-----------|------|
| `GET` | `/products` | Listar produtos (paginado, `?search=` filtra por nome/SKU) | ❌ |
| `GET` | `/products/{id}` | Buscar por ID | ❌ |
| `GET` | `/products/{id}/stock` | Consultar estoque | ❌ |
| `POST` | `/products` | Criar produto | ✅ |
| `PUT` | `/products/{id}` | Atualizar produto (mudança de quantidade gera movimentação de ajuste) | ✅ |
| `DELETE` | `/products/{id}` | Excluir produto | ✅ |

```bash
# Criar (autenticado)
curl -X POST http://localhost:8080/products \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <token>" \
  -d '{"name":"Teclado Mecânico","sku":"TEC-001","price":199.90,"quantity":10}'

# Listar (público)
curl http://localhost:8080/products?page=0&size=10
```

---

### Categorias

| Método | Rota | Descrição | Auth |
|--------|------|-----------|------|
| `GET` | `/categories` | Listar categorias | ❌ |
| `GET` | `/categories/{id}` | Buscar por ID | ❌ |
| `POST` | `/categories` | Criar categoria | ✅ |
| `PUT` | `/categories/{id}` | Atualizar categoria | ✅ |
| `DELETE` | `/categories/{id}` | Excluir categoria | ✅ |

```bash
curl -X POST http://localhost:8080/categories \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <token>" \
  -d '{"name":"Periféricos"}'
```

---

### Fornecedores

| Método | Rota | Descrição | Auth |
|--------|------|-----------|------|
| `GET` | `/suppliers` | Listar fornecedores | ❌ |
| `GET` | `/suppliers/{id}` | Buscar por ID | ❌ |
| `POST` | `/suppliers` | Criar fornecedor | ✅ |
| `PUT` | `/suppliers/{id}` | Atualizar fornecedor | ✅ |
| `DELETE` | `/suppliers/{id}` | Excluir fornecedor | ✅ |

```bash
curl -X POST http://localhost:8080/suppliers \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <token>" \
  -d '{"name":"Tech Supply","cnpj":"11222333000181"}'
```

> O CNPJ é validado com dígitos verificadores (formato: 14 dígitos numéricos).

---

### Movimentações

| Método | Rota | Descrição | Auth |
|--------|------|-----------|------|
| `GET` | `/movements` | Listar movimentações paginadas (filtro `?productId=`, `?page=`, `?size=`) | ❌ |
| `POST` | `/movements` | Criar movimentação (ENTRY / EXIT) | ✅ |

```bash
# Entrada de estoque
curl -X POST http://localhost:8080/movements \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <token>" \
  -d '{"productId":"<uuid>","type":"ENTRY","quantity":10,"reason":"Compra"}'

# Saída de estoque
curl -X POST http://localhost:8080/movements \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <token>" \
  -d '{"productId":"<uuid>","type":"EXIT","quantity":2,"reason":"Venda"}'
```

> A saída de estoque usa **lock pessimista** (`SELECT ... FOR UPDATE`) para evitar race conditions.

---

## Tratamento de Erros

| Status | Significado |
|--------|-------------|
| `200 OK` | Sucesso |
| `201 Created` | Recurso criado |
| `204 No Content` | Recurso excluído |
| `400 Bad Request` | Validação falhou / estoque insuficiente / JSON malformado / parâmetro inválido |
| `401 Unauthorized` | Credenciais inválidas |
| `403 Forbidden` | Sem permissão (ex.: registro sem ADMIN, escrita com VIEWER) |
| `404 Not Found` | Recurso não encontrado |
| `409 Conflict` | Registro duplicado (SKU, CNPJ) / lock otimista |
| `429 Too Many Requests` | Rate limit de login excedido |
| `500 Internal Server Error` | Erro inesperado (logado) |

Resposta de erro padrão:

```json
{
  "error": "Produto não encontrado"
}
```

---

## Estrutura do Projeto

```
src/main/java/dev/cristiano/estoque/
├── config/              # Segurança, JWT, CORS
├── controller/          # Endpoints REST
│   ├── advice/          # GlobalExceptionHandler
│   └── dto/             # Request/Response records
├── domain/              # Entidades JPA
├── exception/           # Exceções de negócio
├── repository/          # Spring Data JPA
├── service/
│   ├── dto/             # Service command records
│   └── impl/            # Implementações
└── validation/          # @CNPJ annotation + validator
```

---

## Testes

```bash
./mvnw test
```

**100 testes** — 16 classes de teste (unit + integração SpringBootTest + H2):
- Controllers (Auth, Product, Category, Supplier, Movement) — CRUD, validação, rate limit, autorização
- Services (Product, Category, Supplier, Movement) — regras de negócio, ajuste automático de estoque
- Integração (Auth, Movement, Product) — fluxos reais com H2 em modo PostgreSQL
- `CNPJValidatorTest` — validação de CNPJ
- `GlobalExceptionHandlerTest` — mapeamento de erros HTTP

---

## Produção — Checklist

- [x] `UserDetailsService` com banco de usuários (JPA + seed admin apenas no profile `dev`)
- [x] `JWT_SECRET` como variável de ambiente obrigatória (valida ≥32 caracteres)
- [x] `/auth/register` protegido: apenas ADMIN cria usuários, e todo novo usuário nasce VIEWER
- [x] Rate limiting no login (5 tentativas / 15 min por IP+usuário)
- [x] `/actuator/**` protegido (apenas `health` e `info` públicos)
- [x] CORS restrito: configurado via `cors.allowed-origins`
- [x] `spring.jpa.show-sql: false` (perfil prod)
- [x] Flyway migrações (em vez de `ddl-auto: update`)
- [ ] Configurar perfis Spring (`application-prod.yaml`)
- [x] Dockerfile + docker-compose
- [x] Logging estruturado (Logstash Logback)
- [x] Health checks (`/actuator/health`)