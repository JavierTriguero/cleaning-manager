# Gestión de limpiezas

Aplicación para gestionar una empresa de limpieza de edificios: comunidades de vecinos,
garajes, oficinas y locales. La usa la oficina (administradores) y, a partir de la fase 2,
el personal de limpieza (operarios) desde el móvil.

- **Backend**: Spring Boot 3.5, Java 21, PostgreSQL con Flyway y autenticación JWT.
- **Frontend**: React 19, TypeScript, Vite, TanStack Query y Tailwind CSS 4.

## Qué hace (fase 1: la oficina)

| Módulo | Qué incluye |
| --- | --- |
| **Clientes** | Un cliente por CIF: la comunidad y su garaje, si tienen CIF distinto, son dos clientes. Datos del administrador de fincas y de la persona de contacto (presidente/a). Las facturas van al administrador si lo hay y, si no, al contacto. Instrucciones de acceso y aviso de alarma. |
| **Llaves** | Quién tiene cada llave, mando o tarjeta, y desde cuándo. Se entregan a un operario y vuelven a la oficina. |
| **Personal** | Altas y bajas. Dar de baja a alguien le bloquea el acceso y deja de recibir partes. Cuenta de acceso (usuario y contraseña) para la app del operario. |
| **Presupuestos** | Trabajos, frecuencias (días y hora), duración e importe mensual. Se modifican mientras se negocian (borrador → enviado); al aceptarlos se crea el contrato con los mismos trabajos. |
| **Contratos** | Trabajos recurrentes con su operario habitual. Al editarlos se rehacen los partes pendientes desde hoy; al finalizarlos se borran los posteriores. |
| **Partes de trabajo** | Planificación semanal. Se generan desde los contratos sin duplicarse nunca, y se crean a mano para los trabajos puntuales. Cada parte registra la hora de entrada y salida, lo realizado y las incidencias. Un botón envía a cada operario sus trabajos del día por WhatsApp. |
| **Hoja de firmas** | Hoja mensual por cliente, lista para imprimir en A4: fecha, trabajo, operario, entrada, salida y firma. |

La comunicación con el personal es por WhatsApp y teléfono, no por correo: todos los
teléfonos de la aplicación llevan enlace directo a WhatsApp y a llamada.

## Qué hace (fase 2: el operario, desde el móvil)

Al entrar, el operario va directo a **Mi jornada**. No ve la oficina ni los datos de facturación.

- **Sus partes del día**, con navegación a los días cercanos (una semana atrás y otra adelante).
  Cada tarjeta muestra la dirección con enlace a Google Maps, las instrucciones de acceso y si el
  sitio tiene alarma.
- **Empezar y terminar**: al empezar se guarda la hora de entrada. Al terminar se marca lo
  realizado (zaguán, escalera completa, terraza...). Si se olvidó de pulsar "Empezar", puede
  indicar la hora de entrada al terminar.
- **Incidencias** con descripción y hasta 5 fotos por parte. Las fotos se reducen en el móvil
  antes de subirlas. El servidor solo acepta JPEG, PNG o WebP de verdad: comprueba el contenido
  del fichero, no su nombre. La oficina las ve en el detalle del parte.
- **Mis llaves**: qué llaves, mandos y tarjetas tiene ahora mismo.
- Un operario solo ve y toca sus propios partes y fotos.
- Se puede añadir a la pantalla de inicio del móvil como si fuera una app.

### Próximas fases

1. ~~Oficina: clientes, personal, presupuestos, contratos y partes.~~
2. ~~Vista del operario (móvil): sus partes del día, fichar la entrada y la salida, marcar lo realizado y reportar incidencias con foto.~~
3. **Turnos y ausencias**: vacaciones y bajas, con aviso si se asigna un parte a alguien que no está.
4. **Facturación**: facturas a mes vencido a partir de los contratos, al administrador o al presidente, y remesa SEPA.
5. **Almacén y vehículos**: stock de productos con mínimo, material y EPIs entregados, y revisiones e ITV de la flota.

## Arrancar en local

Requisitos: JDK 21, Node 22 y Docker.

```bash
cp .env.example .env          # y cambia APP_ADMIN_PASSWORD
docker compose up -d db       # PostgreSQL en el puerto 5434

cd backend && ./mvnw spring-boot:run      # API en http://localhost:8080
cd frontend && npm install && npm run dev # web en http://localhost:5173
```

La primera vez que arranca con la base de datos vacía, el backend crea el usuario
administrador con `APP_ADMIN_USERNAME` y `APP_ADMIN_PASSWORD`, que lee del `.env`. No hay
registro público: el resto de cuentas las crea la oficina desde **Personal**.

La API está documentada en http://localhost:8080/swagger-ui.html.

## Tests

```bash
cd backend && ./mvnw verify          # unitarios e integración (necesita Docker)
cd frontend && npm run lint && npm run build
```

Los tests de integración levantan un PostgreSQL real con Testcontainers y cubren las
reglas de negocio: el CIF único y normalizado, el ciclo del presupuesto, que generar los
partes no los duplique ni recree los cancelados, cómo se replanifica al editar un contrato,
el ciclo del parte desde el móvil, la validación de las fotos y los permisos de cada rol.

## Organización del código

```
backend/src/main/java/com/cleaningmanager/
  auth, security, user   login, JWT, roles (ADMIN, OPERARIO) y administrador inicial
  cliente                clientes y llaves
  empleado               personal y su cuenta de acceso
  trabajo                línea de trabajo recurrente, compartida por presupuestos y contratos
  presupuesto, contrato  el ciclo presupuesto → contrato
  parte                  partes de trabajo, sus fotos y el planificador que los genera
  jornada                la API del operario: sus partes, fichar, incidencias y llaves
  common, config         errores, numeración (P-2026-001), reloj y seguridad

frontend/src/
  api/                   tipos espejo de los DTO, llamadas y claves de React Query
  components/            formularios, editor de trabajos, selector de días, modal...
  pages/                 una carpeta por módulo
  lib/                   fechas, formatos, WhatsApp y clases de estilo compartidas
```

Las reglas de cada entidad viven en la propia entidad. Por ejemplo, `Presupuesto` no deja
que se edite uno ya aceptado, y `Contrato` sabe si está vigente en un día concreto. Los
servicios orquestan y los controladores solo traducen HTTP.
