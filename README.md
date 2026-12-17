# 🍽️ TriniaRMS — Sistema TPV para Hostelería

**TriniaRMS** es una aplicación de Punto de Venta (TPV) para hostelería inspirada en soluciones profesionales como *Hosteltáctil*, desarrollada como Proyecto Fin de Ciclo de **Desarrollo de Aplicaciones Multiplataforma (DAM)**.

Combina una interfaz táctil de escritorio construida en **Java Swing** con un motor backend basado en **Spring Boot**, **Spring Data JPA** y **MySQL**, integrando además una **API REST** para futuras ampliaciones (comanderos móviles o pantallas de cocina).

---

## ✨ Características principales

* **Interfaz TPV Táctil:** Diseño optimizado para pantallas táctiles con botones grandes, bordes redondeados, escalado dinámico de resolución y paginación automática de categorías (14 por página) y productos (34 por página).
* **Gestión de Salones y Mesas:** Selección visual de mesas agrupadas por zonas (*Salón*, *Terraza*, *Barra*, *VIP*) con indicador de estado en tiempo real (*Libre* / *Ocupada*).
* **Control de Comandas y Cocina:** Apertura de tickets por mesa, modificación de cantidades, notas/comentarios por línea, envío a cocina e impresión de pre-cuenta (proforma).
* **Facturación y Cobros Flexibles:**
  * Cobro rápido directo en efectivo.
  * Ventana de cobro detallado con soporte para pagos en **Efectivo**, **Tarjeta**, **Bizum** y pagos mixtos, con cálculo automático del cambio a devolver.
  * Generación de **Factura Simplificada** con los datos fiscales configurables del establecimiento.
* **Arqueo y Cierre de Caja (Cierre Z):** Cálculo automático de ingresos por método de pago desde el último cierre, detección de mesas abiertas pendientes, control de descuadre en cajón e histórico de cierres anteriores.
* **Panel de Administración y Roles:** Control de acceso por usuario (`ADMINISTRADOR` / `CAMARERO`) para gestionar categorías, carta de productos (con copia y gestión automática de imágenes locales), mesas, empleados y datos fiscales de la empresa.
* **API REST Integrada:** Endpoints JSON listos para consultar categorías, productos, mesas activas y comandas abiertas.

---

## 🛠️ Stack Tecnológico

* **Lenguaje:** Java 21
* **Framework Backend:** Spring Boot (WebMVC, Data JPA, Validation)
* **Interfaz Gráfica:** Java Swing (con escalado HiDPI adaptado)
* **Base de Datos:** MySQL 8+ (generación automática de esquema mediante Hibernate)
* **Gestión de Dependencias y Build:** Apache Maven

---

## 🏗️ Arquitectura del Proyecto

El proyecto sigue una **arquitectura por capas** sobre un arranque híbrido (`TriniaBackendApplication`) que inicializa el contexto de Spring Boot y levanta la interfaz Swing inyectando los servicios y repositorios necesarios:

```text
trinia-backend/
├── imagenes_tpv/                  # Almacenamiento local de iconos de categorías y productos
├── empresa.properties             # Configuración fiscal y pie de ticket del establecimiento
└── src/main/java/com/trinia/backend/
    ├── TriniaBackendApplication.java   # Punto de entrada (Spring Boot + EDT Swing)
    ├── config/                         # Inicialización de datos, sesión activa y configuración
    │   ├── DataInitializer.java
    │   ├── EmpresaConfigService.java
    │   └── SesionService.java
    ├── controller/                     # Endpoints REST para integración externa
    │   └── TriniaRestController.java
    ├── model/                          # Entidades JPA (Categoria, Producto, Mesa, Comanda, ListaComanda, Cobro, CierreCaja, Usuario)
    ├── repository/                     # Repositorios Spring Data JPA
    ├── service/                        # Lógica de negocio transaccional y generación de informes
    │   ├── CajaService.java
    │   └── TicketService.java
    └── pos/                            # Capa de presentación (Java Swing)
        ├── panelPrincipal/             # TPV principal, selector de mesas/usuarios, cobros y cierre Z
        └── panelGestiones/             # Mantenimiento de carta, mesas, usuarios y consulta de tickets/cierres
```

---

## 🚀 Instalación y Puesta en Marcha

### 1. Requisitos previos
* **JDK 21** instalado y configurado en el `PATH`.
* **MySQL Server** en ejecución en `localhost:3306`.
* **Apache Maven** (o un IDE como NetBeans / IntelliJ IDEA con soporte Maven).

### 2. Configurar la base de datos
Crea el usuario y permisos en tu servidor MySQL (o modifica las credenciales en `src/main/resources/application.properties`):

```sql
CREATE USER 'trinia_app'@'localhost' IDENTIFIED BY 'contraseñainventada';
GRANT ALL PRIVILEGES ON trinia_rms.* TO 'trinia_app'@'localhost';
FLUSH PRIVILEGES;
```

> **Nota:** No es necesario crear las tablas manualmente. Gracias a `createDatabaseIfNotExist=true` y `spring.jpa.hibernate.ddl-auto=update`, la aplicación crea automáticamente la base de datos `trinia_rms` y todas sus tablas en el primer arranque.

### 3. Clonar y ejecutar el proyecto
```bash
git clone https://github.com/franciscotom28/TriniaRMS.git
cd TriniaRMS
mvn spring-boot:run
```

---

## 📖 Guía Rápida de Uso

1. **Primer acceso:** Al iniciar por primera vez con la base de datos vacía, `DataInitializer` crea automáticamente un usuario administrador por defecto (**`Admin`** con rol `ADMINISTRADOR` y DNI `00000000A`).
2. **Configurar el local:** Accede al **Panel de Gestión** (botón de engranaje/gestión) -> **Empresa** para rellenar el nombre comercial, NIF/CIF, dirección y pie de ticket (se guardan en `empresa.properties`).
3. **Crear carta y mesas:** Desde el mismo panel, da de alta tus **Categorías**, **Productos** (puedes adjuntar imágenes desde tu equipo; el TPV las copiará automáticamente a `imagenes_tpv/`) y **Mesas** por zonas.
4. **Operativa diaria:** Selecciona el camarero activo en la barra superior, elige una mesa o trabaja en barra, añade consumiciones y cierra el ticket mediante **Cobro Rápido** o **Cobrar** (pago detallado). Al finalizar la jornada, realiza el **Cierre de Caja** para generar el Informe Z.

---

## 🌐 Endpoints API REST Disponibles

Con la aplicación en marcha, el servidor embebido expone los siguientes endpoints en `http://localhost:8080/api`:

| Método | Endpoint | Descripción |
| :--- | :--- | :--- |
| `GET` | `/api/categorias` | Devuelve el listado completo de categorías |
| `GET` | `/api/productos` | Devuelve los productos disponibles en carta |
| `GET` | `/api/mesas` | Devuelve las mesas registradas por zona |
| `GET` | `/api/comandas/abiertas` | Devuelve las comandas actualmente abiertas en sala |

---

## 👤 Autor

**Francisco José Tomé Cañada**  
Proyecto Fin de Ciclo — Desarrollo de Aplicaciones Multiplataforma (DAM)