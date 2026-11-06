// Mapa de camiones en ruta con refresco cada 15 segundos. Lo usan el dashboard administrativo (P24) y el seguimiento
// de la entidad (P23).
// Mejora progresiva: sin JavaScript (o si Leaflet no carga) se ve el listado que arma el servidor, con el enlace
// "Actualizar". Con JavaScript, cada <li data-clave data-lat data-lon> es un marcador y el listado se actualiza con
// el JSON de data-url sin recargar la página. Si cambia qué elementos hay, se recarga la página entera.
// Atributos del contenedor (#mapa-flota): data-url (JSON), data-campo (campo del JSON que identifica a cada uno),
// data-iconos (imágenes de Leaflet) y, opcionales, data-enlace + data-texto-enlace (enlace del globo: enlace + id).
document.addEventListener('DOMContentLoaded', () => {
    const contenedor = document.getElementById('mapa-flota');
    const listado = document.querySelector('[data-flota]');
    const estado = document.querySelector('[data-estado-flota]');
    if (!contenedor || !listado || !window.L) {
        return;
    }
    const REFRESCO_MS = 15000;
    const BUENOS_AIRES = [-34.6037, -58.3816];
    const campo = contenedor.dataset.campo || 'rutaId';

    contenedor.hidden = false;
    L.Icon.Default.imagePath = contenedor.dataset.iconos;
    const mapa = L.map(contenedor, { scrollWheelZoom: false });
    L.tileLayer('https://tile.openstreetmap.org/{z}/{x}/{y}.png', {
        maxZoom: 19,
        attribution: '&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a>'
    }).addTo(mapa);

    const marcadores = new Map(); // id -> marcador

    const globo = (patente, resumen, id) => {
        const ficha = document.createElement('div');
        const titulo = document.createElement('strong');
        titulo.textContent = patente;
        const texto = document.createElement('p');
        texto.textContent = resumen;
        ficha.append(titulo, texto);
        if (contenedor.dataset.enlace) {
            const enlace = document.createElement('a');
            enlace.href = contenedor.dataset.enlace + encodeURIComponent(id);
            enlace.textContent = contenedor.dataset.textoEnlace || 'Ver';
            ficha.append(enlace);
        }
        return ficha;
    };

    const ubicar = (id, patente, lat, lon, resumen) => {
        let marcador = marcadores.get(id);
        if (lat == null || lon == null || Number.isNaN(lat) || Number.isNaN(lon)) {
            if (marcador) {
                marcador.remove();
                marcadores.delete(id);
            }
            return;
        }
        if (!marcador) {
            marcador = L.marker([lat, lon], { title: patente, alt: 'Camión ' + patente }).addTo(mapa);
            marcadores.set(id, marcador);
        } else {
            marcador.setLatLng([lat, lon]);
        }
        if (marcador.getPopup()) {
            marcador.setPopupContent(globo(patente, resumen, id)); // si el globo está abierto, sigue abierto
        } else {
            marcador.bindPopup(globo(patente, resumen, id));
        }
    };

    // Marcadores iniciales, a partir del listado del servidor
    listado.querySelectorAll('[data-clave]').forEach((item) => {
        ubicar(item.dataset.clave, item.dataset.patente, parseFloat(item.dataset.lat), parseFloat(item.dataset.lon),
            item.querySelector('[data-resumen]').textContent);
    });
    if (marcadores.size > 0) {
        mapa.fitBounds(L.featureGroup([...marcadores.values()]).getBounds().pad(0.3), { maxZoom: 14 });
    } else {
        mapa.setView(BUENOS_AIRES, 11);
    }

    const hora = (iso) => {
        if (!iso) return '';
        const f = new Date(iso);
        const dos = (n) => String(n).padStart(2, '0');
        return dos(f.getDate()) + '/' + dos(f.getMonth() + 1) + ' ' + dos(f.getHours()) + ':' + dos(f.getMinutes());
    };

    const actualizar = async () => {
        let flota;
        try {
            const respuesta = await fetch(contenedor.dataset.url, { headers: { Accept: 'application/json' } });
            const tipo = respuesta.headers.get('Content-Type') || '';
            if (respuesta.redirected || !tipo.includes('application/json')) {
                estado.textContent = 'La sesión venció: volvé a ingresar para seguir viendo el mapa.';
                return false; // no se sigue consultando
            }
            if (!respuesta.ok) throw new Error(respuesta.status);
            flota = await respuesta.json();
        } catch (e) {
            estado.textContent = 'No se pudo actualizar (' + hora(new Date().toISOString()) + '). Se reintenta en 15 segundos.';
            return true;
        }

        const antes = [...listado.querySelectorAll('[data-clave]')].map((li) => li.dataset.clave).sort().join();
        const ahora = flota.map((c) => c[campo]).sort().join();
        if (antes !== ahora) {
            window.location.reload(); // salió, llegó o terminó un camión: se vuelve a armar todo en el servidor
            return false;
        }

        flota.forEach((c) => {
            const item = listado.querySelector('[data-clave="' + CSS.escape(c[campo]) + '"]');
            const resumen = c.avancePorcentaje + '% · ' + (c.resumen || '');
            item.querySelector('[data-resumen]').textContent = resumen;
            item.querySelector('[data-barra]').setAttribute('aria-valuenow', c.avancePorcentaje);
            item.querySelector('[data-barra-relleno]').style.width = c.avancePorcentaje + '%';
            item.querySelector('[data-ubicacion]').textContent = c.latitud != null && c.longitud != null
                ? 'Última ubicación: ' + hora(c.ultimaActualizacion) + (c.velocidad != null ? ' · ' + Math.round(c.velocidad) + ' km/h' : '')
                : 'Sin ubicación reportada todavía';
            ubicar(c[campo], c.patente, c.latitud, c.longitud, resumen);
        });
        estado.textContent = 'Actualizado a las ' + hora(new Date().toISOString()).slice(-5) + '. Se actualiza cada 15 segundos.';
        return true;
    };

    estado.textContent = 'Se actualiza cada 15 segundos.';
    const ciclo = async () => {
        if (await actualizar()) {
            setTimeout(ciclo, REFRESCO_MS);
        }
    };
    setTimeout(ciclo, REFRESCO_MS);
});
