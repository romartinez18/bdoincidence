const API_BASE = "/api"
const HEALTH_URL = `${API_BASE}/actuator/health`
const INCIDENCIAS_URL = `${API_BASE}/incidencias`
const USUARIOS_URL = `${API_BASE}/usuarios`
const INTERVALO_HEALTH = 5000 // 5 segs

let healthTimer = null
let comprobandoHealth = false
let servidorDisponible = false

const estadoServicio = document.getElementById("estadoServicio")
const mensajeError = document.getElementById("mensajeError")
const bodyIncidencias = document.getElementById("bodyIncidencias")
const filtroEstado = document.getElementById("filtroEstado")

// Elementos del formulario
const formIncidencia = document.getElementById("formIncidencia");
const selectUsuario = document.getElementById("usuarioAsignadoId");
const mensajeFormulario = document.getElementById("mensajeFormulario");
const btnCrearIncidencia = document.getElementById("btnCrearIncidencia");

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

				// Cargar las incidencias y los usuarios
				await getIncidencias()
				await Promise.all([
									getIncidencias(),
									getUsuarios()
								  ])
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

// Consulta los usuarios disponibles del api para asignar incidencias
const getUsuarios = async () => {

    try {
        const response = await fetch(USUARIOS_URL)

			if (!response.ok) { throw new Error(`Error HTTP ${response.status}`) }

        const usuarios = await response.json()

			selectUsuario.replaceChildren()

        // La asignación es opcional
        const opcionVacia = document.createElement("option")
		
			opcionVacia.value = ""
			opcionVacia.textContent = "Sin asignar"
			selectUsuario.appendChild(opcionVacia)

			usuarios.forEach(usuario => {

				const opcion = document.createElement("option")

					opcion.value = usuario.id
					opcion.textContent = `${usuario.nombre} (${usuario.email})`
					selectUsuario.appendChild(opcion)
			})

    } catch (error) {
        mensajeFormulario.textContent = "No fue posible cargar los usuarios. Podrás crear incidencias sin asignar un usuario."
        console.error("Error al consultar usuarios:", error)
    }
}

// Envía una nueva incidencia al backend
async function crearIncidencia(event) {
    event.preventDefault()
    mensajeFormulario.textContent = ""
	
    const usuarioId = selectUsuario.value
    const incidencia = {
							titulo: document.getElementById("titulo").value.trim(),
							descripcion: document.getElementById("descripcion").value.trim(),
							prioridad: document.getElementById("prioridad").value,
							usuarioAsignadoId: usuarioId ? Number(usuarioId) : null
						}

		if (!incidencia.titulo) {
				mensajeFormulario.textContent = "El título es obligatorio."
			return
		}

    btnCrearIncidencia.disabled = true
    btnCrearIncidencia.textContent = "Creando..."

    try {
        const response = await fetch(INCIDENCIAS_URL, {
										method: "POST",
										headers: {
											"Content-Type": "application/json"
										},
										body: JSON.stringify(incidencia)
									})

        if (!response.ok) {
            let mensaje = `Error HTTP ${response.status}`

            try {
                const errorApi = await response.json()
				
					mensaje = errorApi.message || mensaje
            } catch { }
            throw new Error(mensaje)
        }

        const nuevaIncidencia = await response.json()

			mensajeFormulario.textContent = `Incidencia #${nuevaIncidencia.id} creada correctamente.`
			mensajeFormulario.style.color = "#287a40"
			// Limpiar formulario conservando la prioridad por defecto
			formIncidencia.reset()
			// Volver a consultar la tabla
			await getIncidencias()
    } catch (error) {
        mensajeFormulario.textContent = `No fue posible crear la incidencia: ${error.message}`
        mensajeFormulario.style.color = "#b42318"
        console.error("Error al crear incidencia:", error)
    } finally {
        btnCrearIncidencia.disabled = false
        btnCrearIncidencia.textContent = "Crear incidencia"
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
	
	formIncidencia.addEventListener("submit", crearIncidencia)
})