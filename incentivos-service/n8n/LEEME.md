# Difusión de insignias con n8n

Cuando un donante obtiene una insignia, incentivos-service llama al webhook de este flujo
(`DifusionN8nObserver`). El flujo:

1. **Insignia obtenida** (Webhook `POST /webhook/insignia-obtenida`): recibe
   `{donanteId, nombreDonante, insignia, descripcion, categoria, texto}`.
2. **Imagen de la insignia** (Edit Image): genera una imagen PNG de 1080×1080 con el nombre de la
   insignia, el del donante y su categoría.
3. **Publicar en el canal** (Telegram): publica la imagen con el texto descriptivo, que menciona al
   donante, en el canal público de la comunidad.

## Cómo levantarlo

1. `docker compose up -d n8n` (desde la raíz del repo) y entrar a http://localhost:5678.
2. *Workflows → Import from File* → `difusion-insignias.json`.
3. Crear la credencial **Telegram API** con el token del bot (BotFather) y elegirla en el nodo
   *Publicar en el canal*. El bot tiene que ser administrador del canal; cambiar `@donatrack_comunidad`
   por el canal real.
4. Activar el workflow. La URL del webhook de producción es
   `http://localhost:5678/webhook/insignia-obtenida`, la que usa incentivos por defecto
   (`incentivos.n8n.webhook-url`, variable `N8N_WEBHOOK_URL`; vacía = difusión apagada).

Para probar sin publicar, usar *Test workflow* y la URL `/webhook-test/insignia-obtenida`.

Para publicar en otra red social alcanza con reemplazar el último nodo por el de esa red
(X, Mastodon, etc.), usando la misma imagen (`data`) y el campo `texto`.
