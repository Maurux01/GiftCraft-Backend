(function () {
    "use strict";

    const script = document.currentScript;
    if (!script) {
        return;
    }

    const apiBase = new URL(script.dataset.apiBase || script.src, document.baseURI).origin;
    const selector = script.dataset.target || "[data-giftcraft-catalogo]";
    const contenedores = document.querySelectorAll(selector);
    const formatoPrecio = new Intl.NumberFormat("es-CO", {
        style: "currency",
        currency: "COP"
    });

    function agregarTexto(padre, etiqueta, clase, texto) {
        const elemento = document.createElement(etiqueta);
        elemento.className = clase;
        elemento.textContent = texto;
        padre.append(elemento);
        return elemento;
    }

    function urlImagen(ruta) {
        return new URL(ruta, `${apiBase}/`).href;
    }

    function crearTarjeta(producto) {
        const tarjeta = document.createElement("article");
        tarjeta.className = "giftcraft-producto";

        const imagen = document.createElement("img");
        imagen.className = "giftcraft-producto__imagen";
        imagen.src = urlImagen(producto.imagen);
        imagen.alt = producto.nombre || "Imagen del producto";
        imagen.loading = "lazy";
        imagen.decoding = "async";
        tarjeta.append(imagen);

        agregarTexto(tarjeta, "h2", "giftcraft-producto__nombre", producto.nombre || "Producto");

        if (producto.categoria) {
            agregarTexto(tarjeta, "p", "giftcraft-producto__categoria", producto.categoria);
        }
        if (producto.descripcion) {
            agregarTexto(tarjeta, "p", "giftcraft-producto__descripcion", producto.descripcion);
        }

        const precio = Number(producto.precio);
        if (Number.isFinite(precio)) {
            agregarTexto(tarjeta, "p", "giftcraft-producto__precio", formatoPrecio.format(precio));
        }

        const imagenesPorColor = producto.imagenesPorColor;
        if (imagenesPorColor && typeof imagenesPorColor === "object") {
            const variantes = Object.entries(imagenesPorColor);
            if (variantes.length > 0) {
                const selectorColor = document.createElement("select");
                selectorColor.className = "giftcraft-producto__colores";
                selectorColor.setAttribute("aria-label", `Color de ${producto.nombre || "producto"}`);

                variantes.forEach(([color, ruta], indice) => {
                    const opcion = document.createElement("option");
                    opcion.value = color;
                    opcion.textContent = color;
                    selectorColor.append(opcion);
                    if (indice === 0) {
                        imagen.src = urlImagen(ruta);
                        imagen.alt = `${producto.nombre || "Producto"} - ${color}`;
                    }
                });

                selectorColor.addEventListener("change", () => {
                    const color = selectorColor.value;
                    imagen.src = urlImagen(imagenesPorColor[color]);
                    imagen.alt = `${producto.nombre || "Producto"} - ${color}`;
                });
                tarjeta.append(selectorColor);
            }
        }

        return tarjeta;
    }

    function mostrarProductos(contenedor, productos) {
        contenedor.replaceChildren();
        if (productos.length === 0) {
            agregarTexto(contenedor, "p", "giftcraft-catalogo__vacio", "No hay productos disponibles.");
            return;
        }
        productos.forEach(producto => contenedor.append(crearTarjeta(producto)));
    }

    async function cargarCatalogo() {
        if (contenedores.length === 0) {
            console.error(`No se encontró el contenedor del catálogo: ${selector}`);
            return;
        }

        try {
            const respuesta = await fetch(`${apiBase}/api/productos`, {
                headers: { Accept: "application/json" }
            });
            if (!respuesta.ok) {
                throw new Error(`La API respondió ${respuesta.status}.`);
            }

            const productos = await respuesta.json();
            if (!Array.isArray(productos)) {
                throw new Error("La respuesta de productos no es una lista JSON.");
            }

            contenedores.forEach(contenedor => mostrarProductos(contenedor, productos));
        } catch (error) {
            contenedores.forEach(contenedor => {
                contenedor.replaceChildren();
                agregarTexto(contenedor, "p", "giftcraft-catalogo__error",
                    "No se pudo cargar el catálogo. Intenta de nuevo más tarde.");
            });
            console.error("Error al cargar el catálogo GiftCraft:", error);
        }
    }

    if (document.readyState === "loading") {
        document.addEventListener("DOMContentLoaded", cargarCatalogo, { once: true });
    } else {
        cargarCatalogo();
    }
})();