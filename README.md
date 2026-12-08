# Sistema de Alquiler de Herramientas

TP Final - **Programacion 2**. Aplicacion web empresarial para gestionar el
alquiler/prestamo de herramientas: clientes, catalogo de herramientas, control
de stock, registro de prestamos con calculo automatico de importe y devoluciones.

## Tecnologias

- **Java 17**
- **Spring Boot 3.2.5** (Web MVC, Data JPA, Validation, Thymeleaf)
- **Hibernate / JPA** (`jakarta.persistence`)
- **MySQL** (por defecto) o **MariaDB** (alternativa)
- **Thymeleaf** + CSS para la interfaz
- **Maven** como gestor de dependencias

## Arquitectura en capas (SOLID)

```
com.empresa.alquilerherramientas
 |-- modelo         -> entidades JPA + enums (Cliente, Herramienta, Prestamo, ...)
 |-- dto            -> objetos de formulario (PrestamoForm, DetalleForm)
 |-- repositorio    -> interfaces JpaRepository (acceso a datos)
 |-- servicio       -> interfaces de la logica de negocio
 |     '-- impl      -> implementaciones (toda la logica vive aqui)
 |-- controlador    -> controladores web (reciben peticiones, no calculan)
 |-- excepciones    -> excepciones propias + GlobalExceptionHandler
 |-- config         -> datos iniciales (seed), conversores, login/interceptor
 '-- (login)        -> LoginController + AuthInterceptor + WebConfig
```

Cada servicio se define como **interface + implementacion** para aplicar el
principio de inversion de dependencias (DIP): los controladores dependen de la
abstraccion, no de la clase concreta. Es el mismo estilo en capas que usa la
catedra, adaptado a Spring Boot (en Hibernate nativo serian los controladores
`InterControl<T>` con `Session`/`Transaction` manuales; aqui lo resuelven
`JpaRepository` + `@Transactional`).

## Reglas de negocio implementadas

1. El precio por dia de una herramienta debe ser mayor que cero.
2. El stock (cantidad total) no puede ser negativo.
3. No se puede dar de baja una herramienta con unidades prestadas.
4. Un prestamo debe estar asociado a un cliente.
5. Un prestamo debe incluir al menos una herramienta.
6. La cantidad solicitada de cada herramienta debe ser mayor que cero.
7. No se puede prestar mas stock del disponible (control de stock).
8. La cantidad de dias debe ser mayor que cero.
9. El importe de cada linea = `cantidad x precio_por_dia x dias`.
10. El importe total del prestamo se calcula **automaticamente**.
11. Al registrar un prestamo se **descuenta** el stock disponible.
12. Al registrar la devolucion se **restituye** el stock.
13. El estado de la herramienta cambia a NO_DISPONIBLE cuando su stock llega a 0.

Toda esta logica vive en la capa de servicio (`PrestamoServiceImpl`,
`HerramientaServiceImpl`), nunca en los controladores.

## Login / inicio de sesion

El sistema tiene un **login simple basado en sesion** (sin Spring Security, para
que sea facil de entender):

- `LoginController`: muestra el formulario, verifica usuario y contrasena contra
  la tabla `empleado` y guarda al empleado logueado en la `HttpSession`.
- `AuthInterceptor`: es un "guardia" que corre antes de cada peticion; si no hay
  nadie logueado en la sesion, redirige a `/login`.
- `WebConfig`: registra el interceptor y deja libres solo `/login`, `/logout`,
  los recursos estaticos (`/css/**`) y la pagina de error.

**Usuarios de prueba** (se cargan solos la primera vez):

| Usuario | Contrasena | Rol           |
|---------|------------|---------------|
| admin   | admin123   | ADMINISTRADOR |
| clopez  | 1234       | EMPLEADO      |

Al entrar al sistema, la barra superior muestra "Hola, <nombre>" y un enlace
**Salir** para cerrar la sesion.

### Permisos por rol (autorizacion)

No todos los usuarios pueden hacer lo mismo:

| Accion                                   | ADMINISTRADOR | EMPLEADO |
|------------------------------------------|:-------------:|:--------:|
| Ver listados (clientes, herramientas...) |      Si       |    Si    |
| Ver / control de stock                   |      Si       |    Si    |
| Registrar prestamos y devoluciones       |      Si       |    Si    |
| Alta / edicion / baja de clientes        |      Si       |    Si    |
| Alta / edicion / baja de herramientas    |      Si       |    Si    |

`AdminInterceptor` protege exclusivamente `/empleados` y sus subrutas.
Empleados y administradores pueden gestionar clientes, herramientas y stock,
segun la seccion 3 de la consigna. Solo el administrador ve **Empleados y roles**.
Las nuevas contrasenas y las cuentas iniciales se almacenan con hash BCrypt.

## Como ejecutar en IntelliJ IDEA

1. **Base de datos**: tene MySQL (o MariaDB) corriendo en `localhost:3306`.
   La base se crea sola gracias a `createDatabaseIfNotExist=true`, o podes
   correr `database.sql` a mano desde MySQL Workbench.
2. **Abrir el proyecto**: en IntelliJ, *File -> Open...* y selecciona el
   archivo **`pom.xml`** (abrir como proyecto). IntelliJ bajara las dependencias
   de Maven automaticamente.
3. **Configurar credenciales**: en `src/main/resources/application.properties`
   ajusta `spring.datasource.username` y `spring.datasource.password` segun tu
   instalacion de MySQL.
   - Para usar **MariaDB** en vez de MySQL: comenta el bloque de MySQL y
     descomenta el bloque de MariaDB.
4. **Ejecutar**: corre la clase `AlquilerHerramientasApplication` (boton Run).
5. Abri el navegador en **http://localhost:8080**.

La primera vez que arranca, la app carga datos de ejemplo (categorias,
herramientas, clientes y empleados) si la base esta vacia.

## Modulos / pantallas

- **Inicio**: panel con indicadores (clientes, herramientas, prestamos activos).
- **Clientes**: alta, baja (logica), edicion y busqueda.
- **Herramientas**: alta, edicion, baja y busqueda; asignacion de categoria.
- **Stock**: inventario con total, disponible y prestado por herramienta.
- **Prestamos**: registro de un prestamo con varias herramientas y calculo del
  importe; detalle de cada prestamo.
- **Devoluciones**: lista de prestamos activos y registro de la devolucion
  (restituye stock).

## Requisitos del entorno

- JDK 17 (recomendado 17 o 21; **no** usar JDK muy nuevos como 26, que no
  son compatibles con esta version de Hibernate).
- Maven (el que trae IntelliJ sirve).
- MySQL 8+ o MariaDB 10+.

## Notas de seguridad

- Las credenciales de demostracion son publicas: cambiarlas fuera del TP.
  Las contrasenas se almacenan con hash BCrypt.
- No subas `application.properties` con contrasenas reales al repositorio;
  usa variables de entorno (`${DB_PASSWORD}`).


## Actualizacion: administracion de empleados y roles (consigna, seccion 3)

Permisos conforme a la seccion 3 de la consigna.

- EMPLEADO: CRUD de clientes y herramientas; consulta de stock; prestamos y devoluciones.
- ADMINISTRADOR: todo lo anterior, mas la pantalla **Empleados y roles** (`/empleados`).
- CLIENTE: entidad del negocio; no tiene cuenta ni registro publico.

### Crear un empleado o administrador

1. Iniciar sesion como administrador (`admin` / `admin123` en una base de demostracion).
2. Abrir **Empleados y roles** y pulsar **Nueva cuenta**.
3. Completar nombre, apellido, usuario unico, contrasena y rol.
4. Guardar. La cuenta activa puede iniciar sesion inmediatamente.
5. En **Editar / Rol** se puede cambiar el rol, reactivar la cuenta o cambiar la contrasena.
   Dejar la contrasena vacia al editar conserva la actual.
6. **Dar de baja** realiza baja logica, conserva las relaciones historicas e impide el acceso.

No se permite dar de baja la cuenta propia ni quitarse el rol administrador.
Se valida que quede al menos un administrador activo. Los cambios se serializan
mediante bloqueo JPA dentro de una transaccion. Los roles son los dos valores
fijos del enum `Rol`: administrarlos significa asignarlos o cambiarlos en las
cuentas; no se agrega un catalogo arbitrario de permisos.

Las nuevas contrasenas se guardan con BCrypt. Las cuentas antiguas con contrasena
sin hash se migran al iniciar sesion correctamente; no hace falta borrar la base.
Las sesiones consultan el estado y el rol actual en cada solicitud, de modo que
una baja o cambio de rol se aplica tambien a usuarios ya conectados.
Los formularios de cuentas usan POST y un token de sesion contra CSRF. Esto no
convierte el resto de la aplicacion en una implementacion completa de Spring Security.

### Alcance y comprobacion

Se conserva la configuracion de base de datos que venia en el proyecto.
No hace falta ejecutar DROP DATABASE para incorporar esta pantalla: se utiliza
la tabla `empleado` existente. Abrir `pom.xml` como proyecto Maven y usar JDK 17.
Se agrega `spring-security-crypto`; recargar Maven antes de ejecutar.

Se incluyen pruebas unitarias de gestion de cuentas. Ejecutar `mvn test` o las
pruebas desde IntelliJ. Esta actualizacion no constituye una auditoria completa
de todas las funcionalidades, ni reemplaza el PDF exigido por la consigna.
