# Delivery Restaurante — Microserviços

Sistema REST de delivery com autenticação JWT e gerenciamento de clientes, pedidos e entregas.

## Arquitetura e Stack
* **Core:** Java 17, Spring Boot 2.7.18, Spring Cloud 2021.0.9, Maven
* **Banco de Dados:** Firebird + Spring Data JPA / Hibernate (H2 para testes)
* **Segurança:** Spring Security + JWT (JJWT 0.11.5)
* **Documentação e Testes:** OpenAPI 3 / Swagger UI, JUnit 5, Mockito, JaCoCo
* **Infraestrutura:** Docker Compose

> **Nota de arquitetura:** Cada microserviço é uma aplicação Maven independente com banco Firebird próprio. O `api-gateway` atua apenas como roteador; cada serviço de negócio valida o token JWT de forma independente.

## Pré-requisitos
* JDK 17 e Maven 3.8+
* Docker Desktop (para os bancos Firebird)

## Como executar

**1. Subir os bancos de dados**
Na raiz do projeto, execute o Compose para iniciar as 4 instâncias do Firebird (portas `3050` a `3053`, credenciais padrão `SYSDBA/masterkey`):
```bash
docker compose up -d
```

**2. Iniciar os serviços**
Execute cada módulo via IntelliJ (classes `*Application`) ou em terminais separados na seguinte ordem de dependência:
```bash
mvn -pl auth-service spring-boot:run
mvn -pl cliente-service spring-boot:run
mvn -pl pedido-service spring-boot:run
mvn -pl entrega-service spring-boot:run
mvn -pl api-gateway spring-boot:run
```
*(Nota: `pedido-service` depende do `cliente-service` ativo, e `entrega-service` depende do `pedido-service`).*

## Portas e Documentação (Swagger)

| Serviço | Porta | Swagger UI |
| :--- | :---: | :--- |
| **API Gateway** | `8080` | *Roteamento central* |
| **Auth Service** | `8081` | http://localhost:8081/swagger-ui.html |
| **Cliente Service** | `8082` | http://localhost:8082/swagger-ui.html |
| **Pedido Service** | `8083` | http://localhost:8083/swagger-ui.html |
| **Entrega Service** | `8084` | http://localhost:8084/swagger-ui.html |

## Fluxo de Uso e Endpoints

Todas as requisições devem passar pelo Gateway (`http://localhost:8080`). Os endpoints de negócio exigem o header `Authorization: Bearer <token>`.

1. **Cadastro:** `POST /api/auth/cadastro` com `{"email":"admin@delivery.com","senha":"Senha123"}`
2. **Login:** `POST /api/auth/login` com os mesmos dados para obter o `token`.
3. **Clientes:** `POST/GET /api/clientes` e `GET/PUT/DELETE /api/clientes/{id}`
4. **Pedidos:** `POST/GET /api/pedidos` e `GET/PUT/DELETE /api/pedidos/{id}` *(requer ID do cliente)*
5. **Entregas:** `POST/GET /api/entregas` e `GET/PUT/DELETE /api/entregas/{id}` *(requer ID do pedido)*

## Testes e Cobertura

Para rodar a suíte de testes unitários e gerar os relatórios de cobertura (JaCoCo):
```bash
mvn clean verify
```
* **Relatórios:** gerados em `*/target/site/jacoco/index.html`.
* **Estratégia:** Testes unitários com JUnit 5 e Mockito cobrindo regras de negócio e exceções, utilizando H2 em memória para isolar a persistência.

## Roadmap (Melhorias para Produção)
* Externalizar a chave secreta do JWT e credenciais de banco via variáveis de ambiente.
* Implementar migrações de banco versionadas (Flyway ou Liquibase).
* Adicionar resiliência e observabilidade (Circuit Breaker, Rate Limiting, Distributed Tracing e logs estruturados).
* Implementar paginação nas listagens e comunicação assíncrona via mensageria para desacoplar validações.
