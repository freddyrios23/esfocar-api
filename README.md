# ESFOCAR API – Backend

## Descripción del proyecto

ESFOCAR API es el backend desarrollado para la aplicación móvil FORMA+ ESFOCAR.

Su objetivo es gestionar los módulos de formación mediante una API REST desarrollada con Spring Boot, permitiendo realizar operaciones CRUD y almacenar la información en una base de datos MySQL.

## Tecnologías utilizadas

- Java 21
- Spring Boot 4.2.0
- Spring Data JPA
- MySQL
- Maven
- Jakarta Validation
- JUnit 5
- Mockito
- JaCoCo

## Arquitectura del proyecto

El backend utiliza una arquitectura por capas para separar las responsabilidades:

- **Controller:** recibe y responde las solicitudes HTTP.
- **Service:** contiene la lógica de negocio.
- **Repository:** permite interactuar con la base de datos.
- **Model:** representa las entidades del sistema.

## Estructura de carpetas

```text
src/
├── main/
│   ├── java/cl/duoc/esfocar_api/
│   │   ├── controller/
│   │   │   └── ModuloController.java
│   │   ├── model/
│   │   │   └── Modulo.java
│   │   ├── repository/
│   │   │   └── ModuloRepository.java
│   │   ├── service/
│   │   │   └── ModuloService.java
│   │   └── EsfocarApiApplication.java
│   └── resources/
│       └── application.properties
└── test/
    └── java/cl/duoc/esfocar_api/
        ├── EsfocarApiApplicationTests.java
        ├── ModuloServiceTest.java
        └── ModuloControllerTest.java
```

## Configuración de la base de datos

Se utiliza MySQL con una base de datos llamada `esfocar_db`.

Configurar el archivo `application.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/esfocar_db
spring.datasource.username=root
spring.datasource.password=
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true

server.port=8080
```

**Importante:** configurar las credenciales según el entorno donde se ejecute el proyecto.

## Instalación y ejecución

### Requisitos

- Java JDK 21.
- MySQL.
- Maven (se incluye Maven Wrapper).

### Pasos

1. Clonar el repositorio:

```bash
git clone https://github.com/freddyrios23/esfocar-api.git
```

2. Ingresar a la carpeta:

```bash
cd esfocar-api
```

3. Iniciar MySQL y comprobar que exista la base de datos `esfocar_db`.

4. Ejecutar el backend:

```bash
.\mvnw.cmd spring-boot:run
```

El servidor quedará disponible en:

`http://localhost:8080`

## Endpoints disponibles

La API permite gestionar módulos mediante las siguientes operaciones:

| Método | Endpoint | Descripción |
|---|---|---|
| GET | `/api/modulos` | Listar módulos |
| GET | `/api/modulos/{id}` | Buscar módulo por ID |
| POST | `/api/modulos` | Crear módulo |
| PUT | `/api/modulos/{id}` | Actualizar módulo |
| DELETE | `/api/modulos/{id}` | Eliminar módulo |

### Ejemplo de creación de módulo

Solicitud POST:

```json
{
  "nombre": "Formacion Institucional"
}
```

## Pruebas unitarias y cobertura

El proyecto incorpora pruebas con JUnit 5 y Mockito para verificar el funcionamiento de los servicios y controladores.

Para ejecutar las pruebas:

```bash
.\mvnw.cmd clean test
```

Para generar el reporte de cobertura mediante JaCoCo:

```text
target/site/jacoco/index.html
```

### Resultados de las pruebas

- Pruebas ejecutadas: 17.
- Pruebas exitosas: 17.
- Pruebas fallidas: 0.
- Errores: 0.
- Cobertura de instrucciones: 91%.
- Cobertura de ramas: 100%.

**Resultado:** se supera el requisito mínimo de 80% de cobertura de pruebas.

