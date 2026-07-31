# Coupon API

API REST desarrollada con **Spring Boot** para la gestión de cupones de descuento, permitiendo crear, consultar, aplicar y desactivar cupones.

## Tecnologías

- Java 17
- Spring Boot 3
- Spring Data JPA
- PostgreSQL
- Maven
- Lombok
- Spring Validation
- Swagger / OpenAPI
- Docker Compose

---

## Arquitectura

El proyecto sigue una arquitectura en capas:

```
controller
exception
service
repository
model
dto
exception
scheduler
config
```

---

## Base de datos

La aplicación utiliza PostgreSQL.

Levantar la base de datos:

```bash
docker compose up -d
```

Luego de levantarla correr el script de resources *script/Script.create.sql*

---

## Ejecutar la aplicación

```bash
mvn clean install
```

Luego ejecutar:

```bash
mvn spring-boot:run
```
---
## Pruebas unitarias

La aplicación cuenta con **pruebas unitarias para el servicio `CouponService`**, donde se concentra la lógica de negocio principal del proyecto.

Las pruebas cubren, entre otros, los siguientes escenarios:

- Creación de cupones.
- Consulta de cupones por identificador.
- Aplicación correcta de un cupón.
- Validación de cupón inexistente.
- Validación de cupón inactivo.
- Validación de cupón expirado.
- Validación de monto mínimo de compra.
- Validación del límite máximo de usos.
- Cálculo de descuentos por porcentaje.
- Cálculo de descuentos por monto fijo.
- Aplicación del descuento máximo permitido (`maxDiscountAmount`).
- Desactivación de cupones.

Las pruebas fueron desarrolladas utilizando:

- JUnit 5
- Mockito

Para ejecutarlas:

```bash
mvn test
```
---

## Swagger

La documentación de la API está disponible en:

```
http://localhost:8080/swagger-ui/index.html
```

---

## Modelo de datos

La aplicación utiliza las siguientes entidades:

* **Client**: Información básica del cliente.
* **Product**: Productos disponibles para la compra.
* **Coupon**: Información y reglas de los cupones.
* **Purchase**: Registro de las compras realizadas y del cupón aplicado.


## Endpoints

### Cupones

| Método | Endpoint                   | Descripción                |
|--------|----------------------------|----------------------------|
| POST   | `/coupons`                 | Crear cupón                |
| GET    | `/coupons/{id}`            | Obtener cupón por id       |
| GET    | `/coupons/all`             | Obtener cupones            |
| POST   | `/coupons/apply`           | Aplicar cupón a una compra |
| PATCH  | `/coupons/{id}/deactivate` | Desactivar cupón           |

### Clientes

| Método | Endpoint   |
|--------|------------|
| POST   | `/clients` |
| GET    | `/clients` |

### Productos

| Método | Endpoint    |
|--------|-------------|
| POST   | `/products` |
| GET    | `/products` |

### Compras

| Método | Endpoint     |
|--------|--------------|
| GET    | `/purchases` |

---

## Lógica para aplicar un cupón

El endpoint **POST /coupons/apply** realiza las siguientes validaciones:

- El cupón existe.
- El cupón se encuentra activo.
- La fecha actual está dentro del período de vigencia.
- Se cumple el monto mínimo de compra.
- No se supera el límite total de usos.
- Calcula el descuento según el tipo:
    - PERCENTAGE
    - FIXED_AMOUNT
- Registra la compra.
- Incrementa el contador de usos del cupón.

---

## Scheduler

La aplicación cuenta con un **Scheduler** que se ejecuta cada **5 minutos**.

Su función es actualizar automáticamente el estado de los cupones.

Si la fecha y hora actual supera el valor de `valid_until`, el cupón cambia automáticamente de:

```
ACTIVE
```
a
```
EXPIRED
```

De esta forma no es necesario que un usuario desactive manualmente un cupón vencido.

---

## Manejo de excepciones

Se implementó un **@RestControllerAdvice** para centralizar el manejo de errores de la aplicación.

Permite devolver respuestas HTTP consistentes para:

- Recursos no encontrados.
- Validaciones de negocio.
- Errores de validación.
- Excepciones no controladas.

---

## Modelo

La aplicación trabaja con las siguientes entidades:

- Coupon
- Client
- Product
- Purchase

---

## Descuento soportado

### Porcentaje

Ejemplo:

Compra:

```
100.00
```

Cupón:

```
10%
```

Resultado:

```
Descuento: 10.00
Total: 90.00
```

---

### Valor fijo

Compra:

```
100.00
```

Cupón:

```
25
```

Resultado:

```
Descuento: 25.00
Total: 75.00
```

---

## Mejoras futuras

* Autenticación con JWT.
* Registro de auditoría de uso de cupones.