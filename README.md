# API Communication Validator

Projeto Spring Boot para validar comunicação com APIs externas, incluindo:

- status code esperado;
- timeout;
- tempo de resposta;
- autenticação opcional;
- OAuth2 Client Credentials;
- Basic Auth;
- Bearer Token fixo;
- Spring Boot Actuator.

## Como executar

```bash
mvn spring-boot:run
```

## Endpoints

Validar todas as APIs:

```bash
curl http://localhost:8080/api/validations
```

Validar uma API específica:

```bash
curl http://localhost:8080/api/validations/httpbin-200
```

Health geral:

```bash
curl http://localhost:8080/actuator/health
```

Health das APIs externas:

```bash
curl http://localhost:8080/actuator/health/externalApis
```

## Segurança

Não coloque secrets diretamente no `application.yml`.
Use variáveis de ambiente:

```bash
export PRODUCTS_CLIENT_ID=my-client-id
export PRODUCTS_CLIENT_SECRET=my-client-secret
```
