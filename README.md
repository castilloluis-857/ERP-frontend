<div align="center">

# 🖥️ ERP Tony — Frontend

### Cliente de escritorio desarrollado con JavaFX 21 y Java 21

Aplicación de escritorio para la gestión integral de inventario, clientes, usuarios y ventas, diseñada para trabajar junto al backend ERP Tony mediante una API REST segura basada en JWT.

<br>

![Java](https://img.shields.io/badge/Java-21-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![JavaFX](https://img.shields.io/badge/JavaFX-21-0A66C2?style=for-the-badge)
![Maven](https://img.shields.io/badge/Maven-3.8+-C71A36?style=for-the-badge&logo=apachemaven&logoColor=white)
![JWT](https://img.shields.io/badge/JWT-Secured-black?style=for-the-badge)
![Desktop](https://img.shields.io/badge/Desktop-JavaFX-success?style=for-the-badge)

<br>

**🖥️ JavaFX • 🔐 JWT • 📦 Inventario • 👥 Clientes • 🧾 Ventas**

</div>

---

# 📖 Tabla de Contenidos

- [Descripción](#-descripción)
- [Características](#-características)
- [Capturas de Pantalla](#-capturas-de-pantalla)
- [Tecnologías](#-tecnologías)
- [Arquitectura](#-arquitectura)
- [Estructura del Proyecto](#-estructura-del-proyecto)
- [Instalación](#-instalación)
- [Comunicación con el Backend](#-comunicación-con-el-backend)
- [Gestión de Sesión](#-gestión-de-sesión)
- [Control de Acceso por Rol](#-control-de-acceso-por-rol)
- [Decisiones de Diseño](#-decisiones-de-diseño)
- [Roadmap](#-roadmap)
- [Licencia](#-licencia)

---

# 🎯 Descripción

**ERP Tony Frontend** es una aplicación de escritorio desarrollada con **JavaFX 21** que proporciona una interfaz moderna e intuitiva para la gestión diaria de un negocio.

La aplicación se comunica con el backend mediante peticiones HTTP autenticadas y permite administrar productos, categorías, clientes, ventas y usuarios desde una única interfaz centralizada.

Su diseño sigue una arquitectura desacoplada donde toda la lógica de negocio y persistencia reside en el servidor, mientras que el cliente se encarga exclusivamente de la presentación, navegación y experiencia de usuario.

---

# ✨ Características

## 🔐 Seguridad

- Inicio de sesión mediante JWT.
- Gestión centralizada de sesión.
- Control de acceso basado en roles.
- Protección de operaciones administrativas.

## 📦 Gestión de Inventario

- Alta, edición y eliminación de productos.
- Organización mediante categorías.
- Búsqueda y filtrado instantáneo.
- Actualización visual en tiempo real.

## 👥 Gestión de Clientes

- Registro de nuevos clientes.
- Edición de información existente.
- Búsquedas rápidas por nombre o identificación.
- Historial conservado en el sistema.

## 🧾 Punto de Venta (POS)

- Registro de ventas.
- Selección de clientes.
- Gestión de carrito de compra.
- Cálculo automático de subtotales y total.
- Validación de stock disponible.

## 👤 Gestión de Usuarios

- Administración de cuentas.
- Asignación de roles.
- Restricción de funcionalidades según permisos.

## 🎨 Experiencia de Usuario

- Interfaz desarrollada con JavaFX y FXML.
- Navegación modular.
- Componentes reutilizables.
- Diseño orientado a productividad.

---

# 📸 Capturas de Pantalla

> Sustituye las imágenes por capturas reales del proyecto.

## Login

<img width="463" height="343" alt="image" src="https://github.com/user-attachments/assets/dc014608-67fc-44ec-bebf-f5685f4d3124" />

## Gestión de Productos

<img width="1493" height="1017" alt="image" src="https://github.com/user-attachments/assets/eafb169f-940c-4bfd-9b44-24e34dea535d" />


## Gestión de Clientes

<img width="1495" height="1013" alt="image" src="https://github.com/user-attachments/assets/2df76a1c-b5e8-4d91-a911-b6fb163fa376" />


## Punto de Venta

<img width="1496" height="1017" alt="image" src="https://github.com/user-attachments/assets/fc918335-9366-454a-94dd-0536ccffb0bf" />

<img width="1498" height="1020" alt="image" src="https://github.com/user-attachments/assets/a3402929-9b71-4e1e-80be-b90d4ceafdfd" />

---

# 🛠 Tecnologías

| Componente | Tecnología | Versión |
|------------|------------|----------|
| Lenguaje | Java | 21 |
| Framework UI | JavaFX | 21 |
| Vistas | FXML | Estándar |
| JSON | Jackson Databind | 2.17.1 |
| Fechas | Jackson JSR310 | 2.17.1 |
| Serialización | Gson | 2.11 |
| Cliente HTTP | Java HttpClient | JDK |
| PDF | OpenPDF | 1.3.30 |
| Testing | JUnit 5 | 5.12.1 |
| Build Tool | Maven | 3.8+ |

---

# 🏛 Arquitectura

La aplicación sigue una arquitectura inspirada en el patrón MVC, separando claramente la interfaz gráfica, la lógica de interacción y la comunicación con el backend.

```text
FXML
  ↓
Controller
  ↓
Service
  ↓
REST API
  ↓
Spring Boot Backend
```

---

# 📂 Estructura del Proyecto

```text
src
└── main
    ├── java
    │   └── com.tony.erp
    │
    │       ├── controller
    │       │   ├── LoginController.java
    │       │   ├── DashboardController.java
    │       │   ├── ProductController.java
    │       │   ├── ClientController.java
    │       │   ├── SaleController.java
    │       │   └── UserManagementController.java
    │       │
    │       ├── model
    │       │   ├── User.java
    │       │   ├── Role.java
    │       │   ├── Product.java
    │       │   ├── Category.java
    │       │   ├── Client.java
    │       │   ├── Sale.java
    │       │   └── SaleItem.java
    │       │
    │       ├── util
    │       │   ├── BaseHttpService.java
    │       │   ├── SessionManager.java
    │       │   ├── AlertUtil.java
    │       │   ├── UserService.java
    │       │   ├── ProductService.java
    │       │   ├── ClientService.java
    │       │   └── SaleService.java
    │       │
    │       └── ERPApplication.java
    │
    └── resources
        └── com.tony.erp
            ├── login-view.fxml
            ├── dashboard-view.fxml
            ├── products-view.fxml
            ├── clients-view.fxml
            ├── sales-view.fxml
            └── users-view.fxml
```

---

# 🎮 Controladores

Los controladores gestionan la interacción entre la interfaz gráfica y la capa de servicios.

| Controlador | Responsabilidad |
|------------|----------------|
| `LoginController` | Autenticación de usuarios |
| `DashboardController` | Navegación principal |
| `ProductController` | Gestión de productos |
| `ClientController` | Gestión de clientes |
| `SaleController` | Punto de venta |
| `UserManagementController` | Administración de usuarios |

---

# 📦 Modelos

Los modelos representan las estructuras de datos intercambiadas con la API REST.

- User
- Role
- Product
- Category
- Client
- Sale
- SaleItem

---

# 🔧 Servicios y Utilidades

| Clase | Función |
|---------|---------|
| `BaseHttpService` | Infraestructura común para peticiones HTTP |
| `SessionManager` | Gestión centralizada de sesión |
| `AlertUtil` | Creación de alertas y diálogos |
| `UserService` | Operaciones relacionadas con usuarios |
| `ProductService` | Operaciones relacionadas con productos |
| `ClientService` | Operaciones relacionadas con clientes |
| `SaleService` | Operaciones relacionadas con ventas |

---

# 🚀 Instalación

## Requisitos

- Java 21
- Maven 3.8+
- Backend ERP Tony en ejecución

---

## Clonar el repositorio

```bash
git clone https://github.com/tu-usuario/erp-tony-frontend.git

cd erp-tony-frontend
```

---

## Compilar el proyecto

```bash
mvn clean install
```

---

## Ejecutar la aplicación

```bash
mvn javafx:run
```

---

# 📡 Comunicación con el Backend

La aplicación utiliza el cliente HTTP nativo de Java para comunicarse con la API REST.

```text
JavaFX Client
      │
      ▼
 HttpClient
      │
      ▼
 Spring Boot API
      │
      ▼
 MySQL
```

Todas las operaciones protegidas incluyen automáticamente el token JWT almacenado en sesión.

---

# 🔐 Gestión de Sesión

Tras una autenticación correcta:

1. El usuario introduce sus credenciales.
2. El backend valida la información.
3. Se genera un token JWT.
4. El token se almacena temporalmente en memoria.
5. Las siguientes peticiones utilizan automáticamente dicho token.

```http
Authorization: Bearer <jwt-token>
```

La sesión se gestiona de forma centralizada mediante la clase:

```java
SessionManager
```

---

# 👮 Control de Acceso por Rol

La interfaz adapta dinámicamente las funcionalidades visibles según los permisos del usuario autenticado.

| Funcionalidad | ADMIN | EMPLOYEE |
|---------------|:---:|:---:|
| Inventario | ✅ | ✅ |
| Clientes | ✅ | ✅ |
| Ventas | ✅ | ✅ |
| Gestión de usuarios | ✅ | ❌ |

Esto garantiza una experiencia coherente y alineada con las políticas de seguridad definidas en el backend.

---

# 🧠 Decisiones de Diseño

## Separación Cliente-Servidor

Toda la lógica de negocio reside en el backend.

El frontend se centra exclusivamente en:

- Presentación.
- Navegación.
- Validaciones de interfaz.
- Consumo de API.

---

## Uso de FXML

FXML permite separar la lógica Java de la definición visual de la interfaz, facilitando el mantenimiento y la escalabilidad del proyecto.

---

## Gestión Centralizada de Sesión

La autenticación se controla desde un único punto mediante `SessionManager`, evitando duplicación de lógica entre controladores.

---

## HTTP Nativo

La aplicación utiliza `HttpClient` incluido en el JDK, reduciendo dependencias externas y simplificando el mantenimiento.

---

## Arquitectura Modular

Cada módulo funcional está desacoplado y organizado mediante controladores especializados, favoreciendo la reutilización de componentes y la mantenibilidad.

---

# 🗺 Roadmap

- [x] Autenticación JWT
- [x] Gestión de productos
- [x] Gestión de clientes
- [x] Punto de venta
- [x] Gestión de usuarios
- [x] Control de acceso por roles
- [ ] Tema oscuro
- [ ] Internacionalización (i18n)
- [ ] Instalador multiplataforma
- [ ] Actualizaciones automáticas
- [ ] Tests de interfaz
- [ ] Integración continua (CI/CD)

---

# 📄 Licencia

Este proyecto está licenciado bajo la licencia **MIT**.

Puedes utilizarlo, modificarlo y distribuirlo libremente respetando los términos establecidos en el archivo [`LICENSE`](LICENSE).

---

<div align="center">

### ⭐ Gracias por visitar ERP Tony Frontend

Aplicación de escritorio desarrollada con JavaFX para la gestión integral de inventario, clientes, usuarios y ventas.

Construido con **Java 21**, **JavaFX 21** y comunicación segura mediante **JWT**.

Si te ha parecido interesante, considera apoyar el proyecto dejando una estrella en GitHub.

</div>
