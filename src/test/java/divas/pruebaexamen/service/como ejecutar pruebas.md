# Cómo ejecutar las pruebas

Abre PowerShell en la carpeta `ExamenEmbotelladora` y ejecuta:

```powershell
mvn test
```

Para ejecutar solo las pruebas de integración con MySQL:

```powershell
mvn -Dtest=CasoNegocioMySqlIntegrationTest test
```

MySQL debe estar iniciado. Por defecto, las pruebas se conectan a `localhost:3306` con el usuario `root` y contraseña vacía. Si tu configuración es distinta, puedes definir `embotelladora.test.server-url`, `embotelladora.test.user` y `embotelladora.test.password` como propiedades de Maven o de ejecución del IDE.

Las pruebas crean y limpian las tablas de `embotelladora_test`; no guardes datos que quieras conservar en esa base. No es necesario ejecutar `script sql/script.sql`, que corresponde a la base `embotelladora`.
