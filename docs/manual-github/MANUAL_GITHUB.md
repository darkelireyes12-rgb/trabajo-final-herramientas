# Manual de Gestión de GitHub — Proyecto FitWeb

Este documento define las normas de versionamiento, flujo de trabajo, integración/despliegue continuo (CI/CD) y seguimiento de tareas del repositorio `trabajo-final-herramientas`.

## 1. Estructura del repositorio

- `demo/`: Backend desarrollado en Spring Boot (Java 21, Maven).
- `frontend/`: Aplicación web desarrollada en Angular (Node.js 22).
- `database/`: Scripts de base de datos MySQL.
- `.github/workflows/`: Pipelines automatizados de CI, QA y CD.
- `docs/manual-github/`: Documentación de gestión y contribución en GitHub.

## 2. Estrategia de ramas (GitFlow)

| Rama | Propósito | Reglas de protección |
| :--- | :--- | :--- |
| `main` | Código estable listo para producción. | Ruleset `proteccion-main`: exige PR, check `qa` en verde, bloquea *force push* y eliminación. |
| `develop` | Rama de integración de nuevas funcionalidades. | Ruleset `proteccion-develop`: exige PR, check `build-test` en verde, bloquea *force push* y eliminación. |
| `feature/*` | Desarrollo de funcionalidades o mejoras puntuales. | Nace de `develop` y se integra nuevamente a `develop` vía Pull Request. |
| `hotfix/*` | Correcciones urgentes en producción. | Nace de `main` y se integra a `main` y `develop`. |

## 3. Flujo automatizado de CI/CD (GitHub Actions)

1. **CI - Integración Continua (`ci.yml`)**: Se ejecuta en `push` y `pull_request` sobre `develop` y ramas `feature/*`. Compila el backend con Maven, corre las pruebas unitarias (JUnit 5) y verifica el build de Angular.
2. **QA - Validación previa a Producción (`qa.yml`)**: Se dispara al abrir un Pull Request hacia `main`. Valida el origen de la rama (`develop` o `hotfix/*`), ejecuta pruebas completas y genera el artefacto `reporte-qa`.
3. **CD - Despliegue a Producción (`cd.yml`)**: Se ejecuta al fusionar cambios en `main`. Empaqueta los artefactos `fitweb-backend-jar` y `fitweb-frontend-dist` y pausa el despliegue en el entorno `production` hasta recibir aprobación manual del revisor asignado.

## 4. Gestión de tareas (Issues, Kanban y Roadmap)

- Cada requerimiento o incidencia se registra como un **Issue** con etiquetas (`backend`, `frontend`, `database`, `ci-cd`, `docs`), prioridad y *checklist* de criterios de aceptación.
- El avance se controla en **GitHub Projects** mediante un tablero Kanban de 5 columnas: `Backlog`, `To Do`, `In Progress`, `Code Review` y `Done`.
- La planificación temporal del equipo se visualiza en la vista **Roadmap** (diagrama Gantt) con fechas de inicio y fin por hito (*Milestone*).