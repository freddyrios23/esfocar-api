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

### Módulos

| Método | Endpoint | Descripción |
|---|---|---|
| GET | `/api/modulos` | Listar módulos |
| GET | `/api/modulos/{id}` | Buscar módulo por ID |
| POST | `/api/modulos` | Crear módulo |
| PUT | `/api/modulos/{id}` | Actualizar módulo |
| DELETE | `/api/modulos/{id}` | Eliminar módulo |

### Cuestionarios

| Método | Endpoint | Descripción |
|---|---|---|
| GET | `/api/cuestionarios` | Listar cuestionarios con preguntas y alternativas |
| GET | `/api/cuestionarios/{id}` | Consultar un cuestionario |
| GET | `/api/cuestionarios/{id}/resolver` | Consultar preguntas y alternativas sin indicar la correcta |
| GET | `/api/modulos/{moduloId}/cuestionarios` | Listar cuestionarios de un módulo |
| POST | `/api/cuestionarios` | Crear un cuestionario |
| PUT | `/api/cuestionarios/{id}` | Reemplazar los datos, preguntas y alternativas |
| DELETE | `/api/cuestionarios/{id}` | Eliminar un cuestionario |

### Intentos y resultados

| Método | Endpoint | Descripción |
|---|---|---|
| POST | `/api/intentos` | Guardar las respuestas y calcular el resultado |
| GET | `/api/resultados/usuario/{usuarioId}` | Consultar el historial de intentos |
| GET | `/api/resultados/{intentoId}` | Consultar el resultado y las alternativas seleccionadas |
| GET | `/api/resultados/cuestionario/{cuestionarioId}` | Consultar los intentos de un cuestionario propio (solo profesor) |

Para registrar un intento, usa los IDs de pregunta y alternativa devueltos por `/api/cuestionarios/{id}/resolver`. El puntaje y el porcentaje los calcula el backend:

```json
{
  "usuarioId": 1,
  "cuestionarioId": 1,
  "respuestas": [
    { "preguntaId": 1, "alternativaId": 2 },
    { "preguntaId": 2, "alternativaId": 7 }
  ]
}
```

La respuesta del POST contiene el puntaje, total de preguntas, porcentaje y fecha de realización. El detalle del resultado muestra las alternativas elegidas, pero no devuelve cuál era la correcta.

Para crear un cuestionario, enviar JSON con `titulo`, `moduloId` y al menos una pregunta. Cada pregunta requiere exactamente cuatro alternativas e indicar una sola como correcta:

```json
{
  "titulo": "Evaluación institucional",
  "descripcion": "Cuestionario de introducción",
  "moduloId": 1,
  "preguntas": [
    {
      "enunciado": "¿Cuál es el objetivo del módulo?",
      "alternativas": [
        { "texto": "Opción A", "correcta": true },
        { "texto": "Opción B", "correcta": false },
        { "texto": "Opción C", "correcta": false },
        { "texto": "Opción D", "correcta": false }
      ]
    }
  ]
}
```

### Autenticación y permisos

Las rutas protegidas usan **HTTP Basic**. En Postman selecciona **Authorization → Basic Auth**, usa el correo como usuario y la contraseña original (se compara con su hash BCrypt). No se emite token; envía Basic Auth en cada solicitud protegida.

- Públicos: `POST /api/auth/registro` y `POST /api/auth/login`. El registro público siempre asigna `ESTUDIANTE`.
- Ambos roles: consultar módulos y cuestionarios, resolverlos y registrar intentos.
- Solo `PROFESOR`: crear, modificar y eliminar módulos/cuestionarios; consultar resultados de cuestionarios propios.
- Cada usuario puede consultar solo su propio historial. Un profesor también puede consultar el detalle de intentos en cuestionarios propios.
- Los GET de cuestionarios, incluido `/resolver`, omiten `correcta`.

El `usuarioId` de un intento debe coincidir con la cuenta Basic autenticada. Los cuestionarios nuevos quedan asociados al profesor que los crea. Los cuestionarios existentes se conservan sin propietario y no se pueden usar para consultar resultados de profesor hasta que se les asigne uno.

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

### Validación reciente

- `.\mvnw.cmd -DskipTests test-compile`: compilación exitosa.
- Las pruebas unitarias de seguridad, módulos, autenticación, cuestionarios e intentos: 46 exitosas.
- La prueba de carga del contexto requiere que `DB_URL`, `DB_USERNAME` y `DB_PASSWORD` estén configuradas para conectar con la base de datos.

