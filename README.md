<div align="center">

<img src="https://capsule-render.vercel.app/api?type=waving&color=0:6d28d9,50:a855f7,100:ec4899&height=300&section=header&text=LoyaltyAccess&fontSize=90&fontColor=ffffff&fontAlignY=38&animation=fadeIn&desc=Tarjetas%20de%20lealtad%20digitales%20con%20QR%20para%20peque%C3%B1os%20negocios&descSize=26&descAlignY=62" alt="LoyaltyAccess" width="100%" />

</div>

<div align="center">

![Estado](https://img.shields.io/badge/Estado-En%20desarrollo-f59e0b?style=for-the-badge&logo=github&logoColor=white)
![Metodología](https://img.shields.io/badge/Metodolog%C3%ADa-Scrum-6d28d9?style=for-the-badge&logo=jira&logoColor=white)

<br/>

**Premia a tus clientes frecuentes de forma ágil, cómoda y segura, usando únicamente tu celular y tu laptop.**

<br/>

[![Producto](https://img.shields.io/badge/🎯_Producto-6d28d9?style=for-the-badge)](#-producto)
[![Requisitos](https://img.shields.io/badge/📋_Requisitos-2563eb?style=for-the-badge)](#-requisitos)
[![Artefactos](https://img.shields.io/badge/🧩_Artefactos-0891b2?style=for-the-badge)](#-artefactos)
[![Repositorio](https://img.shields.io/badge/📂_Repositorio-059669?style=for-the-badge)](#-estructura-del-repositorio)
[![Bitácoras](https://img.shields.io/badge/📊_Bitácoras-d97706?style=for-the-badge)](#-bitácoras)
[![Entregas](https://img.shields.io/badge/🎬_Entregas-FF0000?style=for-the-badge)](#-entregas)
[![Competencias](https://img.shields.io/badge/🏅_Competencias-dc2626?style=for-the-badge)](#-competencias)
[![Equipo](https://img.shields.io/badge/👥_Equipo-ec4899?style=for-the-badge)](#-equipo)

</div>

---

## 🎯 Producto

> **LoyaltyAccess** es una aplicación web para crear y operar programas de lealtad **por sellos o por puntos**. El cliente recibe una tarjeta digital con un **código QR único**, no instala ninguna app, y sus sellos o puntos se acumulan automáticamente cada vez que se escanea.

El problema: las tarjetas de cartón se pierden, se falsifican o se llenan sin control, y las soluciones digitales suelen exigir un punto de venta o equipo especial. **LoyaltyAccess funciona desde el navegador de un celular o una laptop**, sin inversión ni conocimientos técnicos.

### ✨ ¿Cómo funciona?

```mermaid
flowchart LR
    A([👤 Cliente se registra]) --> B[📱 Obtiene su tarjeta con QR]
    B --> C[📷 Escanea el código QR]
    C --> D[⭐ Acumula visitas/puntos]
    D --> E([🎁 Canjea su premio])

    style A fill:#6d28d9,color:#fff,stroke:none
    style C fill:#2563eb,color:#fff,stroke:none
    style E fill:#ec4899,color:#fff,stroke:none
```

---

## 📋 Requisitos

Especificaciones funcionales y no funcionales del sistema:

[![Requisitos funcionales](https://img.shields.io/badge/✅_Requisitos-Funcionales-2563eb?style=for-the-badge)](docs/requisitos/requisitos%20funcionales.md)
[![Requisitos no funcionales](https://img.shields.io/badge/🛡️_Requisitos-No_funcionales-0891b2?style=for-the-badge)](docs/requisitos/requisitos%20no%20funcionales.md)

---

## 🧩 Artefactos

Documentos clave del diseño y desarrollo del producto:

| | Artefacto | Qué contiene | |
|:-:|:--|:--|:-:|
| 📘 | **Descripción de producto** | Objetivo, usuarios, escenarios y propuesta de valor | [![Ver](https://img.shields.io/badge/Ver-6d28d9?style=flat-square)](docs/producto/descripcion%20de%20producto.md) |
| 🎭 | **Casos de uso** | Cómo interactúan los actores con el sistema | [![Ver](https://img.shields.io/badge/Ver-2563eb?style=flat-square)](docs/artefactos/casos%20de%20uso.md) |
| 🗂️ | **Diagramas de clases** | Modelo de dominio y patrones de diseño aplicados | [![Ver](https://img.shields.io/badge/Ver-0891b2?style=flat-square)](docs/artefactos/diagramas%20de%20clases.md) |
| 📝 | **Historias de usuario** | Necesidades de los usuarios y criterios de aceptación | [![Ver](https://img.shields.io/badge/Ver-ec4899?style=flat-square)](docs/artefactos/historias%20de%20usuario.md) |

---

## 📂 Estructura del Repositorio

*Organización actual de las carpetas y archivos del proyecto:*

```text
loyaltyaccess/
├── 📁 .github/
│   └── 📁 workflows/        # Automatizaciones y CI/CD
├── 📁 docs/                 # Documentación del proyecto
│   ├── 📁 artefactos/       # Casos de uso, diagramas e historias de usuario
│   ├── 📁 bitacoras/        # Seguimiento semanal
│   ├── 📁 competencias/     # Competencias específicas y genéricas
│   ├── 📁 entregables/      # Entregas mensuales en video
│   ├── 📁 producto/         # Descripción del producto
│   └── 📁 requisitos/       # Requisitos funcionales y no funcionales
├── 📁 src/                  # Código fuente de la aplicación
├── 📄 .gitignore
├── 📄 LICENSE
└── 📄 README.md
```

---

## 📊 Bitácoras

Seguimiento semanal y reportes de desarrollo del equipo, todo reunido en un solo lugar:

[![Ver todas las bitácoras](https://img.shields.io/badge/📊_Ver_todas_las_bitácoras-d97706?style=for-the-badge)](docs/bitacoras/)

| Bitácora | Entrega |
|:--|:-:|
| [Contribución — 1.ª entrega](docs/bitacoras/bitacora%20de%20contribucionpd1.md) | 1 |
| [Weekly 1](docs/bitacoras/bitacora%20weekly1.md) | 1 |
| [Sprints](docs/bitacoras/sprints%20segunda%20entrega.md) | 2 |
| [Reuniones](docs/bitacoras/bitacora%20de%20reuniones.md) | 2 |
| [Contribución — 2.ª entrega](docs/bitacoras/bitacora%20de%20contribucionpd2.md) | 2 |

---

## 🎬 Entregas

Cada mes presentamos el avance del proyecto en un video:

<div align="center">

| Entrega | Contenido | Enlace |
| :---: | :--- | :---: |
| **Entrega 1** | [📄 Ver Resumen y Detalles](docs/entregables/primera%20entrega.md) | [![Ver en YouTube](https://img.shields.io/badge/-FF0000?style=for-the-badge&logo=youtube&logoColor=white)](https://youtu.be/N_dXznND_VM) |
| **Entrega 2** | [📄 Ver Resumen y Cambios](docs/entregables/segunda%20entrega.md) | [![Ver en YouTube](https://img.shields.io/badge/-FF0000?style=for-the-badge&logo=youtube&logoColor=white)](https://youtu.be/MO43SxSPICg?si=7U6mSmDo8vN4wqTA) |
</div>

> Los enlaces de las siguientes entregas se irán adjuntando conforme se publiquen.

---

## 🏅 Competencias

Competencias desarrolladas a lo largo del proyecto:

[![Específicas](https://img.shields.io/badge/🎓_Competencias-Específicas-6d28d9?style=for-the-badge)](docs/competencias/especificas.md)
[![Genéricas](https://img.shields.io/badge/🌐_Competencias-Genéricas-2563eb?style=for-the-badge)](docs/competencias/genericas.md)

Segunda entrega:

[![Específicas 2](https://img.shields.io/badge/🎓_Específicas-2.ª_entrega-6d28d9?style=for-the-badge)](docs/Actualizacion%20de%20competencias/espec%C3%ADficas.md)
[![Genéricas 2](https://img.shields.io/badge/🌐_Genéricas-2.ª_entrega-2563eb?style=for-the-badge)](docs/Actualizacion%20de%20competencias/genericas.md)

---

## 🚀 Cómo ejecutar el proyecto

Requisito: **Java 21**. Si lo instalaste en `~/.local/jdk`, `scripts/ejecutar.sh` lo detecta solo.

### Sin credenciales (base de datos en memoria)

```bash
scripts/ejecutar.sh --local
```

Páginas: `http://localhost:8080/tarjeta.html` (tarjeta del cliente) y `http://localhost:8080/mostrador.html` (mostrador).

### Con Supabase

Crea el archivo `~/.config/loyaltyaccess/env` (fuera del repositorio) con tus valores:

```bash
export SUPABASE_DB_URL="jdbc:postgresql://<host>:5432/postgres"
export SUPABASE_DB_USER="<usuario>"
export SUPABASE_DB_PASSWORD="<contraseña>"
```

Después ejecuta `scripts/ejecutar.sh`. Nunca subas ese archivo ni sus valores al repositorio.

### Pruebas

```bash
sh ./mvnw test
```

La prueba de contexto completo solo corre cuando `SUPABASE_DB_URL` está definida.

## 🔌 Endpoints principales

> La autenticación de dueño y administrador (B05, B30) está pendiente. Hoy los endpoints siguen el mismo criterio abierto del resto de la API.

| Área | Método | Ruta | Descripción |
|---|---|---|---|
| Negocios | `POST` | `/api/negocios` | Registrar un negocio |
| Negocios | `GET` | `/api/negocios`, `/api/negocios/{id}` | Listar y consultar negocios |
| Negocios | `PATCH` | `/api/negocios/{id}/suspender` | Suspender con motivo |
| Negocios | `PATCH` | `/api/negocios/{id}/reactivar` | Reactivar |
| Plantillas | `GET` `POST` `PUT` | `/api/plantillas`, `/api/plantillas/{id}` | Administrar plantillas |
| Plantillas | `POST` | `/api/plantillas/configurar-regla` | Crear regla desde plantilla |
| Programa | `GET` `PUT` | `/api/negocios/{id}/programa-lealtad` | Consultar y configurar el programa |
| Premios | `GET` `POST` | `/api/negocios/{id}/premios/catalogo` | Listar y crear premios |
| Premios | `PUT` | `/api/negocios/{id}/premios/catalogo/{premioId}` | Editar premio |
| Premios | `PATCH` | `/api/negocios/{id}/premios/catalogo/{premioId}/estado` | Activar o desactivar premio |
| Mostrador | `GET` | `/api/negocios/{id}/clientes/buscar?q=` | Identificar cliente por QR, código corto o teléfono |
| Mostrador | `POST` | `/api/negocios/{id}/compras` | Registrar compra o visita (requiere `Idempotency-Key`) |
| Mostrador | `GET` | `/api/negocios/{id}/premios/canjeables?q=` | Premios que el cliente puede canjear |
| Mostrador | `POST` | `/api/negocios/{id}/canjes` | Canjear premio |
| Mostrador | `POST` | `/api/negocios/{id}/premios/catalogo/canjes` | Canjear desde el catálogo |
| Movimientos | `GET` | `/api/negocios/{id}/movimientos?tipo=&limite=` | Historial del negocio |
| Movimientos | `POST` | `/api/negocios/{id}/movimientos/{movimientoId}/anulacion` | Revertir un canje con motivo |
| Clientes | `GET` | `/api/negocios/{id}/clientes/frecuentes?dias=&limite=` | Clientes con más compras |
| Clientes | `GET` | `/api/negocios/{id}/clientes/inactivos?dias=` | Clientes sin actividad |
| Tarjeta | `GET` | `/tarjeta/{codigoCorto}`, `/api/tarjetas/{codigoCorto}` | Página y datos de la tarjeta del cliente |
| Usuarios | `POST` | `/api/usuarios` | Crear usuario (dueño), con clave en hash |
| Operador | `POST` | `/api/operador/acceso`, `/api/operador/salir` | Acceso y salida del operador |

## 👥 Equipo

<div align="center">

| 👤 Integrante | 🎭 Rol |
|:---|:---|
| **Rodrigo Salazar** | 📋 Scrum Master |
| **Freddy Correa** | 💼 Product Owner |
| **Jose Correa** | ⚙️ Developer |
| **Rodrigo Rivera** | ⚙️ Developer |
| **Mauricio Álvarez** | ⚙️ Developer |

# Tabla de contribución individual — LoyaltyAccess

La tabla de contribución está basada en los issues asignados a cada integrante. El porcentaje corresponde a una distribución igualitaria propuesta por el equipo, no a una medición individual del esfuerzo.

## Contribuciones realizadas

| Integrante       | Contribuciones                                                                                                                                                                                                                                                                   | Issues                                                       |
|------------------|----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|--------------------------------------------------------------|
| Rodrigo Salazar  | Coordinación del equipo, distribución de actividades, elaboración del diagrama de clases y requisitos funcionales. Configuración inicial de Spring Boot, conexión con Supabase, CRUD de usuarios y documentación de sprints.                                                     | \#1, \#2, \#6, \#7, \#19, \#21, \#37, \#41, \#44, \#52, \#54 |
| José Correa      | Elaboración de requisitos funcionales y diagramas de casos de uso. Desarrollo de la búsqueda de clientes mediante QR, código corto y teléfono, tarjeta digital y pantalla de mostrador para registrar compras y canjear premios. Elaboración y publicación del video de entrega. | \#1, \#2, \#49, \#56, \#71, \#81, \#82, \#83                 |
| Freddy Correa    | Elaboración de historias de usuario, matriz de trazabilidad de requisitos no funcionales, presentación de avances y documentación de la evolución del producto. Organización de la documentación del repositorio.                                                                | \#4, \#11, \#51, \#57, \#58                                  |
| Rodrigo Rivera   | Elaboración de requisitos no funcionales, documentación de reuniones y refinamiento de historias de usuario mediante criterios de aceptación.                                                                                                                                    | \#3, \#10, \#48                                              |
| Mauricio Álvarez | Elaboración de la matriz de trazabilidad de requisitos funcionales, documentación de reuniones, acuerdos y responsabilidades, y elaboración del video descriptivo de la primera entrega.                                                                                         | \#9, \#50, \#53                                              |

## Actividades asignadas para la tercera entrega

| Integrante       | Actividades                                                                                                                                                             | Issues                               | Participación acordada (propuesta) |
|------------------|-------------------------------------------------------------------------------------------------------------------------------------------------------------------------|--------------------------------------|------------------------------------|
| Rodrigo Salazar  | Jerarquía de usuarios, seguridad de contraseñas y PIN, acumulación automática de puntos, reversión de canjes y actualización de matrices de trazabilidad.               | \#72, \#73, \#74, \#87, \#92         | 16⅔ %                              |
| José Correa      | Búsqueda de clientes, tarjeta digital y pantalla de mostrador.                                                                                                          | \#81, \#82, \#83                     | 16⅔ %                              |
| Freddy Correa    | Panel del dueño, consulta de saldo y premios, historial de movimientos, pruebas de aceptación y respaldo de la base de datos.                                           | \#84, \#90, \#91, \#97, \#98         | 16⅔ %                              |
| Rodrigo Rivera   | Autenticación por roles, Spring Security, gestión de cajeros, reglas de acumulación, manejo de errores y documentación técnica.                                         | \#75, \#78, \#88, \#96, \#101, \#102 | 16⅔ %                              |
| Mauricio Álvarez | Registro y aprobación de negocios, generación de tarjetas digitales, canje de premios y panel de administración.                                                        | \#76, \#80, \#89, \#99               | 16⅔ %                              |
| Salomón Balam    | Suspensión y reactivación de negocios, plantillas de programas de lealtad, notificaciones mediante Observer, despliegue en la nube e integración de la entidad Negocio. | \#77, \#79, \#85, \#86, \#103        | 16⅔ %                              |
| **Total**        |                                                                                                                                                                         |                                      | **100 %**                          |

</div>
