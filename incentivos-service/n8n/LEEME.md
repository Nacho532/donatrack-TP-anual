# Difusión de insignias y del ranking con n8n

incentivos-service llama al webhook de este flujo (`DifusionN8nObserver`) en dos casos:

- **Un donante obtiene una insignia:** manda
  `{tipo: "insignia", donanteId, nombreDonante, insignia, descripcion, categoria, texto}`.
- **Se genera el ranking mensual** (al cierre del mes, o a demanda con «Generar ahora»): manda los tres
  primeros, `{tipo: "ranking", anio, mes, titulo, podio, texto}`. `podio` trae una línea por puesto
  («1. Ana Pérez - 4 misiones»). Un ranking sin donantes no se difunde. Si se genera el mes en curso, el
  título dice «Ranking parcial».

El flujo:

1. **Difusión recibida** (Webhook `POST /webhook/insignia-obtenida`): recibe cualquiera de los dos.
2. **¿Es el ranking?** (If): mira el campo `tipo`.
3. **Imagen del ranking** o **Imagen de la insignia** (Edit Image): genera un PNG de 1080×1080 con el
   título y el podio, o con la insignia, el donante y su categoría.
4. **Publicar en el canal** (Telegram): publica la imagen con el campo `texto` en el canal de la comunidad.

La URL conserva el nombre `insignia-obtenida` para no cambiar la configuración de incentivos
(`N8N_WEBHOOK_URL`).

## Cómo levantarlo

1. `docker compose up -d n8n` (desde la raíz del repo) y entrar a http://localhost:5678.
2. *Workflows → Import from File* → `difusion-insignias.json`.
3. Crear la credencial **Telegram API** con el token del bot (BotFather) y elegirla en el nodo
   *Publicar en el canal*. El bot tiene que ser administrador del canal; cambiar `@donatrack_comunidad`
   por el canal real.
4. Activar el workflow. La URL del webhook de producción es
   `http://localhost:5678/webhook/insignia-obtenida`, la que usa incentivos por defecto
   (`incentivos.n8n.webhook-url`, variable `N8N_WEBHOOK_URL`; vacía = difusión apagada).

Para probar sin publicar, usar *Test workflow* y la URL `/webhook-test/insignia-obtenida`. Un ejemplo
del ranking:

```bash
curl -X POST http://localhost:5678/webhook-test/insignia-obtenida -H 'Content-Type: application/json' \
  -d '{"tipo":"ranking","anio":2026,"mes":11,"titulo":"Ranking de noviembre 2026","podio":"1. Ana Pérez - 4 misiones\n2. Juan Gómez - 2 misiones\n3. Sol Díaz - 1 misión","texto":"Ranking de noviembre 2026 en DonaTrack: los donantes con más misiones cumplidas."}'
```

Para publicar en otra red social alcanza con reemplazar el último nodo por el de esa red
(X, Mastodon, etc.), usando la misma imagen (`data`) y el campo `texto`.
