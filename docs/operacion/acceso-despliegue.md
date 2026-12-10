# Cómo acceder al despliegue

La aplicación ya está corriendo en Render. No hay que instalar nada: solo abrir la URL que corresponda a tu rol.

**URL base:** https://loyaltyaccess.onrender.com

## Enlaces por rol

| Rol | Enlace | Para qué entrar |
|---|---|---|
| Dueño de negocio | https://loyaltyaccess.onrender.com/dueno.html | Configurar el programa, premios, cajeros, ver historial y revertir canjes |
| Administrador de la plataforma | https://loyaltyaccess.onrender.com/admin.html | Aprobar, suspender o reactivar negocios |
| Operador / cajero | https://loyaltyaccess.onrender.com/mostrador.html | Registrar compras y canjear premios en el punto de venta |
| Cliente | https://loyaltyaccess.onrender.com/tarjeta.html | Ver su saldo y premios disponibles (tarjeta digital) |

También puedes entrar por https://loyaltyaccess.onrender.com/index.html y elegir la pantalla desde ahí.

## Credenciales

- **Dueño:** ID del negocio + correo + clave que te haya dado el administrador.
- **Administrador:** clave de administrador (la tiene quien gestiona la cuenta de Render).
- **Cajero:** ID del negocio + PIN que le asigne el dueño.
- **Cliente:** no necesita clave; accede con el código QR o el enlace de su tarjeta.

Nadie comparte claves por chat ni las guarda en texto plano. Si perdiste una clave, pide que te la regeneren.

## Cosas que hay que saber antes de entrar

- El plan de Render es **free**: si nadie usó la app en los últimos 15 minutos, el servicio está "dormido" y la primera carga tarda unos segundos en responder. Es normal, solo espera.
- Las sesiones se guardan en memoria del servidor: si el servicio se reinicia (por ejemplo, tras un nuevo despliegue), todos tienen que volver a iniciar sesión.
- La base de datos es la compartida de Supabase. Lo que hagas ahí afecta a todo el equipo, así que ten cuidado con pruebas que generen datos basura.

## Si algo no carga

1. Espera unos segundos y recarga (puede estar "despertando" el servicio).
2. Revisa que la URL tenga `/dueno.html`, `/admin.html`, `/mostrador.html` o `/tarjeta.html` según tu rol.
3. Si sigue sin responder, avisa en el canal del equipo: puede que haya un despliegue en curso.

## Cómo "despertar" el servicio si está dormido

El plan free de Render apaga el servicio tras 15 minutos sin tráfico. No hay botón de "encender": simplemente **abre cualquiera de los enlaces de arriba** y espera. La primera petición tarda entre 30 y 60 segundos en responder mientras Render levanta el contenedor de nuevo; después funciona normal hasta que vuelva a quedar inactivo.

Si quieren evitar que se duerma (por ejemplo, antes de una demo o entrega), hay dos opciones, ninguna necesita que yo esté presente:

- **Antes de usarla:** alguien del equipo abre el enlace 1-2 minutos antes de que la necesiten, para que termine de "despertar" con tiempo.
- **Que no se duerma nunca:** configurar un servicio gratuito de monitoreo (como [UptimeRobot](https://uptimerobot.com) o [cron-job.org](https://cron-job.org)) que haga ping a `https://loyaltyaccess.onrender.com/` cada 10 minutos. Cualquiera del equipo con acceso a la cuenta de Render puede crear esa cuenta de monitoreo; no requiere tocar el código ni el repositorio.
- La otra alternativa real es pasar el servicio a un **plan de pago** de Render (no duerme), pero eso implica costo mensual — es decisión del equipo, no algo que se configure en el repositorio.
