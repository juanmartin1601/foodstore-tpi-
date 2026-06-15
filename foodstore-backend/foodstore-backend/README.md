# Food Store - Backend

Sistema de Gestión de Pedidos de Comida. Backend con menú de consola usando Java, JPA/Hibernate y H2.

## Requisitos

- **JDK 21+** 
- **Gradle 8.7+** o usar el wrapper incluido

## Cómo ejecutar

```bash
# Generar wrapper (solo la primera vez)
gradle wrapper --gradle-version 8.7

# Ejecutar
./gradlew run          # Linux/Mac
gradlew.bat run        # Windows
```

## Menú principal

1. **Gestionar Categorías** Alta, Modificar, Baja lógica, Listado
2. **Gestionar Productos** Alta (asociado a categoría), Modificar, Baja lógica, Listado
3. **Gestionar Usuarios** Alta (con validación de mail único), Modificar, Baja lógica, Listado, Buscar por mail
4. **Gestionar Pedidos** Alta (transacción atómica con reducción de stock), Cambiar estado, Baja lógica, Listado, Filtrar por usuario/estado
5. **Reportes** Productos por categoría, Pedidos por usuario, Pedidos por estado, Total facturado

## Base de datos

H2 en modo archivo (`jdbc:h2:file:./data/jpa_db`). Se crea automáticamente con `hibernate.hbm2ddl.auto=update`. Para reiniciar, eliminar la carpeta `data/`.


