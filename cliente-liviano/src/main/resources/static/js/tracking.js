(function () {
    const contenedor = document.getElementById('mapa');
    if (!contenedor) return;

    const urlDatos = contenedor.dataset.url;          // lo pone Thymeleaf con th:data-url
    const destino = contenedor.dataset.destino;       // "tu sede" o "el destino"
    const alertaVacia = document.getElementById('sin-camiones');
    const INTERVALO_MS = 10000;
    const MINUTOS_DESACTUALIZADO = 5;

    const mapa = L.map(contenedor).setView([-34.6037, -58.3816], 11);   // CABA por defecto
    L.tileLayer('https://tile.openstreetmap.org/{z}/{x}/{y}.png', {
        maxZoom: 19,
        attribution: '&copy; OpenStreetMap'
    }).addTo(mapa);

    const icono = L.divIcon({ className: 'tracking-truck-icon', html: '🚚', iconSize: [28, 28] });
    const marcadores = new Map();                     // rutaId -> marcador
    let yaEncuadro = false;

    function escapar(texto) {
        const div = document.createElement('div');
        div.textContent = texto ?? '';
        return div.innerHTML;
    }

    function textoParadas(n) {
        if (n === 0) return 'Llegada inminente';
        return n === 1 ? `Le queda 1 parada antes de ${destino}` : `Le quedan ${n} paradas antes de ${destino}`;
    }

    function textoActualizacion(iso) {
        if (!iso) return 'Sin reportes de ubicación';
        const fecha = new Date(iso);
        const minutos = Math.round((Date.now() - fecha.getTime()) / 60000);
        const hora = fecha.toLocaleTimeString('es-AR', { hour: '2-digit', minute: '2-digit' });
        return minutos > MINUTOS_DESACTUALIZADO
            ? `Última actualización: ${hora} (hace ${minutos} min)`
            : `Última actualización: ${hora}`;
    }

    function armarPopup(entregas) {
        const camion = entregas[0];
        const items = entregas
            .filter(e => e.carga != null)
            .map(e => `<li><strong>${escapar(e.carga)}</strong> → ${escapar(e.destino)}<br>${textoParadas(e.paradasAntes)}</li>`)
            .join('');
        return `
            <p class="tracking-popup__truck-id">Camión ${escapar(camion.patente)}</p>
            <p class="tracking-popup__cargo">Recorrido ${camion.avancePorcentaje}% completado</p>
            ${camion.resumen ? `<p style="margin: .25rem 0;">${escapar(camion.resumen)}</p>` : ''}
            ${items ? `<ul style="padding-left: 1rem; margin: .5rem 0;">${items}</ul>` : ''}
            <p style="font-size: .8rem; opacity: .75;">${textoActualizacion(camion.ultimaActualizacion)}</p>`;
    }

    async function refrescar() {
        let datos;
        try {
            const respuesta = await fetch(urlDatos, { headers: { Accept: 'application/json' } });
            if (!respuesta.ok) return;
            datos = await respuesta.json();
        } catch {
            return;                                       // sin red: se quedan las últimas posiciones
        }

        if (alertaVacia) alertaVacia.hidden = datos.length > 0;

        const porRuta = new Map();
        for (const d of datos) {
            if (!porRuta.has(d.rutaId)) porRuta.set(d.rutaId, []);
            porRuta.get(d.rutaId).push(d);
        }

        for (const [rutaId, entregas] of porRuta) {
            const camion = entregas[0];
            if (camion.latitud == null || camion.longitud == null) continue;
            const posicion = [camion.latitud, camion.longitud];
            const popup = armarPopup(entregas);

            const existente = marcadores.get(rutaId);
            if (existente) {
                existente.setLatLng(posicion).setPopupContent(popup);
            } else {
                marcadores.set(rutaId, L.marker(posicion, { icon: icono }).addTo(mapa).bindPopup(popup));
            }
        }

        for (const [rutaId, marcador] of marcadores) {
            if (!porRuta.has(rutaId)) {
                mapa.removeLayer(marcador);
                marcadores.delete(rutaId);
            }
        }

        if (!yaEncuadro && marcadores.size > 0) {
            mapa.fitBounds(L.featureGroup([...marcadores.values()]).getBounds(), { padding: [40, 40], maxZoom: 14 });
            yaEncuadro = true;
        }
    }

    refrescar();
    setInterval(refrescar, INTERVALO_MS);
})();
