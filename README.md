# ERP 42N x Stratio

Sistema de Gestión Empresarial (ERP) para PyMEs desarrollado por 42N y Stratio.

## Arquitectura

- **api-core**: Monolito Java/Spring Boot (Puerto 8080)
- **api-analytics**: Servicio Python/FastAPI para KPIs (Puerto 8000)
- **frontend**: React/TypeScript SPA (Puerto 3000)
- **postgres**: Base de datos PostgreSQL (Puerto 5432)
- **redis**: Caché de sesiones y KPIs (Puerto 6379)
- **nginx**: Reverse proxy (Puerto 80)

## Requisitos

- Docker y Docker Compose
- Git

## Instalación

1. Clonar el repositorio:
```bash
git clone <repo-url>
cd erp-42n-stratio
```

2. Copiar el archivo de variables de entorno:
```bash
cp .env.example .env
```

3. Levantar los servicios:
```bash
docker-compose up -d --build
```

4. Acceder a la aplicación:
- Frontend: http://localhost
- API Core: http://localhost/api
- API Analytics: http://localhost/api/analytics
- Swagger UI: http://localhost/swagger-ui.html

## Credenciales de prueba

- **Usuario**: admin@erp.com
- **Contraseña**: admin123

## Módulos

### Ventas
- Gestión de clientes
- Emisión de facturas (tipos A, B, C)
- Notas de crédito y débito
- Presupuestos

### Compras
- Gestión de proveedores
- Registro de facturas de compra
- Órdenes de compra

### Stock
- Gestión de productos
- Movimientos de entrada/salida
- Ajustes de inventario
- Alertas de stock mínimo

### Tesorería
- Registro de cobros y pagos
- Movimientos de caja y banco
- Conciliación básica

### Dashboard y KPIs
- Ventas por período
- Rentabilidad
- Cuentas por cobrar/pagar
- Flujo de caja proyectado
- Top productos y clientes

## Comandos útiles

```bash
# Ver logs de un servicio
docker-compose logs -f api-core

# Reiniciar un servicio
docker-compose restart api-core

# Detener todo
docker-compose down

# Limpiar todo (incluyendo datos)
docker-compose down -v

# Acceder a la base de datos
docker exec -it erp-postgres psql -U erp_user -d erp_db
```

## Tecnologías

### Backend (api-core)
- Java 21
- Spring Boot 3.2
- Spring Security + JWT
- Spring Data JPA
- PostgreSQL
- Redis

### Analytics (api-analytics)
- Python 3.11
- FastAPI
- SQLAlchemy
- Pandas/NumPy

### Frontend
- React 18
- TypeScript
- Vite
- TailwindCSS
- React Query
- Recharts

## Licencia

Propietario - 42N x Stratio
