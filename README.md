## 👥 Credenciales de prueba (Avance II)

**Administrador (Entrenador):**
* Usuario: `admin` | Contraseña: `admin123`

**Clientes:**
* Usuario: `maria` | Contraseña: `maria123` (Cliente **AL DÍA**, ya tiene reservas).
* Usuario: `kendall` | Contraseña: `kendall123` (Cliente **MOROSO**).

## 🎯 Datos precargados para la defensa (Casos C1 a C8)

Al iniciar la aplicación, el `DataInitializer` crea automáticamente los siguientes escenarios para demostrar las reglas de negocio:

* **C1 (Moroso):** Kendall no tiene pagos vigentes. Si intenta matricularse, el sistema lo rechaza.
* **C2 (Pago):** El admin puede registrarle un pago a Kendall desde el panel de Pagos. Al hacerlo, Kendall pasa a "Al día" y ya puede reservar.
* **C3 (Clase Llena):** La clase de **"Spinning"** tiene un cupo máximo de 1, y María ya ocupó ese lugar. Si alguien más intenta entrar, el sistema lo rechaza.
* **C4 (Clase Finalizada):** La clase de **"CrossFit"** fue programada para ayer. Nadie puede matricularse en ella.
* **C5 (Traslape):** María ya tiene una reserva en "Funcional" (que empieza en unos minutos). Si intenta reservar otra clase a esa misma hora, el sistema le marcará el choque de horario.
* **C6 y C7 (Límite de 15 minutos):** María tiene reservada la clase "Funcional" que empieza en 10 minutos. Puede cancelarla ahora (C6). Si se espera a que pasen 15 minutos desde el inicio, el sistema ya no la dejará cancelar (C7).
* **C8 (Cancelación Admin):** El administrador puede cancelar cualquier reserva desde el panel de Monitoreo, sin importar el tiempo.