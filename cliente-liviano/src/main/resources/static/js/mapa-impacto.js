(function () {
    const contenedor = document.getElementById('mapa');
    if (!contenedor) return;

    const alertaVacia = document.getElementById('sin-entregas');

    const mapa = L.map(contenedor).setView([-34.65, -58.55], 10);
    L.tileLayer('https://tile.openstreetmap.org/{z}/{x}/{y}.png', {
        maxZoom: 19,
        attribution: '&copy; OpenStreetMap'
    }).addTo(mapa);

    function escapar(texto) {
        const div = document.createElement('div');
        div.textContent = texto ?? '';
        return div.innerHTML;
    }

    function formatearFecha(iso) {
        if (!iso) return 'sin fecha';
        return new Date(iso).toLocaleDateString('es-AR', { day: '2-digit', month: '2-digit', year: 'numeric' });
    }

    function armarPopup(m) {
        const total = m.cantidadEntregas === 1 ? '1 entrega recibida' : `${m.cantidadEntregas} entregas recibidas`;
        const items = m.ultimasEntregas.map(e =>
            `<li>${escapar(e.carga)} <span style="opacity: .7;">(${formatearFecha(e.fecha)})</span></li>`
        ).join('');
        return `
      <p class="map-pin__popup-title">${escapar(m.razonSocial)}</p>
      <p class="map-pin__popup-location">📍 ${escapar(m.direccion)}</p>
      <p class="map-pin__popup-subtitle">${total}. Últimas:</p>
      <ul class="map-pin__popup-list">${items}</ul>`;
    }

    fetch(contenedor.dataset.url, { headers: { Accept: 'application/json' } })
        .then(r => (r.ok ? r.json() : []))
        .catch(() => [])
        .then(marcadores => {
            if (marcadores.length === 0) {
                alertaVacia.hidden = false;
                return;
            }
            const capas = marcadores.map(m => L.marker([m.latitud, m.longitud]).bindPopup(armarPopup(m)));
            const grupo = L.featureGroup(capas).addTo(mapa);
            mapa.fitBounds(grupo.getBounds(), { padding: [40, 40], maxZoom: 13 });
        });
})();