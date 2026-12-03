# Proyecto EcoGuia - Acceso a Datos
Este repositorio contiene el backend del proyecto interdisciplinar **EcoGuía**, una aplicación diseñada para la gestión de residuos, localización de puntos limpios y registro del impacto ambiental. El backend está desarrollado con **Spring Boot**, **Hibernate (JPA)** y **MariaDB**.

---

##  Índice
1. [Descripción del Sistema](#1-descripción-del-sistema)
2. [Tecnologías Utilizadas](#2-tecnologías-utilizadas)
3. [Modelo de Datos (E/R, UML y Relacional)](#3-modelo-de-datos)
4. [Casos de Uso](#4-casos-de-uso)
5. [ORM y Arquitectura Backend](#5-orm-y-arquitectura-backend)
6. [Pruebas del CRUD (Postman)](#6-pruebas-del-crud)
7. [Manual de Instalación](#7-manual-de-instalación-y-de-usuario)
8. [Gestión del Proyecto (Git)](#8-gestión-del-proyecto)

---

## 1. Descripción del Sistema
**EcoGuía** permite a los usuarios consultar en qué contenedor deben depositar cada tipo de residuo, buscar puntos limpios cercanos y registrar su impacto ambiental (cantidad de objetos reciclados y CO₂ evitado).

El sistema cuenta con un modelo relacional de 5 entidades principales y ofrece una API REST completa para la gestión de los datos.

---

## 2. Tecnologías Utilizadas
* **Lenguaje:** Java 21
* **Framework:** Spring Boot 4.1.2
* **ORM:** Hibernate 7.4.13 (Spring Data JPA)
* **Base de Datos:** MariaDB
* **Gestor de dependencias:** Maven
* **Pruebas de API:** Postman

---

## 3. Modelo de Datos

### 3.1. Esquema E/R (Entidad-Relación)
![Esquema E/R](assets/esquema_er.png)

*El esquema Entidad-Relación muestra las 5 entidades del sistema. Destacan las relaciones 1:N (Categoría-Residuo, Usuario-Registro) y la relación N:M entre Residuo y PuntoLimpio. El atributo id (subrayado) actúa como clave primaria en todas las entidades.*

### 3.2. Diagrama UML
![Diagrama UML](assets/diagrama_uml.png)

*El diagrama de clases UML detalla los atributos con sus tipos de datos (Long, String, Double, LocalDateTime) y los métodos de acceso. Las cardinalidades de las asociaciones reflejan las relaciones del modelo E/R, y las claves foráneas (categoria_id, usuario_id, residuo_id) están incluidas para el mapeo directo a la base de datos.*

### 3.3. Modelo Relacional
![Modelo Relacional](assets/modelo_relacional.png)

*El modelo relacional muestra la estructura final de las tablas en MariaDB. Se definen las claves primarias (PK) y foráneas (FK) que garantizan la integridad referencial. La relación N:M se resuelve mediante la tabla intermedia punto_limpio_residuo, que utiliza una clave primaria compuesta por las claves foráneas de punto_limpio y residuo.*

### 3.4. Diccionario de Datos y Claves
| Entidad | Clave Primaria | Campos | Relaciones |
| :--- | :--- | :--- | :--- |
| **usuario** | `id` (PK) | nombre, email (UNIQUE), password, token | 1:N con `registro_reciclaje` |
| **categoria** | `id` (PK) | nombre (UNIQUE), color_hex, descripcion | 1:N con `residuo` |
| **residuo** | `id` (PK) | nombre, contenedor_color, instrucciones | FK `categoria_id`; N:M con `punto_limpio` |
| **punto_limpio**| `id` (PK) | nombre, direccion, municipio, horario, lat, lon | N:M con `residuo` |
| **registro_reciclaje** | `id` (PK) | fecha, cantidad_objetos, co2_ahorrado_kg | FK `usuario_id`, FK `residuo_id` |

### 3.5. Justificación de Normalización
El diseño cumple con las **3 Formas Normales (1FN, 2FN, 3FN)**:
* **1FN:** Todos los campos son atómicos, sin listas ni valores múltiples.
* **2FN:** Cada tabla tiene una clave primaria simple (`id`), y el resto de campos dependen completamente de ella.
* **3FN:** No existen dependencias transitivas. Por ejemplo, no se repite el nombre de la categoría en la tabla Residuo, sino que se usa la clave foránea `categoria_id`. La relación N:M usa una tabla intermedia para evitar redundancia.

---

## 4. Casos de Uso
![Casos de Uso](assets/casos_uso.png)

*El diagrama refleja la lógica de la app:*
* El actor **Usuario** puede buscar y consultar puntos limpios de forma pública.
* Se usa `<<include>>` desde `Iniciar Sesión` hacia `Registrarse` (es obligatorio registrarse antes).
* Se usa `<<include>>` desde `Ver Perfil` hacia `Iniciar Sesión`.
* El actor **Administrador** gestiona el CRUD de residuos de forma directa.

---

## 5. ORM y Arquitectura Backend

Se han implementado las 5 entidades con sus relaciones usando las anotaciones de JPA/Hibernate:

| Entidad | Anotaciones Clave |
| :--- | :--- |
| **Usuario** | `@Entity`, `@Table`, `@OneToMany` (registros) |
| **Categoria** | `@Entity`, `@OneToMany` (residuos), `@JsonIgnore` |
| **Residuo** | `@Entity`, `@ManyToOne` (categoría), `@ManyToMany` (puntos) |
| **PuntoLimpio** | `@Entity`, `@ManyToMany` (residuos aceptados) |
| **RegistroReciclaje**| `@Entity`, `@ManyToOne` (usuario y residuo) |

### Características Avanzadas Implementadas:
* **Validaciones:** Uso de `@NotBlank`, `@Size` y `@Email` en las entidades para proteger la integridad de los datos.
* **Transacciones:** Uso de `@Transactional` en los métodos POST, PUT y DELETE de los controladores.
* **Control de Excepciones:** Implementación de un `GlobalExceptionHandler` para devolver errores HTTP legibles al frontend.
* **Consultas Personalizadas:** Uso de `@Query` (JPQL) en el `ResiduoRepository` para búsquedas filtradas.

---

## 6. Pruebas del CRUD

Se ha desarrollado un CRUD completo (GET, POST, PUT, DELETE) para **4 entidades**, demostrando su funcionamiento mediante Postman contra la base de datos MariaDB.

### 6.1. Endpoints Principales
| Entidad | Endpoint | Métodos |
| :--- | :--- | :--- |
| **Residuo** | `/api/residuos` | GET, POST, PUT, DELETE |
| **Usuario** | `/api/usuarios` | GET, POST, PUT, DELETE |
| **PuntoLimpio** | `/api/puntos` | GET, POST, PUT, DELETE |
| **Categoria** | `/api/categorias` | GET, POST, PUT, DELETE |

### 6.2. CRUD de Residuos (`/api/residuos`)
![Postman Residuos](assets/postman_residuos.png)

### 6.3. CRUD de Usuarios (`/api/usuarios`)
![Postman Usuarios](assets/postman_usuarios.png)

### 6.4. CRUD de Puntos Limpios (`/api/puntos`)
![Postman Puntos](assets/postman_puntos.png)

### 6.5. CRUD de Categorías (`/api/categorias`)
![Postman Categorias](assets/postman_categorias.png)

---

## 7. Manual de Instalación y de Usuario
- [Manual de Instalación](docs/Manual-de-Instalacion.pdf)

- [Manual de Usuario](docs/Manual-de-Usuario.pdf)

---

## 8. Gestión del Proyecto
- [Repositorio GitHub backend](https://github.com/Gville12/EcoGuia-backend)

- [Sprints AED](https://github.com/users/Gville12/projects/4)

- [Repositorio GitHub Frontend-React](https://github.com/Gville12/EcoGu-a)

- [Repositorio GitHub Frontend-Android](https://github.com/Gville12/EcoGuia-Android)