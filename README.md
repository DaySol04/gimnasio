# Sistema de Reserva de Clases de Gimnasio

**Universidad Central**  
**Curso:** Programación de Lenguajes de Cuarta Generación  
**Estudiante:** Dahiana Solano (305450197)  
**Tecnologías:** Java 27, Spring Boot 4.1.2, Thymeleaf, Spring Security, Spring Data JPA, H2, Apache POI, OpenPDF, Bootstrap 5

---

## 1. Descripción del sistema

Sistema web para un gimnasio con dos roles:

- **ADMIN (Entrenador):** gestiona usuarios, clases, pagos, monitorea reservas y genera reportes.
- **CLIENTE:** consulta clases, se matricula, cancela reservas, edita su perfil y consulta su estado de cuenta.

El sistema aplica reglas de negocio como morosidad, cupos, traslapes de horario y cancelación con límite de 15 minutos.

---

## 2. Cómo ejecutar el proyecto

Requisitos:
- Java 17 o superior
- Maven 3.9 o superior
- Git (opcional)

Pasos:

```bash
git clone <enlace-del-repositorio>
cd gimnasio
mvn clean spring-boot:run
```

Abrir en el navegador:

```
http://localhost:8080
```

---

## 3. Usuarios de prueba

| Rol | Usuario | Contraseña | Descripción |
|---|---|---|---|
| ADMIN | `admin` | `admin123` | Entrenador administrador |
| CLIENTE | `maria` | `maria123` | Cliente al día (con pago vigente) |
| CLIENTE | `kendall` | `kendall123` | Cliente moroso (pago vencido) |

---

## 4. Datos de prueba precargados (casos C1 a C8)

El `DataInitializer` crea automáticamente estos escenarios al arrancar:

| Caso | Escenario | Cómo probarlo |
|---|---|---|
| C1 | Cliente moroso intenta matricularse | Entrar como `kendall`, intentar matricularse → rechazado |
| C2 | Registro de pago a moroso | Como `admin`, registrar pago a Kendall → pasa a "al día" |
| C3 | Clase llena | La clase **Spinning** tiene cupo 1/1 (María la llenó) |
| C4 | Clase finalizada | La clase **CrossFit** fue ayer → rechazada |
| C5 | Traslape de horario | María tiene reserva en **Funcional** que empieza pronto |
| C6 | Cancelación antes del límite | Como `maria`, cancelar **Funcional** antes de los 15 min |
| C7 | Cancelación después del límite | Esperar 15 min desde el inicio de la clase → rechazo |
| C8 | Cancelación por administrador | Como `admin`, cancelar cualquier reserva desde el monitoreo |

---

## 5. Módulos implementados

### Entrega #1 — Módulos 1 a 3
- Registro, login, recuperación de contraseña, roles con Spring Security
- CRUD de usuarios con borrado lógico
- Gestión de clases con cálculo automático de hora fin y validación de traslapes

### Entrega #2 — Módulos 4 y 5
- **Módulo 4:** Pagos y morosidad (cálculo automático del estado)
- **Módulo 5:** Reservas (matrícula) con reglas R1 a R9 y panel de administración

### Entrega Final — Módulo 6
- **Reporte 1:** Clases en un rango de fechas, con conteos y exportación a Excel y PDF
- **Reporte 2:** Clientes morosos a la fecha actual, con días de atraso y exportación a Excel y PDF

---

## 6. Reglas de negocio implementadas (Módulo 5)

| Regla | Descripción | Dónde se valida |
|---|---|---|
| R1 | Solo clientes al día pueden matricularse | `ReservaService.matricular()` |
| R2 | Solo se puede reservar si hay cupo | `ReservaService.matricular()` |
| R3 | No se puede reservar en clases finalizadas | `ReservaService.matricular()` |
| R4 | Sin choque de horario | `ReservaService.matricular()` + `ReservaRepository.findTraslapes()` |
| R5 | Sin duplicados en la misma clase | `ReservaService.matricular()` |
| R6 | Estados de reserva (ACTIVA / CANCELADA) | `EstadoReserva` + `ReservaService` |
| R7 | Cancelación del cliente con límite de 15 min | `ReservaService.cancelarPorCliente()` |
| R8 | Cancelación del admin sin límite de tiempo | `ReservaService.cancelarPorAdmin()` |
| R9 | Cancelación masiva al cancelar una clase | `ReservaService.cancelarReservasPorClase()` |

---

## 7. Estructura del proyecto

```
src/main/java/com/gimnasio/
├── config/        SecurityConfig, DataInitializer
├── controller/    Auth, Clase, Main, Pago, Reserva, Reporte, Usuario
├── model/         Clase, EstadoReserva, Pago, Reserva, Usuario
├── repository/    Clase, Pago, Reserva, Usuario
└── service/       Clase, Pago, Reserva, Reporte, Usuario, UsuarioDetails

src/main/resources/
├── templates/
│   ├── clases/
│   ├── pagos/
│   ├── reportes/
│   ├── reservas/
│   ├── usuarios/
│   ├── login.html
│   ├── index.html
│   ├── registro.html
│   ├── recuperar.html
│   └── perfil.html
└── application.properties
```

---

## 8. Reportes (Módulo 6)

Ambos reportes son accesibles solo para **ADMIN**:

- **Reporte 1:** `http://localhost:8080/reportes/clases`
  - Filtros: fecha inicial y fecha final
  - Exporta a `reporte_clases.xlsx` y `reporte_clases.pdf`
- **Reporte 2:** `http://localhost:8080/reportes/morosos`
  - Exporta a `reporte_morosos.xlsx` y `reporte_morosos.pdf`

---

## 9. Capturas y evidencias

Las evidencias de cada caso de prueba se encuentran en el documento PDF entregado en el aula virtual.