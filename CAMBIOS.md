# Cambios respecto a appTramite(final)

## Bugs corregidos
- La cola de prioridad ya no pierde las prioridades (antes se reinsertaba con prioridad 0). Se agregaron `ColaPrioridad.buscar` y `extraer`.
- `Lista.eliminar`, `Cola.desencolar` y `ColaPrioridad.desencolar` actualizan bien el puntero `ultimo`.
- El login lee `credenciales.txt` (si no existe, crea admin / 123). La contrasena se guarda como hash SHA-256 y cambiarla exige las credenciales actuales.
- Finalizar un tramite: avisa si no hay fila seleccionada, ya no sobrescribe la fecha de inicio y pide los documentos resultantes.
- Las ventanas secundarias ya no cierran toda la aplicacion al cerrarse.

## Requisitos
- Req. 2: validacion de ID, prioridad (>= 1), DNI/RUC (8 u 11 digitos), telefono, email, asunto y documento de referencia. DNI y telefono ahora son texto (no pierden ceros). ID unico tambien frente a terminados. Tipo de interesado (trabajador ULima / externo persona / externo institucion).
- Req. 3: `fechaRegistro` (inicio) + `fechaFin` con fecha y hora, y `documentosResultantes`.
- Req. 4: historial de movimientos por expediente (`Movimiento`): registro, derivaciones (origen, destino, observacion) y finalizacion. Se ve en Seguimiento.
- Req. 5: `AlertasFrame` lista los expedientes sin atender ordenados por prioridad y antiguedad. Se abre sola al iniciar sesion, se refresca cada 5 s y reaparece cada minuto si siguen pendientes.
- Req. 1: gestion real de dependencias (`DependenciasFrame`); la dependencia de un expediente debe existir en la lista.

## Menus nuevos
- Ventana principal: Gestion > Dependencias / Seguimiento por ID / Alertas.
- Ver Expedientes y Terminados: Seguimiento > Ver historial del expediente seleccionado.

## Eliminado (codigo muerto)
`RegistrarExpedientes`, `AdministrarDependenciasFrame` (reemplazado), `Dependencia`, `Interesado`, `Usuario`.

Pruebas de logica: `java -cp <carpeta de clases> Pruebas.Prueba`

## Segunda ronda (revision)
- El estado (cola, terminados, dependencias) vive en `modelo.Sistema`, se crea una sola vez y ya no se pierde al hacer Log Out.
- Persistencia: se guarda en `datos.bin` al cerrar sesion y al salir, y se carga al iniciar (no se versiona: esta en .gitignore).
- Los `.form` de Expedientes, ExpedientesColaFrame y ExpedientesTerminados usan DISPOSE_ON_CLOSE (value=2), igual que el `.java`.
- Alertas: ademas de "sin dependencia", alerta un expediente en curso con mas de 3 dias sin movimiento (`Expediente.UMBRAL_DIAS_SIN_MOVIMIENTO`).
- Cambiar dependencia usa una lista desplegable y no permite volver a "Sin dependencia".
- El combo de ordenamiento (Prioridad, ID, Fecha, Dependencia) ahora ordena la tabla. Corregido el typo "Depedencia".
- Tipo de interesado coherente con el documento: institucion = RUC de 11 digitos; RUC solo para instituciones.
- `Lista.insertar` mantiene el puntero `ultimo`. Eliminada la carpeta vacia `src/out`.

## Tercera ronda
- Ordenar por prioridad en la tabla compara numeros (1, 2, 10), no texto.
- Si `datos.bin` no se puede leer, se renombra a `datos.bin.bak` antes de continuar, para no sobrescribirlo. Las clases serializables declaran `serialVersionUID = 1L`. Se cerro tambien el flujo de lectura para poder renombrar el archivo en Windows.

## Registro de expedientes (interfaz)
- Prioridad: lista desplegable (1 Urgente, 2 Alta, 3 Media, 4 Baja, 5 Minima).
- Documento de referencia: boton "Adjuntar" abre el selector de archivos; el archivo se copia a la carpeta `adjuntos/` y su ruta queda en el expediente (se ve en Seguimiento).
- Limpiar y Registrar tienen el mismo tamano y fuente.
- "Registrar Expediente" ahora reemplaza el contenido de la ventana principal en vez de abrir otra; "Volver" regresa al menu.

## Estetica y navegacion
- Tema unico (`vista/Estilo.java`) tomado del login: gris oscuro 51/51/51, controles 102/102/102, texto blanco, fuente Segoe UI, acento naranja ULima en la seleccion de tablas. Se aplica en el constructor de cada ventana; los iconos negros se muestran en blanco.
- "Ver Expedientes" y "Expedientes Terminados" tambien se muestran en la ventana principal (no abren ventanas nuevas). El menu "Seguimiento" se agrega a la barra mientras se esta en esas pantallas.
- Se quito el aviso "Login exitoso!"; solo se avisa cuando usuario o contrasena son incorrectos.
- Los botones del menu lateral (Registrar, Ver, Log Out, Volver, etc.) se muestran como los botones del login (gris 102, borde, margen a los lados) y el efecto al pasar el cursor ya no los deja transparentes.
- Tema: barra lateral gris oscuro y contenido sobre fondo blanco (texto oscuro, tablas claras, controles gris). Logo del menu principal centrado en la barra lateral.

## Mejoras de usabilidad (interfaz)
- Login: Enter inicia sesion, foco inicial en usuario, se limpia la contrasena tras un error, textos corregidos ("Contraseña", "Cambiar credenciales").
- Inicio: bienvenida y tarjetas con el resumen (en curso, sin atender, finalizados), clicables; barra de estado inferior con mensajes no bloqueantes y contadores en vivo.
- Navegacion: seccion activa resaltada en naranja, atajos de teclado (Ctrl+N/E/T/L/D/B/Q/H), tooltips, cursor de mano, icono de la ULima en la ventana, tamano de ventana estable y limitado al area util de la pantalla.
- Registro: validacion por campo con borde rojo y foco en el primero con error, textos guia (placeholders), DNI y telefono solo aceptan digitos, Enter registra, mensajes de exito/error sin ventanas emergentes.
- Tablas: filas con cebra, prioridad con color y nombre (1 - Urgente ... 5 - Minima), "Sin dependencia" resaltado, mensaje cuando no hay datos, fechas sin segundos, seleccion en naranja.
- En curso / Terminados: los detalles se muestran al seleccionar una fila; doble clic abre el seguimiento; boton "Derivar"; avisos en la barra de estado.
- Alertas: se abren al iniciar y solo vuelven a abrirse cuando aparecen expedientes sin atender nuevos; doble clic abre el seguimiento.

## Ajustes visuales (ronda 3)
- Iconos del menu y del formulario de registro dibujados con vectores (nitidos en cualquier escala de pantalla).
- Botones del menu lateral planos (sin borde); naranja cuando la seccion esta activa.
- Barra de estado inferior mas oscura.
- Login compacto (aprox. 800x560), sin bordes blancos, fuentes Segoe UI y boton naranja; la ventana principal se abre mas grande.
- Documento de referencia opcional; barras laterales de 260 px en todas las pantallas.
- Logo de la ULima dibujado con vectores (login, barras laterales e icono de ventana).
- ID de expediente automatico y correlativo por anio (EXP-2026-0001...), calculado desde los expedientes en curso y terminados; el campo es de solo lectura. Pruebas nuevas en Prueba.java.
- Logo oficial (src/icon/ulima_estrella.png, ulima_logo_blanco.png) y fotos del campus en alta calidad (campus_login.jpg, campus_banner.jpg); se dibujan con la resolucion real de la pantalla (clase Estilo.ImagenHD).
- Botones planos (blancos con borde suave; naranja para la accion principal: Registrar, Finalizar tramite), combos con flecha simple, tablas con cabecera clara y seleccion en naranja suave.
- Login: barra izquierda mas angosta (320 px) y foto mas ancha (600 px).
- Barras laterales reorganizadas: logo completo arriba, opciones bajo "MENU" (botones mas altos y separados) y Log Out / Volver abajo, separados por una linea.
