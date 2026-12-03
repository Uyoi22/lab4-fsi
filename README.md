# TechStock Pro — Inventario, Proveedores y Flujo de Caja

Prototipo funcional web para apoyar el **cierre mensual**, el **control de inventario tecnológico**, la detección de **stock crítico** y **baja rotación (> 90 días)**, la **gestión de proveedores** y la generación de **órdenes de compra sugeridas**.

---

## 1. Documentación del Proyecto

- **Requerimientos de Producto:** [PRD.md](PRD.md)
- **Guía de Diseño Visual:** [design.md](design.md)
- **Mockups HTML de Referencia:** [mockups/stitch/](mockups/stitch/)
- **Especificación Técnica:** [SPEC-TECNICA.md](SPEC-TECNICA.md)
- **Matriz de Pruebas y Calidad:** [MATRIZ-PRUEBAS.md](MATRIZ-PRUEBAS.md)

---

## 2. Requisitos y Versiones Verificadas

| Herramienta / Tecnología | Versión Utilizada |
|---|---|
| **Java JDK** | `21.0.7` |
| **Apache Maven** | `3.9.16` |
| **Spring Boot** | `3.4.3` |
| **H2 Database** | `2.3.232` (en memoria) |
| **Node.js** | `v24.20.0` |
| **npm** | `11.19.0` |
| **React** | `19.0.0` |
| **Vite** | `6.4.6` |

---

## 3. Estructura del Repositorio

```text
lab4-fsi/
├── PRD.md                  # Documento de Requerimientos de Producto
├── design.md               # Guía de estilo y tokens visuales
├── SPEC-TECNICA.md         # Arquitectura, modelo de datos y contrato REST
├── MATRIZ-PRUEBAS.md       # Matriz P01-P10, hallazgos y revisión de calidad
├── mockups/stitch/         # Prototipos HTML de las 3 vistas principales
├── backend/                # API REST Spring Boot + JPA + H2 (20 productos semilla)
└── frontend/               # Aplicación SPA React + Vite
```

---

## 4. Instrucciones de Ejecución Local

### 4.1 Backend (Spring Boot — Puerto `8080`)
```powershell
cd backend
mvn spring-boot:run
```
*(Si el entorno tiene poca memoria virtual disponible, usar: `mvn spring-boot:run "-Dspring-boot.run.jvmArguments=-Xms128m -Xmx512m"`)*

- **API REST Base:** `http://localhost:8080/api`
- **Documentación OpenAPI / Swagger UI:** `http://localhost:8080/swagger-ui.html`
- **Consola H2 (solo desarrollo):** `http://localhost:8080/h2-console`  
  - JDBC URL: `jdbc:h2:mem:techstockdb` · Usuario: `sa` · Contraseña: *(vacía)*

### 4.2 Frontend (React + Vite — Puerto `5173`)
En una segunda terminal:
```powershell
cd frontend
npm install
npm run dev
```
Abrir en el navegador la URL mostrada en consola (`http://localhost:5173/`).

---

## 5. Pruebas Automatizadas

Para ejecutar la suite de integración del backend (JUnit 5 + MockMvc):
```powershell
cd backend
mvn test
```

Para compilar el bundle de producción del frontend:
```powershell
cd frontend
npm run build
```

---

## 6. Notas del Prototipo (MVP)
- La base de datos **H2 en memoria** se reinicializa en cada arranque con **4 proveedores**, **20 productos** y el flujo de caja del periodo `2026-12` mediante `DataSeeder`.
- La autenticación de usuarios está fuera del alcance de esta primera versión; no usar este prototipo con datos reales en producción sin incorporar seguridad y base de datos persistente.
