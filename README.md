# ms-reservas, Checkpoint Café

Reservas de espacios. Java 17, Spring Boot 3.3 y Spring Security (JWT). Puerto **8082**.

## Endpoints
| Método | Ruta | Acceso | Descripción |
| --- | --- | --- | --- |
| GET/POST | `/api/reservas` | JWT | Listar / crear |
| GET/PUT | `/api/reservas/{id}` | JWT | Consultar / actualizar |
| DELETE | `/api/reservas/{id}` | JWT rol ADMIN | Eliminar |
| GET | `/actuator/health` | Pública (no expuesta por el gateway) | Healthcheck usado por Docker/Swarm |

Sin token, la API responde **401**. Con un rol insuficiente responde **403**. El token se obtiene en `ms-auth` (`POST /api/auth/login`).

## Ejecutar
```bash
mvn verify                  # compila y ejecuta las pruebas de seguridad
mvn spring-boot:run         # H2 local en ./data
docker build -t ms-reservas .
docker run -p 8082:8082 -e JWT_SECRET=<32+ caracteres> ms-reservas
```

## Configuración
| Propiedad / variable | Uso |
| --- | --- |
| `JWT_SECRET` o secret `/run/secrets/jwt.secret` | Secreto HS256 compartido con ms-auth (mínimo 32 caracteres) |
| `SPRING_PROFILES_ACTIVE=prod` | Usa MySQL (`DB_HOST`, `DB_NAME`, `DB_USER`, secret `spring.datasource.password`) |

## Docker
Build multi-stage con caché de dependencias Maven, imagen final `eclipse-temurin:17-jre-alpine` con capas de Spring Boot, usuario no-root, `HEALTHCHECK` y JVM ajustada al límite de memoria del contenedor.

## CI/CD
`.github/workflows/ci-cd.yml`: build + test → imagen en Amazon ECR → rolling update en Docker Swarm → prueba de humo vía API Gateway. Despliegue completo: ver el README de [checkpoint-infra](https://github.com/CheckPoint-Cafe/checkpoint-infra).
