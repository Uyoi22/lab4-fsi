# Product Requirement Document (PRD)
## Sistema de Gestión de Inventario, Proveedores y Flujo de Caja para Suministros Informáticos

**Versión:** 1.0 (MVP)  
**Fecha:** 2026-12-03  
**Estado:** Pendiente de aprobación  

---

## 1. Resumen Ejecutivo y Problema del Negocio

### 1.1 Contexto
Una empresa comercializadora de suministros informáticos (computadores de escritorio, portátiles, accesorios, licencias de software, componentes, servidores y UPS) enfrenta dificultades al realizar su **cierre mensual**. Actualmente, la información sobre existencias, rotación de productos, compromisos financieros con proveedores y disponibilidad de caja se encuentra fragmentada.

### 1.2 Declaración del Problema
> *"Como dueño de un negocio que vende equipos de cómputo, cuando hago el cierre de mes, quiero ver los gastos, ingresos, inventario y compromisos financieros de mi negocio, para poder decidir de forma informada si hago un nuevo pedido a mis proveedores sin comprometer el flujo de caja."*

### 1.3 Objetivos del Producto
1. Centralizar en un tablero ejecutivo la salud financiera de cierre mensual y el estado del inventario.
2. Visibilizar oportunamente productos en estado crítico (riesgo de quiebre de stock) y productos de baja rotación o riesgo de obsolescencia (> 90 días en inventario).
3. Apoyar la selección de proveedores y la generación de órdenes de compra sugeridas basadas en reglas de negocio explícitas (stock, rotación y capacidad de reorden).

---

## 2. Usuarios y Experiencia de Usuario

### 2.1 Usuario Objetivo (MVP)
- **Dueño del negocio / Administrador de almacén y compras:** Toma decisiones de cierre de mes, revisa la liquidez disponible para compras, identifica productos estancados o críticos y aprueba sugerencias de reabastecimiento con proveedores.

### 2.2 Principios de Experiencia de Usuario (UX)
- **Lectura rápida de KPIs:** Los indicadores financieros y de inventario deben comprenderse en segundos al abrir el sistema.
- **Trazabilidad de decisiones:** Cada sugerencia de compra debe explicar por qué se recomienda (déficit frente al stock ideal, días en inventario y costo estimado frente a la capacidad de reorden).
- **Retroalimentación clara:** Estados de carga, listas vacías, validaciones de formulario y errores de API deben mostrarse con mensajes comprensibles y nunca bloquear la interfaz.

---

## 3. Alcance del Producto

### 3.1 Incluido en el MVP (Espacio de la Solución)
1. **Módulo 1 — Tablero de cierre mensual y salud financiera:**
   - Resumen de métricas ejecutivas: ingresos del mes, gastos/compromisos de pago, flujo neto disponible, capital inmovilizado en inventario y capacidad de reorden.
   - Indicadores de estado de cierre y alertas rápidas (cantidad de productos críticos y productos con > 90 días).
2. **Módulo 2 — Inventario y catálogo tecnológico:**
   - Listado completo de productos tecnológicos con SKU, nombre, marca, categoría/subcategoría, costo unitario, precio de venta, stock actual, stock mínimo, stock ideal, días en inventario y proveedor asociado.
   - Filtros dinámicos: búsqueda por texto (SKU/nombre/marca), filtro por categoría, filtro de **productos críticos** (`stockActual <= stockMinimo`) y filtro de **baja rotación / obsolescencia** (`diasEnInventario > 90`).
   - Registro y edición básica de productos con validación de reglas de negocio.
3. **Módulo 3 — Proveedores y órdenes de compra sugeridas:**
   - Listado y gestión básica de proveedores (nombre, contacto, tiempo de entrega en días, condiciones de pago, calificación).
   - Comparación de costos y condiciones entre proveedores para facilitar la selección.
   - Generación y consulta de **órdenes de compra sugeridas** calculadas dinámicamente a partir del stock actual vs. ideal, la rotación y la capacidad de flujo de caja.

### 3.2 Fuera del Alcance Inicial (Exclusiones Deliberadas)
- Facturación electrónica integrada con entidades tributarias.
- Contabilidad completa o sustitución de un sistema contable/ERP.
- Comercio electrónico B2C y pasarelas de pago en línea.
- Módulo de nómina, prestaciones sociales o parafiscales.
- Autenticación, roles y autorización de usuarios en esta primera versión del prototipo.

---

## 4. Métricas de Éxito de Referencia

| Métrica | Descripción | Meta / Criterio en MVP |
|---|---|---|
| **Tiempo de consolidación de cierre** | Reducir el tiempo requerido para consolidar la vista de cierre mensual. | Visualización consolidada en < 3 clics desde el tablero principal. |
| **Detección de quiebres de stock** | Identificar productos de alta demanda por debajo del mínimo. | 100% de productos con `stockActual <= stockMinimo` visibles mediante filtro dedicado. |
| **Precisión de capacidad de reorden** | Evitar pedidos imprevistos que superen el flujo de caja disponible. | Cálculo automático visible de `capacidadReorden = ingresosMes - compromisosPago`. |
| **Adopción de sugerencias de compra** | Proporción de órdenes generadas a partir de recomendaciones del sistema. | Todas las sugerencias incluyen cantidad recomendada, costo total y proveedor sugerido. |

---

## 5. Requisitos Funcionales (MVP)

| ID | Módulo | Requisito | Criterio de Aceptación / Verificación |
|---|---|---|---|
| **RF-01** | Tablero | Visualizar resumen financiero de cierre mensual. | El dashboard muestra ingresos del mes, compromisos/gastos, flujo disponible (capacidad de reorden) y capital inmovilizado calculados desde el backend. |
| **RF-02** | Tablero | Visualizar alertas de inventario en el cierre. | El dashboard muestra el conteo exacto de productos críticos y productos con > 90 días, y permite navegar hacia ellos. |
| **RF-03** | Inventario | Consultar catálogo de productos tecnológicos. | La vista lista los productos con SKU, nombre, marca, categoría, costos, precios, stock (actual/mínimo/ideal), días en inventario y proveedor. |
| **RF-04** | Inventario | Filtrar productos críticos. | Al activar el filtro "Críticos", solo se muestran productos donde `stockActual <= stockMinimo`. |
| **RF-05** | Inventario | Filtrar productos con más de 90 días. | Al activar el filtro "> 90 días", solo se muestran productos con `diasEnInventario > 90` y se resalta su capital inmovilizado. |
| **RF-06** | Inventario | Buscar y filtrar por categoría. | El usuario puede combinar búsqueda por texto y filtro por categoría obteniendo resultados coherentes desde la API o estado sincronizado. |
| **RF-07** | Inventario | Crear o actualizar un producto. | El formulario valida campos obligatorios, valores numéricos no negativos y coherencia (`stockIdeal >= stockMinimo`); el backend rechaza datos inválidos con HTTP 400. |
| **RF-08** | Proveedores | Consultar y registrar proveedores. | Se visualiza el listado de proveedores con contacto, plazo de entrega, condiciones de pago y productos asociados; permite crear nuevos proveedores válidos. |
| **RF-09** | Proveedores | Comparar proveedores por producto/categoría. | Para un producto o categoría, el usuario puede comparar costos y plazos de entrega entre proveedores registrados. |
| **RF-10** | Órdenes | Generar sugerencias de orden de compra. | El sistema calcula sugerencias para productos con `stockActual <= stockMinimo` (y baja antigüedad/alta rotación), proponiendo `cantidadSugerida = stockIdeal - stockActual`, costo total y si cabe en la capacidad de reorden. |
| **RF-11** | Órdenes | Aprobar o registrar una orden sugerida (simulación MVP). | El usuario puede confirmar una sugerencia de compra; el sistema registra la orden en memoria y actualiza los compromisos de pago del mes. |

---

## 6. Flujos Principales

### Flujo 1: Cierre de mes y evaluación de capacidad de reorden
1. **Inicio:** El dueño abre la aplicación y accede al **Tablero de Cierre Mensual**.
2. **Decisión:** Revisa ingresos del mes, compromisos pendientes, capacidad de reorden y capital inmovilizado en productos > 90 días.
3. **Resultado:** Determina cuánto presupuesto libre tiene para comprar este mes y detecta si existen alertas de stock crítico.

### Flujo 2: Revisión de inventario crítico y baja rotación
1. **Inicio:** Desde el tablero o menú lateral, ingresa a **Inventario y Catálogo**.
2. **Decisión:** Aplica el filtro de **Críticos** para ver qué se está agotando, o el filtro **> 90 días** para identificar capital estancado (candidato a liquidación/descuento antes de comprar más).
3. **Resultado:** Obtiene la lista exacta de productos que requieren acción inmediata.

### Flujo 3: Comparación de proveedores y orden sugerida
1. **Inicio:** Ingresa a **Proveedores y Órdenes Sugeridas**.
2. **Decisión:** Revisa las recomendaciones generadas automáticamente, compara el costo y tiempo de entrega del proveedor asignado frente a alternativas y verifica que el total no exceda la capacidad de reorden.
3. **Resultado:** Aprueba la orden de compra sugerida, quedando registrada en el cierre mensual y actualizando los compromisos financieros.

---

## 7. Requisitos No Funcionales

| ID | Categoría | Criterio Comprobable |
|---|---|---|
| **RNF-01** | Rendimiento | Las consultas de listado, filtrado y dashboard responden en `< 500 ms` en entorno local con el conjunto inicial de 20+ productos de prueba. |
| **RNF-02** | Validación e Integridad | Toda regla de negocio (campos obligatorios, precios/stocks >= 0, SKU único) se valida tanto en el frontend como en el backend (Bean Validation + excepciones de negocio). |
| **RNF-03** | Manejo de Errores | La API devuelve respuestas JSON estructuradas ante errores (400/404/500) sin exponer trazas de pila (`stack traces`) ni datos sensibles; el frontend muestra mensajes claros. |
| **RNF-04** | Usabilidad y Responsividad | La interfaz web conserva legibilidad y usabilidad en resoluciones de escritorio (`1280px+`) y tablet/móvil (`768px` / `375px`) sin desbordamientos horizontales críticos. |
| **RNF-05** | Persistencia (Prototipo) | El backend utiliza base de datos H2 en memoria precargada con al menos 20 registros de prueba representativos al iniciar la aplicación. |

---

## 8. Priorización (MVP vs. Mejoras Futuras)

### Must Have (Imprescindible en el MVP)
- Tablero de cierre mensual con KPIs financieros y de inventario alimentados por la API.
- Catálogo de productos con filtros de **críticos** y **> 90 días** + alta/edición validada.
- Gestión de proveedores y tabla comparativa básica.
- Motor de sugerencias de órdenes de compra basado en reglas explícitas y actualización de compromisos al confirmar.

### Mejoras Futuras (Post-MVP)
- Autenticación y control de acceso por roles (dueño, bodeguero, contador).
- Persistencia en base de datos relacional productiva (PostgreSQL / MySQL) con historial de cierres mensuales.
- Exportación de órdenes de compra a PDF/Excel y envío automático por correo a proveedores.
- Integración con facturación electrónica y contabilidad.
