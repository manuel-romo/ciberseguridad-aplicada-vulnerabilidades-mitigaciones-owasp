# atacante

Servidor que simula la infraestructura del atacante (puerto **9090**). No forma parte
del producto: representa la herramienta del adversario. Recibe lo que el XSS roba del
navegador de la víctima y lo muestra en un panel.

## Cómo ejecutarlo
1. En IntelliJ, **Open** y selecciona la carpeta `atacante` (en una ventana aparte).
2. Espera a que Maven termine de importar.
3. Ejecuta `AtacanteApplication`.

- Panel: http://localhost:9090/
- Ruta de recolección (la invoca el script XSS): http://localhost:9090/recolectar?token=...
