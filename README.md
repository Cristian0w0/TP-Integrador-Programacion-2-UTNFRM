# TP Integrador de Programacion-2 UTN-FRM
# Sistema de Gestión de Pedidos - Food Store

## Descripción

Este proyecto consiste en un sistema de gestión de pedidos desarrollado en Java como trabajo integrador de Programación II.

El sistema permite administrar:

* Categorías
* Productos
* Usuarios
* Pedidos
* Detalles de pedidos

Toda la persistencia de datos se realiza mediante JDBC utilizando MySQL.

---

## Tecnologías utilizadas

* Java 17+
* JDBC
* MySQL
* XML (persistence.xml)
* NetBeans 25

---

## Configuración de base de datos

### 1. Crear base de datos

Ejecutar el script:

```sql
source schema.sql;
```

o importar el archivo `schema.sql`.

---

### 2. Configurar conexión

Editar:

```text
src/resources/persistence.xml
```

Completar:

```xml
<property name="db.url" value="jdbc:mysql://localhost:3306/food_store"/>
<property name="db.user" value="root"/>
<property name="db.password" value="tu_password"/>
<property name="db.driver" value="com.mysql.cj.jdbc.Driver"/>
```

---

### 3. Agregar conector JDBC

Agregar el archivo `.jar` del conector MySQL al proyecto.

Ejemplo:

```text
mysql-connector-j-9.3.0.jar
```

---

## Ejecución

1. Abrir el proyecto en NetBeans.
2. Configurar la conexión.
3. Ejecutar la clase:

```text
Main.java
```

---

## Funcionalidades

### Categorías

* Crear
* Listar
* Editar
* Eliminar

### Productos

* Crear
* Listar
* Listar por categoría
* Editar
* Eliminar

### Usuarios

* Crear
* Listar
* Editar
* Eliminar

### Pedidos

* Crear pedidos con múltiples detalles
* Cálculo automático de subtotal y total
* Actualización de estado
* Actualización de forma de pago
* Eliminación lógica con transacción
