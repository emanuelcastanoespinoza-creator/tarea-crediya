# CrediYa – Microservicio de Autenticación (HU 1)

Spring Boot 3.3 + WebFlux + R2DBC (MySQL), arquitectura hexagonal.

- `domain/` modelo, excepciones y puertos (in/out), sin frameworks
- `application/usecase/` implementación del caso de uso `CrearUsuarioUseCase`
- `infrastructure/entrypoints/` router/handler WebFlux, DTOs, `GlobalExceptionHandler`
- `infrastructure/drivenadapters/r2dbc/` persistencia reactiva

## Endpoint
`POST /api/v1/usuarios` → 201 / 400 / 409. Swagger: `/swagger-ui.html`

```json
{"nombres":"Ana","apellidos":"Pérez","documento_identidad":"123","fecha_nacimiento":"1995-04-10",
 "direccion":"Cra 1","telefono":"3001234567","correo_electronico":"ana@mail.com",
 "salario_base":1500000,"nombre_rol":"Cliente"}
```

## Ejecutar
`docker compose up --build` (o `mvn test` / `mvn spring-boot:run` con MySQL local).

Pendiente HU 3: restringir el endpoint a Administrador/Asesor con JWT.
