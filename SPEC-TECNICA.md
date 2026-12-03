# Especificación Técnica (`SPEC-TECNICA.md`)
## Sistema de Gestión de Inventario, Proveedores y Flujo de Caja — TechStock Pro

**Referencias:** [PRD.md](PRD.md) · [design.md](design.md) · [mockups/stitch/](mockups/stitch/)  
**Fecha:** 2026-12-03  

---

## 1. Arquitectura General y Stack Tecnológico

La solución sigue una arquitectura cliente-servidor desacoplada con **API REST** en el backend (Spring Boot por capas) y una **SPA** en el frontend (React + Vite).

```mermaid
flowchart LR
    U[Usuario / Navegador] --> FE[Frontend React + Vite]
    FE -->|HTTP / JSON REST| CTRL[Controladores REST]
    CTRL --> SRV[Servicios de Negocio]
    SRV --> REPO[Repositorios Spring Data JPA]
    REPO --> DB[(H2 In-Memory DB)]
```

### Stack y Versiones Objetivo
- **Backend:** Java `21.0.7`, Spring Boot `3.4.3`, Apache Maven `3.9.16`, Spring Web, Spring Data JPA, Bean Validation (`spring-boot-starter-validation`), H2 Database (en memoria), SpringDoc OpenAPI (`2.8.5`) para Swagger UI.
- **Frontend:** Node.js `v24.20.0`, npm `11.19.0`, React `19`, Vite `6`.
- **Puerto Backend:** `8080` (`http://localhost:8080`).
- **Puerto Frontend:** `5173` (Vite dev server, con CORS habilitado en backend para `http://localhost:5173`).
- **Autenticación:** Deshabilitada deliberadamente en el MVP según `PRD.md`.

---

## 2. Modelo de Datos y Relaciones (H2 In-Memory)

### 2.1 Entidades Principales

1. **`Supplier` (`suppliers`)**
   - `id` (Long, PK auto-incremental)
   - `name` (String, not blank, max 120)
   - `contactEmail` (String, email válido, not blank)
   - `phone` (String, max 30)
   - `leadTimeDays` (Integer, `@Min(1)`)
   - `paymentTerms` (String, not blank, ej. `"Crédito 30 días"`)
   - `rating` (Double, `1.0` a `5.0`)

2. **`Product` (`products`)**
   - `id` (Long, PK auto-incremental)
   - `sku` (String, unique, not blank, max 40)
   - `name` (String, not blank, max 150)
   - `brand` (String, not blank, max 80)
   - `category` (String, not blank: `Portátiles`, `Computadores`, `Servidores y UPS`, `Componentes`, `Software`, `Accesorios`)
   - `subcategory` (String, max 80)
   - `unitCost` (BigDecimal, `>= 0`)
   - `salePrice` (BigDecimal, `>= 0`)
   - `currentStock` (Integer, `>= 0`)
   - `minStock` (Integer, `>= 0`)
   - `idealStock` (Integer, `>= minStock`)
   - `daysInInventory` (Integer, `>= 0`)
   - `supplier` (`@ManyToOne(fetch = FetchType.EAGER)`, FK `supplier_id`, obligatorio)

3. **`MonthlyCashFlow` (`monthly_cash_flows`)**
   - `id` (Long, PK)
   - `period` (String, unique, ej. `"2026-12"`)
   - `monthlyRevenue` (BigDecimal, `>= 0`)
   - `paymentCommitments` (BigDecimal, `>= 0`)

4. **`PurchaseOrder` (`purchase_orders`)**
   - `id` (Long, PK)
   - `product` (`@ManyToOne`, FK `product_id`, obligatorio)
   - `supplier` (`@ManyToOne`, FK `supplier_id`, obligatorio)
   - `quantity` (Integer, `>= 1`)
   - `unitCost` (BigDecimal, `>= 0`)
   - `totalCost` (BigDecimal, `>= 0`)
   - `status` (String: `APPROVED`)
   - `createdAt` (LocalDateTime)

### 2.2 Reglas de Negocio Explícitas
- **Producto Crítico:** `currentStock <= minStock`.
- **Producto Baja Rotación / Riesgo Obsolescencia:** `daysInInventory > 90`.
- **Capital Inmovilizado:** $\sum (\text{unitCost} \times \text{currentStock})$.
- **Capacidad de Reorden:** $\text{monthlyRevenue} - \text{paymentCommitments}$.
- **Sugerencia de Orden de Compra:** Se genera para productos donde `currentStock <= minStock` y `daysInInventory <= 90` (evitando reordenar inventario estancado). `suggestedQuantity = idealStock - currentStock`, `estimatedCost = unitCost * suggestedQuantity`, `withinBudget = estimatedCost <= reorderCapacity`.
- **Aprobación de Orden:** Al aprobar una orden (`POST /api/purchase-orders`), se persiste la orden y se incrementa `paymentCommitments` del periodo activo con `totalCost`.

---

## 3. Capas del Backend y Contrato de API REST

### 3.1 Estructura de Paquetes (`com.techstock.inventory`)
- `model/`: Entidades JPA (`Supplier`, `Product`, `MonthlyCashFlow`, `PurchaseOrder`).
- `repository/`: Interfaces `JpaRepository` con consultas derivadas/JPQL para filtros y agregaciones.
- `dto/`: Records/DTOs de entrada y salida (`DashboardSummaryDto`, `ProductRequestDto`, `ProductResponseDto`, `PurchaseOrderSuggestionDto`, `PurchaseOrderRequestDto`, `ApiErrorDto`).
- `service/`: Lógica de negocio (`DashboardService`, `ProductService`, `SupplierService`, `PurchaseOrderService`).
- `controller/`: Controladores REST (`DashboardController`, `ProductController`, `SupplierController`, `PurchaseOrderController`).
- `exception/`: `ResourceNotFoundException`, `BusinessValidationException` y `GlobalExceptionHandler` (`@RestControllerAdvice`) que retorna JSON limpio sin stack traces.
- `config/`: `DataSeeder` (precarga 4 proveedores, 20 productos variados y 1 flujo de caja mensual) y configuración CORS.

### 3.2 Endpoints REST

| Método | Ruta | Parámetros / Body | Respuesta |
|---|---|---|---|
| `GET` | `/api/dashboard/summary` | — | `200 OK` con `monthlyRevenue`, `paymentCommitments`, `reorderCapacity`, `immobilizedCapital`, `criticalCount`, `staleCount`, `staleCapital`, `categoryBreakdown[]`. |
| `GET` | `/api/products` | `?search=&category=&criticalOnly=false&staleOnly=false` | `200 OK` con lista de `ProductResponseDto` (incluye flags `critical` y `stale`). |
| `GET` | `/api/products/{id}` | Path `id` | `200 OK` o `404 Not Found`. |
| `POST` | `/api/products` | JSON `ProductRequestDto` | `201 Created` o `400 Bad Request` (validación). |
| `PUT` | `/api/products/{id}` | Path `id`, JSON `ProductRequestDto` | `200 OK`, `400` o `404`. |
| `GET` | `/api/suppliers` | — | `200 OK` con lista de proveedores y conteo de productos. |
| `POST` | `/api/suppliers` | JSON `SupplierRequestDto` | `201 Created` o `400 Bad Request`. |
| `GET` | `/api/purchase-orders/suggestions` | — | `200 OK` con lista de sugerencias calculadas dinámicamente + `reorderCapacity`. |
| `GET` | `/api/purchase-orders` | — | `200 OK` con historial de órdenes aprobadas. |
| `POST` | `/api/purchase-orders` | JSON `{ productId, supplierId, quantity }` | `201 Created` (actualiza compromisos de caja) o `400` / `404`. |

### 3.3 Formato de Errores (`ApiErrorDto`)
```json
{
  "timestamp": "2026-12-03T01:50:00",
  "status": 400,
  "error": "Validation Error",
  "message": "El stock ideal debe ser mayor o igual al stock mínimo",
  "fieldErrors": { "idealStock": "Debe ser >= minStock" }
}
```

---

## 4. Estructura del Frontend (`frontend/src/`)

- `services/api.js`: Cliente HTTP centralizado (`fetch` con manejo unificado de errores JSON y base URL `http://localhost:8080/api`).
- `components/Layout.jsx`: Barra lateral fija (`240px`) responsiva con navegación entre las 3 vistas.
- `components/StatusBanner.jsx`: Banners reutilizables para estados de carga, error (con botón reintentar), éxito y estado vacío.
- `components/ProductModal.jsx`: Formulario modal con validación cliente para crear/editar productos.
- `components/SupplierModal.jsx`: Formulario modal para registrar proveedores.
- `pages/DashboardPage.jsx`: Tablero de cierre mensual y salud financiera.
- `pages/InventoryPage.jsx`: Catálogo con búsqueda, categoría, toggles `Solo Críticos` y `> 90 días`.
- `pages/SuppliersOrdersPage.jsx`: Órdenes sugeridas (con botón *Aprobar Orden*), historial y directorio comparativo de proveedores.

---

## 5. Configuración H2, Datos Iniciales y Plan de Pruebas

### 5.1 Configuración H2 (`application.yml`)
- URL: `jdbc:h2:mem:techstockdb;DB_CLOSE_DELAY=-1`
- Consola H2 habilitada en `/h2-console` solo para desarrollo (`sa`, sin contraseña).
- `spring.jpa.hibernate.ddl-auto=create-drop`.
- Swagger UI en `/swagger-ui.html`.

### 5.2 Datos Iniciales (`DataSeeder`)
- **4 Proveedores** (hardware mayorista, licencias software, componentes, servidores/UPS).
- **20 Productos** distribuidos en las 6 categorías, incluyendo al menos:
  - 6 productos con `currentStock <= minStock` (estado crítico).
  - 4 productos con `daysInInventory > 90` (baja rotación).
  - Productos saludables para validar filtros.
- **1 Registro de Flujo Mensual** (`2026-12`) con ingresos y compromisos iniciales que arrojen capacidad de reorden positiva.

### 5.3 Plan de Pruebas
1. **Pruebas automatizadas Backend (JUnit 5 + MockMvc):** Verificar cálculos de `DashboardService`, filtros de `ProductService`, validaciones HTTP 400 y creación de `PurchaseOrder`.
2. **Build Frontend:** `npm run build` sin errores.
3. **Pruebas Funcionales End-to-End (P01–P10 de la guía):** Ejecutadas contra backend + frontend levantados localmente, documentando evidencias en la matriz de pruebas.

---

## 6. Fases de Implementación y Criterios de Finalización

1. **Backend:** Compila con `mvn test` en verde, inicia en puerto `8080` con 20 productos en H2 y responde en `/api/**` y `/swagger-ui.html`.
2. **Frontend:** Instala con `npm install`, arranca con `npm run dev`, consume la API real del backend y refleja los diseños de `mockups/stitch/`.
3. **Verificación y Documentación:** Matriz P01–P10 diligenciada con resultados reales, revisión de calidad (Fase 8) y `README.md` reproducible.
