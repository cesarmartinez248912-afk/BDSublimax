# SubliStore 🎨
### Sistema de Gestión para Tienda de Sublimación

---

## ¿Qué incluye?

| Módulo | Funcionalidades |
|--------|----------------|
| **Dashboard** | Tarjetas con estadísticas en tiempo real: pedidos pendientes, en proceso, listos, ventas del mes, clientes y productos |
| **Pedidos** | Crear pedidos con múltiples productos, personalización por ítem, adelanto, fecha de entrega. Cambio de estados con un clic |
| **Clientes** | CRUD completo de clientes con búsqueda |
| **Productos** | CRUD completo con categorías, precio, costo y stock |

---

## Requisitos

- **Java 11 o superior**
- **Maven 3.6+**
- **SQL Server 2017+** (Express funciona perfectamente)
- **IntelliJ IDEA** o **NetBeans** (recomendado IntelliJ)

---

## Instalación paso a paso

### 1. Base de datos

1. Abre **SQL Server Management Studio (SSMS)**
2. Conecta a tu instancia (ej: `localhost` o `.\SQLEXPRESS`)
3. Abre el archivo `sql/schema.sql`
4. Ejecuta el script completo (crea la BD, tablas, datos iniciales)

### 2. Configurar conexión

Edita el archivo:
```
src/main/java/com/sublimacion/database/DatabaseConnection.java
```

Cambia estos valores:
```java
private static final String SERVER   = "localhost";   // Tu servidor
private static final String PORT     = "1433";         // Puerto SQL Server
private static final String DATABASE = "SubliStore";
private static final String USER     = "sa";           // Tu usuario
private static final String PASSWORD = "TuPassword";   // Tu contraseña
```

> **Tip:** Si usas Windows Authentication, cambia la URL a:
> ```java
> private static final String URL =
>     "jdbc:sqlserver://localhost;databaseName=SubliStore;" +
>     "integratedSecurity=true;trustServerCertificate=true;";
> ```

### 3. Abrir en IntelliJ IDEA

1. `File → Open` → Selecciona la carpeta `sublimacion-store`
2. IntelliJ detectará el `pom.xml` y descargará dependencias automáticamente
3. Espera a que Maven sincronice (barra de progreso en la parte baja)
4. Ejecuta `Main.java` → clic derecho → **Run 'Main'**

### 4. Abrir en NetBeans

1. `File → Open Project` → Selecciona la carpeta `sublimacion-store`
2. NetBeans detectará el proyecto Maven
3. Clic derecho en el proyecto → **Build** (descarga dependencias)
4. Clic en **Run Project**

---

## Estructura del proyecto

```
sublimacion-store/
├── pom.xml                          ← Dependencias Maven
├── sql/
│   └── schema.sql                   ← Script de base de datos
└── src/main/java/com/sublimacion/
    ├── Main.java                    ← Punto de entrada
    ├── database/
    │   └── DatabaseConnection.java  ← Configuración BD (EDITAR AQUÍ)
    ├── model/
    │   ├── Producto.java
    │   ├── Cliente.java
    │   ├── Pedido.java
    │   └── DetallePedido.java
    ├── dao/
    │   ├── ProductoDAO.java
    │   ├── ClienteDAO.java
    │   ├── CategoriaDAO.java
    │   └── PedidoDAO.java
    ├── ui/
    │   ├── MainFrame.java           ← Ventana principal con sidebar
    │   ├── DashboardPanel.java      ← Panel de estadísticas
    │   ├── ProductosPanel.java      ← CRUD de productos
    │   ├── ClientesPanel.java       ← CRUD de clientes
    │   └── PedidosPanel.java        ← Gestión de pedidos
    └── util/
        └── UITheme.java             ← Colores, fuentes y estilos
```

---

## Dependencias utilizadas

| Librería | Propósito |
|----------|-----------|
| `mssql-jdbc 12.4` | Driver JDBC para SQL Server |
| `flatlaf 3.4` | Tema visual moderno para Swing |
| `miglayout-swing 11.3` | Layout manager avanzado |

---

## Flujo de uso típico

1. **Agregar cliente** → Panel Clientes → "+ Nuevo Cliente"
2. **Verificar productos** → Panel Productos (ya vienen 12 precargados)
3. **Crear pedido** → Panel Pedidos → "+ Nuevo Pedido"
   - Seleccionar cliente
   - Agregar productos con personalización (ej: "Foto de boda")
   - Ingresar adelanto y fecha de entrega
4. **Cambiar estado** cuando el trabajo avanza:
   - PENDIENTE → EN_PROCESO → LISTO → ENTREGADO
5. **Ver estadísticas** en el Dashboard

---

## Paleta de colores

| Estado | Color |
|--------|-------|
| Pendiente | 🟡 Amarillo |
| En Proceso | 🔵 Azul |
| Listo | 🟢 Verde |
| Entregado | 🟢 Verde oscuro |
| Cancelado | 🔴 Rojo |

---

*SubliStore — Desarrollado con Java Swing + SQL Server*
