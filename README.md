# Microservicios Bancarios - Ejercicio Técnico

## Visión General de la Arquitectura

Este proyecto implementa una **arquitectura de microservicios** con dos servicios independientes:

| Servicio | Entidades | Puerto | Base de Datos |
|---------|----------|------|----------|
| `client-service` | Person, Client | 8081 | clientdb (PostgreSQL) |
| `account-service` | Account, Movement | 8082 | accountdb (PostgreSQL) |

**Comunicación asíncrona:** RabbitMQ (puerto 5672 / interfaz de administración: 15672)  
**Comunicación síncrona:** REST mediante WebClient (account-service → client-service)

```
┌─────────────────────┐       ┌──────────────────────┐
│   Client Service    │       │   Account Service    │
│   (puerto 8081)     │◄──────│   (puerto 8082)      │
│                     │ REST  │                      │
│  - Person           │       │  - Account           │
│  - Client           │       │  - Movement          │
│                     │       │  - Reports           │
└────────┬────────────┘       └──────────┬───────────┘
         │                               │
         └───────────┬───────────────────┘
                     │
              ┌──────▼──────┐
              │  RabbitMQ   │
              │  (async)    │
              └─────────────┘
```

## Prerrequisitos

- Docker y Docker Compose instalados
- Puertos disponibles: 8081, 8082, 5432, 5433, 5672, 15672

## Inicio Rápido (Docker)

```bash
# 1. Clonar/descargar el proyecto
cd microservices-project

# 2. Construir y ejecutar todos los servicios
docker-compose up --build

# 3. Esperar ~60 segundos para que todos los servicios inicien
# Se puede monitorear con: docker-compose logs -f

# Los servicios están listos cuando aparezca:
# client-service  | Started ClientServiceApplication
# account-service | Started AccountServiceApplication
```

## Endpoints de la API

### Client Service — http://localhost:8081/api

| Método | Endpoint | Descripción |
|--------|----------|-------------|
| POST | `/api/clientes` | Crear cliente |
| GET | `/api/clientes` | Listar todos los clientes |
| GET | `/api/clientes/{id}` | Obtener cliente por id |
| GET | `/api/clientes/clientId/{clientId}` | Obtener cliente por clientId |
| PUT | `/api/clientes/{id}` | Actualización completa |
| PATCH | `/api/clientes/{id}` | Actualización parcial |
| DELETE | `/api/clientes/{id}` | Eliminar cliente |

### Account Service — http://localhost:8082/api

| Método | Endpoint | Descripción |
|--------|----------|-------------|
| POST | `/api/cuentas` | Crear cuenta |
| GET | `/api/cuentas` | Listar todas las cuentas |
| GET | `/api/cuentas/{id}` | Obtener cuenta por id |
| GET | `/api/cuentas/number/{number}` | Obtener por número de cuenta |
| PUT | `/api/cuentas/{id}` | Actualización completa |
| PATCH | `/api/cuentas/{id}` | Actualización parcial |
| DELETE | `/api/cuentas/{id}` | Eliminar cuenta |
| POST | `/api/movimientos` | Registrar movimiento (F2/F3) |
| GET | `/api/movimientos` | Listar todos los movimientos |
| GET | `/api/movimientos/{id}` | Obtener movimiento |
| PUT | `/api/movimientos/{id}` | Actualizar movimiento |
| GET | `/api/movimientos/cuenta/{number}` | Movimientos por cuenta |
| GET | `/api/reportes?fecha=inicio,fin&cliente=id` | Estado de cuenta (F4) |

## Endpoint de Reportes (F4)

```
GET http://localhost:8082/api/reportes?fecha=2022-02-01,2022-02-28&cliente=MM001
```

Formato de respuesta:
```json
[
  {
    "Date": "2022-02-10",
    "Client": "Marianela Montalvo",
    "Account Number": "225487",
    "Type": "Checking",
    "Initial Balance": 100.00,
    "Status": true,
    "Movement": 600.00,
    "Available Balance": 700.00
  }
]
```

## Postman

Importar `BankingMicroservices.postman_collection.json` en Postman para probar todos los endpoints.

## Ejecución de Pruebas

```bash
# Pruebas unitarias (client-service)
cd client-service && mvn test

# Pruebas unitarias + de integración (account-service)
cd account-service && mvn test
```

## Reglas de Negocio Implementadas

- **F2**: Los movimientos actualizan el saldo de la cuenta; todas las transacciones quedan registradas
- **F3**: Retorna HTTP 422 con el mensaje `"Balance not available"` cuando el saldo es insuficiente
- **F4**: El endpoint de reportes acepta un rango de fechas y un clientId, retorna el estado de cuenta en formato JSON
- **F5**: Pruebas unitarias para el dominio Client (7 casos) y el dominio Movement (4 casos)
- **F6**: Pruebas de integración usando MockMvc + base de datos H2 en memoria
- **F7**: Despliegue completo en Docker mediante docker-compose

## Decisiones de Diseño

- **Clean Architecture**: Controller → Interfaz de Servicio → Implementación → Repository
- **Patrón Repository**: Repositorios Spring Data JPA para el acceso a datos
- **Jerarquía de Excepciones**: Excepciones personalizadas (`ResourceNotFoundException`, `InsufficientBalanceException`, `BusinessException`) con un manejador global
- **Herencia**: `Client extends Person` mediante JPA `@MappedSuperclass`
- **Comunicación Asíncrona**: RabbitMQ configurado y listo para comunicación orientada a eventos
- **Comunicación Síncrona**: WebClient con fallback para resiliencia cuando client-service no está disponible
- **Validación**: Bean Validation (`@Valid`, `@NotBlank`, etc.) en todos los DTOs
- **Transacciones**: `@Transactional` en la capa de servicio para consistencia de datos

## Base de Datos

El archivo `BaseDatos.sql` contiene el esquema completo y los datos de ejemplo. JPA creará las tablas automáticamente al iniciar (`spring.jpa.hibernate.ddl-auto=update`).
