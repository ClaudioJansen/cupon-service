# cupon-service

API REST para cadastro e gestão de cupons, com regras de negócio para criação (código normalizado, valor mínimo de desconto, data de expiração) e exclusão lógica (soft delete).

## Stack

- **Java 17**
- **Spring Boot 3.3**
- **Spring Data JPA** + **H2** (banco em memória)
- **SpringDoc OpenAPI** (Swagger)
- **Docker** / **Docker Compose**

## Pré-requisitos

- Java 17+
- Maven 3.8+
- (Opcional) Docker e Docker Compose, para rodar em container

## Como rodar

### Local (Maven)

```bash
mvn spring-boot:run
```

A aplicação sobe em **http://localhost:8080**.

### Docker

```bash
docker compose up --build
```

A API fica disponível em **http://localhost:8080**.

## API

| Método   | Endpoint        | Descrição                    |
|----------|-----------------|------------------------------|
| `POST`   | `/coupon`       | Cria um cupom                |
| `GET`    | `/coupon/{id}`  | Busca cupom por ID           |
| `DELETE` | `/coupon/{id}`  | Remove cupom (soft delete)   |

- **Health check:** `GET /api/status` — confirma que a aplicação está no ar.

### Exemplo — criar cupom

```bash
curl -X POST http://localhost:8080/coupon \
  -H "Content-Type: application/json" \
  -d '{
    "code": "PROMO-1",
    "description": "Desconto de 10%",
    "discountValue": 1.5,
    "expirationDate": "2026-12-31T23:59:59Z",
    "published": false
  }'
```

O código é normalizado (sem caracteres especiais, 6 caracteres). Ex.: `PROMO-1` → `PROMO1`.

## Documentação interativa (Swagger)

- **Swagger UI:** http://localhost:8080/swagger-ui.html  
- **OpenAPI JSON:** http://localhost:8080/api-docs  

## H2 Console

Banco em memória com console web:

- **URL:** http://localhost:8080/h2-console  
- **JDBC URL:** `jdbc:h2:mem:cupondb`  
- **User:** `sa`  
- **Password:** (deixe em branco)  

## Regras de negócio (resumo)

- **Criação:** `code`, `description`, `discountValue` e `expirationDate` obrigatórios; código normalizado em 6 caracteres alfanuméricos; desconto mínimo 0,5; data de expiração não pode ser no passado; cupom pode ser criado já publicado.
- **Exclusão:** soft delete (dados mantidos no banco); não é possível deletar um cupom já deletado.

## Testes

```bash
mvn test
```

Relatório de cobertura (JaCoCo) em `target/site/jacoco/index.html` após `mvn test`.
