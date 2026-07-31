# API Estoque

Sistema de controle de estoque com gerenciamento de produtos, categorias, fornecedores e movimentações.

## Stack

| Tecnologia | Versão |
|------------|--------|
| Java | 21 |
| Spring Boot | 4.0.6 |
| Spring Security | JWT (Auth0 java-jwt 4.5) |
| Spring Data JPA | Hibernate |
| PostgreSQL | 17+ |
| OpenAPI / Swagger | Springdoc 3.0.3 |
| Build | Maven |
| Testes | JUnit 5 + Mockito + MockMvc |

---

## Pré-requisitos

- **Java 21+**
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
| `JWT_SECRET` | **🔴 Obrigatória** | Chave para assinar tokens JWT (mínimo 32 caracteres) |
| `JWT_ISSUER` | `api-estoque` | Emissor do token |
| `CORS_ALLOWED_ORIGINS` | `http://localhost:3000,http://localhost:8080` | Origens permitidas (separadas por vírgula) |
| `SERVER_PORT` | `8080` | Porta da aplicação |

> ⚠️ **Produção:** `JWT_SECRET` é **obrigatória**. O sistema não inicia sem ela. Use uma chave de no mínimo 32 caracteres.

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

## Endpoints

### Autenticação

| Método | Rota | Descrição | Auth |
|--------|------|-----------|------|
| `POST` | `/auth/login` | Login — retorna JWT | ❌ |

```bash
curl -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin"}'
```

> ℹ️ **Desenvolvimento:** usuário `admin` / senha `admin`.
> **Produção:** implementar `UserDetailsService` com banco de usuários.

---

### Produtos

| Método | Rota | Descrição | Auth |
|--------|------|-----------|------|
| `GET` | `/products` | Listar produtos (paginado) | ❌ |
| `GET` | `/products/{id}` | Buscar por ID | ❌ |
| `GET` | `/products/{id}/stock` | Consultar estoque | ❌ |
| `POST` | `/products` | Criar produto | ✅ |
| `PUT` | `/products/{id}` | Atualizar produto | ✅ |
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
| `GET` | `/movements` | Listar movimentações (filtro opcional `?productId=`) | ❌ |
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
| `400 Bad Request` | Validação falhou / estoque insuficiente |
| `401 Unauthorized` | Token ausente ou inválido |
| `404 Not Found` | Recurso não encontrado |
| `409 Conflict` | Registro duplicado (SKU, CNPJ) |
| `500 Internal Server Error` | Erro inesperado |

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

**16 testes** — 5 classes de teste:
- `CategoryControllerTest` — CRUD categorias
- `MovementControllerTest` — listagem movimentações
- `ProductControllerTest` — CRUD produtos + estoque
- `SupplierControllerTest` — CRUD fornecedores
- `CategoryServiceImplTest` — service de categorias

---

## Produção — Checklist

- [x] `UserDetailsService` com banco de usuários (JPA + Flyway seed)
- [x] `JWT_SECRET` como variável de ambiente obrigatória
- [x] CORS restrito: configurado via `cors.allowed-origins`
- [x] `spring.jpa.show-sql: false` (perfil prod)
- [x] Flyway migrações (em vez de `ddl-auto: update`)
- [ ] Configurar perfis Spring (`application-prod.yaml`)
- [x] Dockerfile + docker-compose
- [x] Logging estruturado (Logstash Logback)
- [x] Health checks (`/actuator/health`)