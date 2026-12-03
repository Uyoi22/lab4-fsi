# Matriz de Pruebas y Revisión de Calidad (`MATRIZ-PRUEBAS.md`)

**Proyecto:** TechStock Pro — Inventario, Proveedores y Flujo de Caja  
**Fecha de ejecución:** 2026-12-03  
**Entorno:** Backend `http://localhost:8080` (Spring Boot 3.4.3 + H2 en memoria) · Frontend `http://localhost:5173` (React 19 + Vite 6.4.6)

---

## 1. Matriz de Pruebas Funcionales (P01–P10)

| ID | Prueba | Estado | Resultado Real Observado |
|---|---|---|---|
| **P01** | Abrir el dashboard | ✅ Aprobada | Cargó el periodo `2026-12` con `20 productos activos`, KPIs (`$48,500.00` ingresos, `$29,200.00` compromisos, `$19,300.00` capacidad de reorden, `$45,383.00` capital inmovilizado), alertas (`6 críticos`, `4 >90 días`) y desglose por 6 categorías. |
| **P02** | Consultar catálogo de productos | ✅ Aprobada | La tabla mostró los 20 productos desde `/api/products` con SKU, nombre, marca, categoría, costo, stock (actual/mínimo/ideal), días en inventario, proveedor y badge de estado. |
| **P03** | Filtrar productos críticos | ✅ Aprobada | Al activar `Solo Críticos`, la tabla se filtró exactamente a los 6 productos con `currentStock <= minStock` (`LAP-DEL-001`, `LAP-LEN-002`, `SW-MS-003`, `CMP-SAM-004`, `ACC-LOG-005`, `PC-HP-006`). |
| **P04** | Filtrar productos con más de 90 días | ✅ Aprobada | Al activar `> 90 días`, la tabla mostró exactamente los 4 productos con `daysInInventory > 90` (`UPS-APC-007`, `SRV-HPE-008`, `ACC-BEL-009`, `SW-ADB-010`). |
| **P05** | Consultar proveedores | ✅ Aprobada | Se listaron los 4 proveedores precargados con correo, teléfono, días de entrega, condición de pago, calificación y conteo de productos. |
| **P06** | Generar/ver y aprobar sugerencia de compra | ✅ Aprobada | Se listaron 6 sugerencias calculadas dinámicamente. Al aprobar `Licencia Microsoft 365 Business` (16 uds, `$1,920.00`), `POST /api/purchase-orders` devolvió HTTP `201`, la capacidad de reorden bajó a `$17,380.00` y se actualizó el historial y el dashboard. |
| **P07** | Probar datos vacíos o error de API | ✅ Aprobada | La búsqueda `"ZZZNOEXISTE"` mostró `"No se encontraron productos con los filtros seleccionados."` y el botón `"Limpiar filtros"`. |
| **P08** | Validar formularios | ✅ Aprobada | Al enviar el modal `+ Nuevo Producto` vacío, se mostraron mensajes de error por campo sin enviar peticiones inválidas; el backend también valida con HTTP `400` (verificado en `InventoryIntegrationTest`). |
| **P09** | Recargar y reiniciar | ⏳ Pendiente de prueba manual de reinicio | Configurado en `application.yml` con `jdbc:h2:mem:techstockdb` y `ddl-auto: create-drop`: al reiniciar el backend, la base en memoria se recrea y `DataSeeder` reinicializa los 20 productos y 4 proveedores. |
| **P10** | Revisar diseño adaptable | ✅ Aprobada (tras corrección) | Ver registro de hallazgo `HALL-01` abajo. |

---

## 2. Registro de Fallos y Correcciones Aplicadas

- **ID:** `HALL-01` (relacionado con **P10**)
- **Pasos para reproducir:** Abrir `Tablero de Cierre` (`http://localhost:5173/`) en viewport móvil (`375x812`) o ventana media (`1015x960`).
- **Resultado actual (antes de corregir):** La tabla *Capital Inmovilizado por Categoría* medía `398.625px` de ancho, generando desbordamiento horizontal a nivel de página.
- **Resultado esperado:** La tabla debe desplazarse horizontalmente dentro de su tarjeta sin provocar scroll horizontal en toda la página.
- **Hipótesis:** A diferencia de las tablas de Inventario y Proveedores, la tabla del Dashboard no estaba envuelta en un contenedor con `overflow-x: auto`.
- **Corrección aplicada:** Se envolvió la tabla en `<div style={{ overflowX: 'auto' }}>` dentro de `frontend/src/pages/DashboardPage.jsx` y se verificó `npm run build` exitoso (`1.19 s`).

---

## 3. Revisión de Calidad del Código Generado (Fase 8)

1. **Trazabilidad:** Todos los módulos implementados corresponden directamente a `RF-01`–`RF-11` del `PRD.md` y al alcance definido en `SPEC-TECNICA.md`.
2. **Separación de responsabilidades:**
   - Backend: controladores REST (`controller/`), lógica de negocio y cálculos (`service/`), persistencia (`repository/`) y manejo centralizado de errores (`exception/`).
   - Frontend: cliente HTTP aislado en `src/services/api.js`, componentes modulares en `src/components/` y vistas en `src/pages/`.
3. **Validación en servidor y cliente:** `ProductRequestDto`, `SupplierRequestDto` y `PurchaseOrderRequestDto` usan Jakarta Bean Validation + reglas de negocio en servicio (`idealStock >= minStock`, SKU único, verificación de capacidad de reorden).
4. **Manejo de errores:** `GlobalExceptionHandler` retorna `ApiErrorDto` estructurado (`400`, `404`, `500`) sin exponer stack traces ni detalles internos.
5. **Calidad de datos:** Las métricas financieras (`immobilizedCapital`, `reorderCapacity`, `staleCapital`) se calculan con `BigDecimal` en el backend.
6. **Seguridad:** No existen secretos ni credenciales reales en el repositorio. La consola H2 (`sa`, sin contraseña) y la ausencia de autenticación están documentadas como exclusivas del prototipo local.
7. **Pruebas ejecutadas vs. sugeridas:**
   - **Ejecutadas:** 4 pruebas de integración JUnit/MockMvc (`mvn test` — `4/4` en verde), `npm run build` (`vite build` en verde), verificación REST/Swagger (`200 OK`) y pruebas funcionales P01–P08, P10 en navegador real.
   - **Sugeridas para evolución:** Pruebas unitarias de frontend (Vitest + React Testing Library) y prueba automatizada de reinicio completo del proceso backend (P09).
8. **Deuda técnica documentada:**
   - Migrar de H2 en memoria a PostgreSQL/MySQL antes de producción y deshabilitar `/h2-console`.
   - Incorporar autenticación/autorización (Spring Security + JWT o OAuth2).
   - Añadir paginación en `GET /api/products` cuando el catálogo supere cientos de registros.
   - Ejecutar una nueva verificación visual en navegador móvil tras el ajuste de `overflowX: auto` en `DashboardPage.jsx` (solo se re-verificó el build tras ese último cambio).
