# Documentación

Explicación del sistema módulo por módulo, pensada para leer y para consultar durante la
presentación. Son páginas HTML autocontenidas: se abren con doble clic, sin servidor ni conexión.

Empezar por [`index.html`](index.html), que enlaza al resto.

| Archivo | Qué contiene |
| --- | --- |
| `index.html` | Índice de toda la documentación. |
| `overview.html` | Diagrama de componentes, flujo de datos, el Ejemplo 2 recorrido de punta a punta y las decisiones de diseño con su costo. |
| `commons.html` | `Token`, el AST, `Version`, `DataType`, `PrintScriptException` y `ConfigurationException`. |
| `lexer.html` | Del texto a los tokens: un scanner sobre el vocabulario de la versión, 1.0 vs 1.1 y la pereza medida. |
| `parser.html` | `TokenCursor`, `Grammar` y una clase por sentencia: el antes y después del refactor, el camino de cada error y cómo se agrega una sentencia. |
| `interpreter.html` | El ciclo de evaluadores, la traza del Ejemplo 2 y el tipado de `readInput`. |
| `formatter.html` | El formateo por huecos entre tokens, con un antes y después por regla. |
| `linter.html` | De la configuración a las reglas, y cómo se reportan las violaciones. |
| `cli.html` | Las cuatro operaciones y un runbook de demo con la salida real de cada comando. |
| `github.html` | CI, CD y cómo se publica una versión nueva de los paquetes. |

Para abrir el índice desde la terminal, en la raíz del repositorio:

```bash
open docs/index.html
```

## Notas

- El texto de las fichas está en inglés; este índice y este README, en español.
- Cada ficha dice arriba qué commit describe (`Printscript2026 @ …`), y las salidas, trazas y
  referencias `Archivo.kt:línea` corresponden a ese commit. Si el código cambia, hay que volver a
  citar las líneas que se corrieron y actualizar ese sello.
- Las fichas cargan tipografías desde Google Fonts. Sin conexión se ven igual, con las
  tipografías del sistema.
- Cada ficha tiene un autotest cuyas marcas se guardan sólo en el navegador que las abre.
