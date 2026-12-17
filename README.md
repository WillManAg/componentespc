# **ComponentesPC**

Aplicación web transaccional orientada a la venta de componentes informáticos.

## **Integrantes**

* William Marín
* Aaron Montero  
* Juan García

## **Tecnologías**

* Java 25  
* Apache Tomcat 11  
* Maven  
* Hibernate ORM  
* MariaDB  
* Jakarta Servlet y JSP  
* JSTL

## **Instalación**

1. Clonar el repositorio.  
2. Ejecutar `sql/01-estructura.sql` sobre una instalación de MariaDB sin la base de datos previamente poblada.  
3. Ejecutar `sql/02-catalogo.sql` sobre la base de datos componentespc.  
4. Copiar `config/hibernate.cfg.example.xml` a `src/main/resources/hibernate.cfg.xml`.  
5. Configurar las credenciales de MariaDB.  
6. Importar el proyecto Maven en el IDE.  
7. Compilar y desplegar en Apache Tomcat 11\.

## **Acceso**

[http\://localhost:8080/componentespc/catalogo](http://localhost:8080/componentespc/catalogo)

## **Funcionalidades implementadas — Hito 3**

* Registro e inicio de sesión.  
* Gestión de sesiones y roles.  
* Almacenamiento externo de contraseñas mediante hashes PBKDF2.  
* Catálogo y filtros de productos.  
* Detalle de producto.  
* Carrito de compra.  
* Compra simulada mediante transacciones Hibernate.  
* Actualización automática de existencias.  
* Administración CRUD de productos.  
* Validación de formularios y protección de operaciones mediante tokens CSRF.

## **Administración**

Para crear un administrador, registrar primero una cuenta desde la aplicación y modificar su rol a `ADMINISTRADOR` en la tabla usuario. Después, iniciar sesión nuevamente.

El fichero externo de contraseñas se genera automáticamente durante el registro y se almacena, por defecto, en `~/.componentespc/passwords.txt`.

