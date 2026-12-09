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
