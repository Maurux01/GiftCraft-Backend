
/* Configuracion de HTTP Craft */
const HTTP_CRAFT_URL = "https://https-craft.onrender.com";

/* Codigos disponibles */
const CODIGOS_DISPONIBLES = new Set([
    400, 401, 403, 404, 405, 408,
    409, 410, 413, 418, 429, 451,
    500, 501, 502, 503, 504, 507
]);

/* Descripciones de errores HTTP */
const MENSAJES_HTTP = {
    400: "Bad Request - Peticion incorrecta",
    401: "Unauthorized - No autenticado",
    403: "Forbidden - Acceso denegado",
    404: "Not Found - Recurso no encontrado",
    405: "Method Not Allowed",
    408: "Request Timeout",
    409: "Conflict - Conflicto de informacion",
    410: "Gone",
    413: "Content Too Large",
    418: "I'm a teapot",
    429: "Too Many Requests",
    451: "Unavailable For Legal Reasons",
    500: "Internal Server Error",
    501: "Not Implemented",
    502: "Bad Gateway",
    503: "Service Unavailable",
    504: "Gateway Timeout",
    507: "Insufficient Storage"
};

/* Plugin personalizado para Swagger */
function HttpCraftPlugin() {

    return {

        wrapComponents: {

            liveResponse: (Original, system) => {

                const React = system.React;

                return function HttpCraftResponse(props) {

                    /* Obtener estado HTTP real */
                    const codigo = Number(
                        props.response?.get("status")
                    );

                    /* Conservar respuesta original */
                    const respuestaOriginal =
                        React.createElement(Original, props);

                    /* No modificar respuestas exitosas */
                    if (!CODIGOS_DISPONIBLES.has(codigo)) {
                        return respuestaOriginal;
                    }

                    /* Construir URL de la imagen */
                    const urlImagen =
                        `${HTTP_CRAFT_URL}/${codigo}.png`;

                    /* Crear contenedor personalizado */
                    const tarjetaError = React.createElement(
                        "div",
                        {
                            className: "http-craft-error",
                            key: codigo
                        },

                        React.createElement(
                            "span",
                            {
                                className: "http-craft-label"
                            },
                            "GIFTCRAFT API"
                        ),

                        React.createElement(
                            "h3",
                            {
                                className: "http-craft-title"
                            },
                            `Error HTTP ${codigo}`
                        ),

                        React.createElement(
                            "p",
                            {
                                className: "http-craft-description"
                            },
                            MENSAJES_HTTP[codigo] || "Error HTTP"
                        ),

                        React.createElement(
                            "img",
                            {
                                src: urlImagen,
                                alt: `Error HTTP ${codigo}`,
                                className: "http-craft-image",
                                referrerPolicy: "no-referrer",

                                onError: function (evento) {
                                    evento.currentTarget.style.display =
                                        "none";
                                }
                            }
                        ),

                        React.createElement(
                            "a",
                            {
                                href: urlImagen,
                                target: "_blank",
                                rel: "noopener noreferrer",
                                className: "http-craft-link"
                            },
                            "Ver imagen original"
                        ),

                        React.createElement(
                            "p",
                            {
                                className: "http-craft-footer"
                            },
                            "Powered by HTTPS-craft API"
                        )
                    );

                    /* Mostrar respuesta original e imagen */
                    return React.createElement(
                        "div",
                        null,
                        respuestaOriginal,
                        tarjetaError
                    );
                };
            }
        }
    };
}
