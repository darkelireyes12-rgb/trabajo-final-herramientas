# Guía de Contribución — FitWeb

## 1. Preparación del entorno local

1. Clonar el repositorio:
   ```bash
   git clone [https://github.com/darkelireyes12-rgb/trabajo-final-herramientas.git](https://github.com/darkelireyes12-rgb/trabajo-final-herramientas.git)
   cd trabajo-final-herramientas
   ```
2. Cambiar a la rama de integración y actualizar:
   ```bash
   git checkout develop
   git pull origin develop
   ```
3. Requisitos mínimos: **Java 21**, **Maven** (o `./mvnw`), **Node.js 22** y **MySQL 8**.

## 2. Convención de commits

Se utiliza **Conventional Commits** para mantener un historial claro:

- `feat:` nueva funcionalidad.
- `fix:` corrección de un error.
- `test:` creación o ajuste de pruebas unitarias.
- `docs:` cambios en documentación o manuales.
- `ci:` cambios en workflows de GitHub Actions.
- `chore:` tareas de mantenimiento o configuración inicial.

Ejemplo: `fix: rechazar contraseñas compuestas solo por espacios`

## 3. Flujo para subir cambios

1. Crear una rama desde `develop`:
   ```bash
   git checkout -b feature/nombre-descriptivo
   ```
2. Realizar los cambios y verificar localmente que compilen y pasen las pruebas.
3. Hacer commit y subir la rama:
   ```bash
   git add .
   git commit -m "feat: descripcion breve del cambio"
   git push -u origin feature/nombre-descriptivo
   ```
4. Abrir un **Pull Request** apuntando a `base: develop`.
5. Esperar a que el check `build-test` finalice en verde y fusionar.