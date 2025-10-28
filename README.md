# Conecta-DS

## Pruebas unitarias

Este proyecto usa Gradle y JUnit 5 (Jupiter).

- Para ejecutar las pruebas en Windows PowerShell:

```powershell
./gradlew.bat test
```

- Para ver el reporte HTML de pruebas, abre:
  - `build/reports/tests/test/index.html`

Las pruebas cubren:
- `Model.Perfil`: validaciones, amigos y estructura UF
- `Model.RedSocial`: CRUD básico y carga desde `perfiles.json`
- `Model.MotorSugerencias`: sugerencias con y sin filtros
- `Service.WeightedQuickUnionUF`: operaciones de unión/búsqueda y validaciones
- `Service.GraphVisualizer`: validación de constructor (sin abrir GUI)
- `Main`: verificación de firma del método `main`
