# Banco Platinum

## Descripción del proyecto

Banco Platinum es una aplicación web desarrollada para apoyar la gestión de clientes, cuentas corrientes y transferencias bancarias, permitiendo a los ejecutivos acceder a las operaciones mediante un sistema de autenticación.

El proyecto incorpora herramientas de automatización de pruebas e integración continua, con el propósito de verificar el funcionamiento de la aplicación durante su desarrollo.

## Tecnologías utilizadas

- Java 17.
- Java EE y JSP.
- Apache Maven.
- Apache Tomcat 9.
- MySQL.
- JUnit 5.
- Cucumber.
- Selenium WebDriver.
- Git y GitHub.

## Funcionalidades

- Autenticación de ejecutivos.
- Registro y actualización de clientes.
- Administración de cuentas corrientes.
- Transferencias bancarias simuladas.
- Consulta del historial de transferencias.
- Panel de información general.

## Configuración de la base de datos

El script de creación se encuentra en:

`database/Cuentas_clientes.sql`

La conexión requiere configurar las variables de entorno `PLATINUM_DB_USER` y `PLATINUM_DB_PASSWORD`.

La clase `InicializarDatos.java` permite registrar el ejecutivo de prueba.

## Ejecución de pruebas

Para ejecutar las pruebas automatizadas:

`mvn test`

Las pruebas de interfaz requieren que Tomcat y MySQL estén iniciados y que la aplicación se encuentre desplegada.

## Generación del artefacto

`mvn package`

El archivo generado se encuentra en:

`target/CtaCorriente.war`

## Integración continua

El proyecto contempla la utilización de Jenkins para automatizar la compilación y ejecución de pruebas, junto con JFrog Artifactory para almacenar los artefactos generados.

## Alcance

Aplicación desarrollada con fines académicos. Las transferencias bancarias son simuladas y no realizan operaciones financieras reales.