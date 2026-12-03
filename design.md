# Guía de Diseño Visual (`design.md`)
## Sistema de Inventario, Proveedores y Flujo de Caja — TechStock Pro

---

## 1. Paleta de Colores

| Rol | Token CSS | Hex | Uso |
|---|---|---|---|
| **Primario** | `--color-primary` | `#1E40AF` | Barra lateral activa, botones principales, enlaces y acentos corporativos |
| **Primario Hover** | `--color-primary-hover` | `#1D4ED8` | Estado hover de botones primarios |
| **Fondo General** | `--color-bg` | `#F8FAFC` | Fondo del área de trabajo |
| **Superficie / Tarjeta** | `--color-surface` | `#FFFFFF` | Tarjetas KPI, tablas, modales y formularios |
| **Borde Sutil** | `--color-border` | `#E2E8F0` | Divisores de tabla, bordes de tarjetas e inputs |
| **Texto Principal** | `--color-text` | `#0F172A` | Títulos, valores KPI y celdas principales |
| **Texto Secundario** | `--color-muted` | `#64748B` | Etiquetas, subtítulos y metadatos |
| **Éxito / Saludable** | `--color-success` | `#15803D` (`#DCFCE7` bg) | Stock saludable, flujo positivo, orden aprobada |
| **Advertencia / >90 días** | `--color-warning` | `#B45309` (`#FEF3C7` bg) | Baja rotación (> 90 días), precaución de caja |
| **Peligro / Crítico** | `--color-danger` | `#B91C1C` (`#FEE2E2` bg) | Stock crítico (`<= mínimo`), errores de API o validación |

---

## 2. Tipografía y Jerarquía

- **Fuente principal:** `Inter`, `system-ui`, `-apple-system`, `sans-serif`.
- **Fuente monoespaciada (SKUs y cifras tabulares):** `'JetBrains Mono'`, `ui-monospace`, `monospace` (`font-variant-numeric: tabular-nums`).
- **Escala:**
  - Título de vista (`h1`): `24px`, peso `700`, color `#0F172A`.
  - Subtítulo de sección (`h2`): `18px`, peso `600`.
  - Valor KPI: `28px`, peso `700`, `tabular-nums`.
  - Texto base y tabla: `14px`, peso `400/500`.
  - Etiquetas / Badges: `12px`, peso `600`.

---

## 3. Reglas de Distribución (Layout)

- **Navegación lateral fija (`240px` en escritorio):** Logo + 3 enlaces principales correspondientes a los 3 módulos del PRD (*Tablero de Cierre*, *Inventario y Catálogo*, *Proveedores y Órdenes*). En móvil/tablet (`< 768px`), colapsa a barra superior o menú desplegable.
- **Área de contenido:** Máximo `1280px` centrado con padding `24px` (`16px` en móvil), rejilla de 12 columnas o CSS Grid responsivo (`repeat(auto-fit, minmax(220px, 1fr))` para KPIs).
- **Tablas legibles:** Encabezado fijo o destacado (`#F1F5F9`), alineación a la derecha para montos y cantidades, alineación a la izquierda para texto, y contenedor `overflow-x: auto` para evitar desbordamiento en pantallas pequeñas.

---

## 4. Estados de Interfaz Obligatorios

1. **Estado de carga:** Indicador visual claro (*skeleton* o *spinner* con texto "Cargando datos...") mientras responde la API.
2. **Estado vacío:** Mensaje contextual cuando un filtro no arroja resultados (ej. *"No hay productos críticos con los filtros actuales"* + botón para limpiar filtros).
3. **Estado de error:** Banner de alerta no bloqueante con mensaje comprensible y botón "Reintentar".
4. **Confirmaciones:** Retroalimentación inmediata (*toast* o alerta verde) al crear un producto, registrar un proveedor o aprobar una orden sugerida.
