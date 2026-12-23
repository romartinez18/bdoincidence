const API_BASE = "/api"
const HEALTH_URL = `${API_BASE}/actuator/health`
const INCIDENCIAS_URL = `${API_BASE}/incidencias`
const INTERVALO_HEALTH = 5000 // 5 segs

let healthTimer = null
let comprobandoHealth = false
let servidorDisponible = false

const estadoServicio = document.getElementById("estadoServicio")
const mensajeError = document.getElementById("mensajeError")
const bodyIncidencias = document.getElementById("bodyIncidencias")
const filtroEstado = document.getElementById("filtroEstado")

// Comprueba si el backend esta disponible
const checkHealth = async () => {
    // Evita que se solapen varias peticiones
    if (comprobandoHealth) { return; }

    comprobandoHealth = true

    try {
        const response = await fetch(HEALTH_URL)

			if (!response.ok) { throw new Error("Servidor todavía no disponible"); }

        const health = await response.json()

			if (health.status === "UP") {
				servidorDisponible = true
				// El servidor esta disponible
				clearInterval(healthTimer)
				healthTimer = null
				
				estadoServicio.textContent = ""
				mensajeError.textContent = ""

				// Cargar las incidencias
				await getIncidencias()
			} else {
				estadoServicio.textContent = "Esperando disponibilidad del servidor..."
			}
    } catch (error) {
        estadoServicio.textContent = "Conectando con el servidor..."
        console.err("Health check:", error.message)
    } finally {
        comprobandoHealth = false
    }
}

// Consulta las incidencias al api
const getIncidencias = async () => {

	mensajeError.textContent = ""
    bodyIncidencias.innerHTML = '<tr><td colspan="6">Cargando incidencias...</td></tr>'
		
    try {
		const estado = filtroEstado.value
		// Construir URL con el filtro opcional
        const url = estado? `${INCIDENCIAS_URL}?estado=${encodeURIComponent(estado)}`: INCIDENCIAS_URL
        const response = await fetch(url)

			if (!response.ok) { throw new Error(`Error HTTP: ${response.status}`) }

        const incidencias = await response.json()

			renderIncidencias(incidencias)
    } catch (error) {
		bodyIncidencias.replaceChildren()
        mensajeError.textContent = `No fue posible cargar las incidencias: ${error.message}`
        console.error(error)
    }
}

// Construye las filas de la tabla
const renderIncidencias = (incidencias) => {
    bodyIncidencias.replaceChildren()

		if (!incidencias || incidencias.length === 0) {
			const fila = document.createElement("tr")
			const celda = document.createElement("td")

				celda.colSpan = 6
				celda.textContent = "No hay incidencias registradas."
				fila.appendChild(celda)
				bodyIncidencias.appendChild(fila)

			return;
		}

    incidencias.forEach((incidencia) => {

        const fila = document.createElement("tr")

			agregarCelda(fila, incidencia.id)
			agregarCelda(fila, incidencia.titulo)
			agregarCelda(fila, incidencia.descripcion || "")
			agregarCelda(fila, incidencia.prioridad)
			agregarCelda(fila, incidencia.estado)

        const nombreUsuario = incidencia.usuarioAsignado?.nombre || "N/A"

			agregarCelda(fila, nombreUsuario)
			bodyIncidencias.appendChild(fila)
    })
}


// Agrega una celda de forma segura
const agregarCelda = (fila, valor) => {
    const celda = document.createElement("td")

		// Con textContent se envia el contenido como texto
		celda.textContent = valor ?? ""
		fila.appendChild(celda)
}

// Cargar script al cargar completamente la página
document.addEventListener("DOMContentLoaded", () => {
    // Primer check para verificar si los servicios están activos (se puede mejorar con el patrón retry)
    checkHealth()

    // Reintentar cada 5 segundos hasta que el backend este disponible
    healthTimer = setInterval(checkHealth, INTERVALO_HEALTH)
	
	// Aplicar filtro sin recargar la página
    filtroEstado.addEventListener("change", () => {
        if (servidorDisponible) {
            getIncidencias()
        }
    })
})