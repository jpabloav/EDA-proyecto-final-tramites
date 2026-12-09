# Sistema de Gestión de Trámite Documentario – Universidad de Lima

Aplicación de escritorio en Java Swing para registrar, derivar, hacer seguimiento y finalizar los expedientes (trámites) de la Universidad de Lima.

Proyecto final del curso **Estructura de Datos y Algoritmos**. Las estructuras de datos se implementaron desde cero (sin `java.util` para la lógica principal).

## Funcionalidades

- **Gestión centralizada:** todos los expedientes en curso, terminados y las dependencias viven en un único estado compartido. Ese estado se guarda en `datos.bin` al cerrar sesión o salir, y se carga al iniciar.
- **Registro de expedientes:**
  - El ID se genera automáticamente y es correlativo por año (`EXP-2026-0001`, `EXP-2026-0002`, …).
  - La prioridad se elige de una lista: 1 Urgente, 2 Alta, 3 Media, 4 Baja, 5 Mínima.
  - Se registran los datos del interesado: trabajador ULima, persona externa o institución con RUC.
  - El documento de referencia es opcional. Se adjunta desde la PC y se copia a la carpeta `adjuntos/`.
  - Cada campo se valida por separado: el campo con error se marca en rojo y el mensaje aparece en la barra de estado.
- **Inicio y fin del trámite:** se guardan la fecha y hora de registro y de finalización, y los documentos resultantes al finalizar.
- **Seguimiento:** cada expediente tiene un historial de movimientos (registro, derivaciones entre dependencias con observación, y finalización). Se puede consultar por ID.
- **Alertas automáticas:** avisan de los expedientes sin atender, es decir, sin dependencia asignada o con más de 3 días sin movimiento. La ventana de alertas se abre al iniciar sesión y cada vez que aparecen pendientes nuevos.
- **Dependencias:** se pueden agregar y quitar desde el menú *Gestión → Dependencias*.
- **Inicio con resumen:** la pantalla de inicio muestra los expedientes en curso, sin atender y finalizados. La barra de estado inferior muestra mensajes y contadores en vivo.
- **Atajos de teclado:**

  | Atajo | Acción |
  |---|---|
  | Ctrl+N | Registrar |
  | Ctrl+E | En curso |
  | Ctrl+T | Terminados |
  | Ctrl+L | Alertas |
  | Ctrl+D | Dependencias |
  | Ctrl+B | Seguimiento |
  | Ctrl+H | Inicio |
  | Ctrl+Q | Cerrar sesión |

## Estructuras de datos

| Estructura | Paquete | Uso en el sistema |
|---|---|---|
| `ColaPrioridad` | `TDAPrioridad` | Expedientes en curso: se atienden por prioridad y, a igual prioridad, por orden de llegada. |
| `Pila` | `TDA` | Expedientes terminados: el último finalizado aparece primero. |
| `Lista` | `TDA` | Dependencias e historial de movimientos de cada expediente. |
| `Cola` | `TDA` | Cola simple disponible en el TDA. |

Todas son genéricas, iterables y serializables.

## Estructura del proyecto

```
src/
├── TDA/            Lista, Cola, Pila, Nodo
├── TDAPrioridad/   ColaPrioridad, NodoPrioridad
├── modelo/         Expediente, Movimiento, Sistema (estado y persistencia),
│                   Administrador (credenciales), Validacion, Fechas
├── vista/          LoginFrame, VistaAdmin (ventana principal), Expedientes (registro),
│                   ExpedientesColaFrame, ExpedientesTerminados, SeguimientoFrame,
│                   AlertasFrame, DependenciasFrame, Estilo (tema visual)
├── icon/           Logo e imágenes
└── Pruebas/        Prueba.java (pruebas de la lógica)
```

## Cómo ejecutarlo

1. Abrir el proyecto en **NetBeans** (requiere JDK 21 o superior).
2. Hacer *Clean and Build* y luego *Run*. La clase principal es `vista.LoginFrame`.
3. Credenciales iniciales: usuario `admin`, contraseña `123`. Se pueden cambiar con *Cambiar credenciales*. La contraseña se guarda cifrada con SHA-256 en `credenciales.txt`.

Los archivos `datos.bin`, `credenciales.txt` y la carpeta `adjuntos/` se crean al usar la aplicación y no se versionan.

## Pruebas

`src/Pruebas/Prueba.java` comprueba:

- el orden de la cola de prioridad;
- las operaciones de las estructuras;
- el flujo de derivar y finalizar;
- la persistencia;
- la generación de IDs.

Se ejecuta como una clase normal (*Run File* en NetBeans). Si todo está bien, termina mostrando `TODAS LAS PRUEBAS PASARON`.
