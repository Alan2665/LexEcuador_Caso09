# LexEcuador Caso 09

Proyecto completo: Spring Boot + Angular + PostgreSQL + JWT + SOAP.

## Usuarios de prueba

- Cliente: `cliente1` / `123456`
- Abogado: `abogado1` / `123456`

## Backend

Abrir la carpeta `backend` como proyecto Maven en IntelliJ y ejecutar:

```bash
mvn spring-boot:run
```

El backend corre en:

```text
http://localhost:8081
```

WSDL SOAP:

```text
http://localhost:8081/ws/lexecuador.wsdl
```

## Frontend

Entrar a la carpeta `frontend` y ejecutar:

```bash
npm install
npm start
```

El frontend corre en:

```text
http://localhost:4200
```

## Funcionamiento agregado

- Cliente: entra por Angular + JWT, visualiza procesos y actuaciones.
- Abogado: entra por Angular, visualiza procesos asignados y registra actuaciones desde un formulario visual.
- El formulario visual del abogado envía un XML SOAP real al endpoint `http://localhost:8081/ws`.
- El registro queda guardado en PostgreSQL y luego aparece en la tabla de actuaciones.
