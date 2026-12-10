# Aceptación de historias de usuario (HU-01 a HU-07)

**Propósito:** B27 (#97). Cada criterio de aceptación se asocia a la prueba automática que lo cubre.
Si un criterio no tiene prueba, se marca como **no cubierto** y se explica por qué.

Comando: `sh ./mvnw test` (115 pruebas pasan, 1 se omite porque necesita Supabase).

## HU-01 · Selección de recompensas
| Criterio | Cubierto por | Estado |
|---|---|---|
| El dueño selecciona y guarda el tipo de recompensa | `PremioAdminServiceTests`, `PremioTests` | Cubierto |
| Modificar una recompensa existente la actualiza | `PremioAdminServiceTests` | Cubierto |
| Mensaje de confirmación al guardar | `dueno.html` (muestra "Programa guardado" / "Premio agregado") | Cubierto en la interfaz, sin prueba automática |
| Mensaje de error si falla el guardado | `dueno.html` (muestra el mensaje de la API) | Cubierto en la interfaz, sin prueba automática |

## HU-02 · Reglas de acumulación
| Criterio | Cubierto por | Estado |
|---|---|---|
| Definir puntos por cada cantidad gastada | `ProgramaLealtadTest` | Cubierto |
| Rechazar valores negativos o cero | `ProgramaLealtadTest` | Cubierto |
| Compra válida calcula puntos según la regla | `OperacionMostradorServiceTests` (compra de $50 = 5 puntos) | Cubierto |
| Usar la regla vigente al registrar la compra | `OperacionMostradorServiceTests` | Cubierto |

## HU-03 · Acceso del cajero
| Criterio | Cubierto por | Estado |
|---|---|---|
| Ingresar con su clave de acceso | `AutenticacionProvisionalServiceTests`, `AutenticacionRolesTest` | Cubierto |
| Clave correcta permite registrar compras y canjes | `OperacionMostradorControllerTests` | Cubierto |
| Clave incorrecta se deniega con error | `AutenticacionRolesTest.claveDeAdminIncorrectaSeRechaza`, `AutenticacionProvisionalServiceTests` | Cubierto |
| El cajero no accede a funciones de dueño o administrador | `SuspensionNegocioTest` (403 con token de dueño y de cajero), `CajeroController` y `ReversionCanjeController` exigen dueño | Cubierto |
| Cajero con PIN guardado en base de datos | `AutenticacionRolesTest.cajeroEntraConPinGuardadoEnBaseDeDatos` | Cubierto |
| Login probado por HTTP de extremo a extremo | No hay prueba automática; verificado a mano en la app local | **No cubierto en pruebas automáticas** |

## HU-04 · Consulta de nivel y puntos
| Criterio | Cubierto por | Estado |
|---|---|---|
| Mostrar el saldo actual | `TarjetaDigitalServiceTests` | Cubierto |
| Mostrar el nivel de lealtad | `TarjetaDigitalServiceTests` | Cubierto |
| Mostrar las recompensas disponibles según saldo y nivel | `TarjetaDigitalServiceTests` (disponibles y siguiente premio) | Cubierto |
| Reflejar el saldo después de compra o canje | `OperacionMostradorServiceTests`, `CanjePremioServiceTests` | Cubierto |

## HU-05 · Avisos de avance hacia un premio
| Criterio | Cubierto por | Estado |
|---|---|---|
| Aviso de puntos o sellos acumulados tras una compra | `EventosLealtadTest` | Cubierto |
| Aviso de cuánto falta para un premio | `TarjetaDigitalServiceTests` (faltantes del siguiente premio) | Parcial: el aviso por evento de "premio cercano" no tiene prueba |
| Aviso cuando ya se puede canjear | `EventosLealtadTest` | Parcial: depende del evento de premio disponible |
| No avisar de operaciones no registradas o anuladas | `EventosLealtadTest` (no publica si falla el registro) | Cubierto para fallos; **anulaciones no cubiertas** |
| El aviso solo incluye datos del negocio de la compra | `EventosLealtadTest` | Cubierto |

## HU-06 · Reversión de canjes
| Criterio | Cubierto por | Estado |
|---|---|---|
| Buscar y seleccionar un canje del negocio | `ConsultasNegocioServiceTests` (historial con filtro) y `dueno.html` | Cubierto |
| Pedir motivo antes de confirmar | `ReversionCanjeServiceTests.sinMotivoSeRechaza`, `dueno.html` | Cubierto |
| Devolver los puntos al cliente | `ReversionCanjeServiceTests.revierteCanjeYDevuelvePuntos` | Cubierto |
| No borrar el canje original | `ReversionCanjeServiceTests` (solo se guarda un movimiento nuevo) | Cubierto |
| No revertir dos veces | `ReversionCanjeServiceTests.noSeRevierteDosVeces` | Cubierto |
| Registrar fecha, motivo y usuario | `ReversionCanjeServiceTests.anulacionGuardaMotivoYReferenciaAlOriginal` (fecha y motivo; el usuario queda `null` porque no hay autenticación de dueño por usuario) | Parcial: falta el usuario concreto |

## HU-07 · Suspensión de negocios sospechosos
| Criterio | Cubierto por | Estado |
|---|---|---|
| El administrador suspende un negocio | `SuspensionNegocioTest` | Cubierto |
| Pide motivo antes de confirmar | `SuspensionNegocioTest` (motivo vacío rechazado) | Cubierto |
| Bloquea compras y canjes | `SuspensionNegocioTest`, `OperacionMostradorServiceTests` | Cubierto |
| Informa al dueño y cajeros | `GET /api/negocios/{id}` devuelve `suspendido` y `avisoEstado` | Cubierto por la API, sin prueba automática |
| Permite reactivar | `SuspensionNegocioTest` | Cubierto |

## Pendientes conocidos
- **Autenticación real:** el acceso usa sesiones con token y roles verificados, pero las cuentas de dueño y administrador salen de configuración (`loyalty.auth.duenos`, `loyalty.auth.admin`). Una cuenta de dueño nueva no queda ligada automáticamente a su negocio.
- **Pruebas de extremo a extremo por HTTP:** hoy se verificaron a mano en la app local. Falta automatizarlas.
