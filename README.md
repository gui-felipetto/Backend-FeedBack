# Backend-FeedBack v2

Microserviço de feedbacks do portfólio pessoal construído em **Java 21 + Spring Boot 3**, aplicando **Clean Code**, **SOLID**, **Spring Security (JWT)**, **Spring Data JPA + Flyway (PostgreSQL)**, **Spring AI** (com fallback determinístico), **Rate Limiting** e testes automatizados com **JUnit 5**.

## Principais Recursos
- **Moderação de feedbacks:** envios públicos entram como `PENDING` e só aparecem no portfólio após aprovação (`APPROVED`) no painel admin.
- **Classificação inteligente (Spring AI + Strategy Pattern):** analisa categoria (`UI_UX`, `PERFORMANCE`, `CONTENT`, `BUG`, `SUGGESTION`, `GENERAL`) e sentimento (`POSITIVE`, `NEUTRAL`, `NEGATIVE`). Quando `AI_CLASSIFIER_ENABLED=false`, usa o classificador determinístico local sem custo de API.
- **Proteção contra spam:** rate limiting deslizante por IP no envio público (`429 Too Many Requests`).
- **Segurança:** validação stateless de JWT (`ROLE_ADMIN`) nas rotas `/api/v1/admin/**`, CORS configurável e zero credenciais hardcoded.
- **Observabilidade & Docs:** Actuator (`/actuator/health`), OpenAPI 3 / Swagger UI (`/swagger-ui.html`) e erros padronizados RFC 7807 (`ProblemDetail`).

## Como executar localmente

### Com perfil `dev` (H2 em memória, sem precisar de PostgreSQL)
```bash
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

### Com PostgreSQL (produção / Docker)
Copie `.env.example` para `.env`, ajuste as variáveis e execute:
```bash
mvn spring-boot:run
```

### Testes automatizados
```bash
mvn clean verify
```

## Endpoints principais
| Método | Rota | Acesso | Descrição |
|---|---|---|---|
| `GET` | `/api/v1/feedbacks` | Público | Lista feedbacks aprovados (paginado) |
| `POST` | `/api/v1/feedbacks` | Público (rate-limited) | Envia novo feedback (`PENDING`) |
| `GET` | `/api/v1/feedbacks/stats` | Público | Estatísticas agregadas (consumido via OpenFeign) |
| `GET` | `/api/v1/admin/feedbacks` | `ROLE_ADMIN` | Lista feedbacks por status |
| `PATCH` | `/api/v1/admin/feedbacks/{id}/status` | `ROLE_ADMIN` | Aprova ou rejeita feedback |
| `DELETE` | `/api/v1/admin/feedbacks/{id}` | `ROLE_ADMIN` | Remove feedback |
