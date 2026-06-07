# API de Transacciones Seguras - Orion Innovation (Demo Técnica)

Este proyecto corresponde al backend monolítico y modular desarrollado en **Spring Boot 3** que sirve como motor de persistencia, cifrado y autenticación para la plataforma de control de transacciones de **Orion Innovation**.

El sistema procesa flujos de información financiera sensible aplicando criptografía híbrida y delegando de forma segura el registro transaccional mediante integraciones desacopladas con APIs secundarias.

---

## 🛠️ Stack Tecnológico
* **Lenguaje:** Java 23 (utilizando características modernas de tipado y rendimiento).
* **Framework Principal:** Spring Boot 4.0.6 / 3.x (Spring Data JPA, Spring Security).
* **Seguridad:** Autenticación basada en Cookies `HttpOnly` y firmas criptográficas asimétricas **RSA (RS256)**.
* **Base de Datos:** MariaDB (Configurable por entorno).
* **Documentación:** OpenAPI 3 / Swagger UI incorporado.

---

## 🛡️ Arquitectura de Seguridad Implementada

La demo técnica implementa un modelo de seguridad por capas robusto que cubre el estándar institucional:

1. **Autenticación Asimétrica (JWT con RSA-256):** * Las llaves se configuran desde el entorno mediante strings en Base64. El `JwtService` procesa de forma asimétrica la verificación de firmas digitales usando la **Llave Pública** (`verifyWith(publicKey)`), mitigando riesgos de alteración de tokens.
   * Cuenta con un método para simular/generar la firma digital usando la **Llave Privada** (`signWith(privateKey, Jwts.SIG.RS256)`).
2. **Defensa contra ataques Cross-Site Scripting (XSS):**
   * Tras validar credenciales, el backend inyecta de manera automática el token en las cabeceras HTTP mediante una **Cookie con banderas HttpOnly**. Esto bloquea el acceso al token desde scripts de JavaScript (como el framework Angular), aislando la sesión de fugas maliciosas.
3. **Cifrado en Capa de Aplicación (Client-Side Encryption):**
   * El endpoint de procesamiento intercepta el payload del frontend, extrae el "Secreto Técnico" protegido en Base64 y lo descifra localmente mediante el `CryptoService` usando el algoritmo **AES en modo ECB con Padding PKCS5/PKCS7** utilizando la variable de entorno `AES_SECRET_KEY` de 32 bytes (256 bits).

---

## 🛠️ Requerimientos Técnicos Implementados

### 1. Gestión de Sesiones y Bcrypt
* Mecanismo de hashing seguro mediante `BCryptPasswordEncoder` acoplado al repositorio de datos.
* **Credenciales por Defecto de la Demo:**
   * **Usuario:** `admin` | **Password:** `admin` (Requiere un registro persistido con hash Bcrypt previo en base de datos).

### 2. Actualización de Estatus vía PATCH (`@Query`)
Para realizar la cancelación lógica y segura de una transacción, se implementó el método `PATCH` expuesto en `/api/v1/cancelar`.
* **Condición de negocio:** Solo se permite la transición si el estatus solicitado equivale estrictamente a la cadena `"cancelar"`.
* **Persistencia Atómica:** Modifica de manera directa la entidad mediante una consulta nativa/JPQL optimizada usando la anotación `@Query` y `@Modifying` de Spring Data JPA, mapeando condicionalmente los campos `id` y `referencia`.

### 3. Consulta Paginada de Transacciones (Spring Data JPA)
El ecosistema soporta la extracción masiva de auditoría transaccional utilizando las utilidades de paginación de JPA.
* **Parámetros mínimos requeridos:** `page` (número de página), `size` (registros por página), y `sort` (ordenamiento dinámico basado en campos de la entidad `Transaccion`).

---

## 🚀 Endpoints de la API

### Módulo de Autenticación (`/api/v1/auth`)

* **`POST /login`** -> Evalúa el payload `LoginRequest`, valida contraseñas con el hash Bcrypt y retorna la cookie `authToken` junto con el perfilaje de roles (`ADMIN`, `USER`).

### Módulo de Operaciones Financieras (`/api/v1`)

* **`GET /key`** -> Retorna el token de la llave simétrica configurada (Auxiliar de entorno).
* **`POST /procesar`** -> Intercepta la trama, descifra el "Secreto" mediante AES-256 y reenvía los datos limpios hacia la API 2 (`/api/v2/transactions`) por medio de `RestTemplate`.
* **`PATCH /cancelar`** -> Cancela transacciones que tengan el estatus original aprobado.

#### Ejemplo de Carga Útil (Payload) para Cancelación:
```json
PATCH http://localhost:8082/api/v1/cancelar
Content-Type: application/json

{
"id": 1,
"referencia": "349812",
"estatus": "cancelar"
}
 ```       
Módulo de Persistencia Externa / API 2 (/api/v2/transactions)

    POST / -> Utilizado por el core para asentar y guardar el objeto final. Autogenera números de referencia aleatorios institucionales de 6 dígitos y asigna el estatus inicial "Aprobada".

🔧 Configuración del Entorno de Desarrollo
Prerrequisitos

    Java Development Kit (JDK): Versión 23 o superior.

    Gestor de Dependencias: Maven 3.x o Gradle (según tu envoltorio).

    Base de Datos: Motor compatible con Hibernate/JPA (ej. H2 en memoria).

## ⚙️ Requisitos Previos y Variables de Entorno

El sistema requiere que se listen y configuren las siguientes variables de entorno en el sistema operativo o en tu archivo de configuración local (`.env` / `application.yml`) para establecer el ciclo de conexiones y seguridad:

### Conexión a Base de Datos

### Seguridad y Firma Criptográfica JWT
* `JWT_PRIVATE_KEY_ENV`: Cadena completa en formato PEM de la Llave Privada RSA (utilizada para firmar los tokens).
* `JWT_PUBLIC_KEY_ENV`: Cadena completa en formato PEM de la Llave Pública RSA (utilizada por el servidor para verificar las cookies).
* `AES_SECRET_KEY`: Llave de cifrado simétrico AES (Obligatorio de 32 bytes/caracteres para AES-256).

---

Para que los componentes de seguridad asimétrica, simétrica y comunicación externa no fallen al iniciar, asegúrate de exportar o configurar las siguientes claves:

## 🔑 Generación de Llaves Asimétricas RSA
Para el correcto funcionamiento del `JwtService` bajo el algoritmo **RS256**, debes generar un par de llaves criptográficas (Privada y Pública). Puedes crearlas ejecutando los siguientes comandos en tu terminal (requiere OpenSSL instalado):

```bash
# 1. Generar la llave privada RSA de 2048 bits
openssl genpkey -algorithm RSA -out private_key.pem -pkeyopt rsa_keygen_bits:2048

# 2. Extraer la llave pública correspondiente a partir de la privada
openssl rsa -pubout -in private_key.pem -out public_key.pem

Nota: El contenido de estos archivos .pem (excluyendo las líneas de cabecera y pie de página -----BEGIN...-----) es el que debe ser asignado a tus variables de entorno.
```
## 🔑 Generación de Llaves simetrica RSA
Para el correcto funcionamiento del `AES` bajo el algoritmo **256**, debes generar un par de llaves criptográficas (Privada y Pública). Puedes crearlas ejecutando los siguientes comandos en tu terminal (requiere OpenSSL instalado):
```bash
openssl rand -hex 32
```
Variables de Entorno Requeridas (application.properties)

# Configuración del servidor
server.port=8082

# Llave de cifrado simétrico AES (Obligatorio de 32 bytes/caracteres para AES-256)
AES_SECRET_KEY=${`AES_SECRET_KEY`} **ESTA DEBE DE SER LA MISMA CON LA QUE SE ENCRIPTE EN EL FRONT**

# URL del microservicio de persistencia (API 2)
api2.url=http://localhost:8082/api/v2/transactions

# Certificados Criptográficos RSA en Base64 para Firmas JWT
jwt.private-key=${`JWT_PRIVATE_KEY_ENV`} 
jwt.public-key= ${`JWT_PUBLIC_KEY_ENV`}

Ejecución

Compila el proyecto y levanta la aplicación de Spring Boot:

```bash
mvn clean install
mvn spring-boot:run
```

📁 Detalles del Repositorio de Persistencia (JPA)

A nivel de arquitectura de datos, la interfaz TransaccionRepository implementa el comportamiento transaccional requerido mediante firmas nativas de Spring Data:

@Repository
public interface TransaccionRepository extends JpaRepository<Transaccion, Long> {

    // Requerimiento PATCH con @Query
    @Modifying
    @Transactional
    @Query("UPDATE Transaccion t SET t.estatus = :nuevoEstatus WHERE t.id = :id AND t.referencia = :referencia AND t.estatus = 'Aprobada'")
    int cancelarTransaccion(@Param("id") Long id, @Param("referencia") String referencia, @Param("nuevoEstatus") String nuevoEstatus);

    // Requerimiento de Paginación Nativa
    // Al extender JpaRepository, la consulta de paginación queda cubierta invocando:
    // Page<Transaccion> findAll(Pageable pageable);
}

Desarrollado bajo los lineamientos y especificaciones de seguridad de Orion Innovation.
        

---

💾 Inicialización de la Base de Datos

El proyecto cuenta con una estrategia de inicialización automática basada en scripts SQL estándar localizados en la ruta src/main/resources/:

    schema.sql: Contiene la DDL estructurada para la generación automática de tablas, restricciones de unicidad (como números de serie redundantes), índices de búsqueda y relaciones de llaves foráneas.

    data.sql: Contiene la carga inicial de catálogos requeridos por el negocio, poblando de forma automática las Categorías de Activos Tecnológicos para que el sistema sea operativo desde el primer arranque.

🚀 Comandos para Desplegar el Proyecto

Para compilar, ejecutar pruebas e inicializar el servidor local, sitúate en la raíz del proyecto (donde se encuentra el archivo pom.xml) y ejecuta los siguientes comandos en tu consola:

1. Compilar y empaquetar limpiando el historial de compilación:
   Bash

mvn clean package -DskipTests

2. Levantar el servidor de Spring Boot:
   Bash

mvn spring-boot:run

Una vez levantado, el backend estará escuchando peticiones en el puerto asignado (por defecto http://localhost:8082).
3. Acceso a la Consola Interactiva (Swagger UI)


http://localhost:8082/swagger-ui/index.html


Desarrollado bajo los lineamientos y especificaciones de seguridad de Orion Innovation.