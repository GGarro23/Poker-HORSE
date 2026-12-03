package cr.ac.tec.pokerhorse.network

import cr.ac.tec.pokerhorse.application.*
import cr.ac.tec.pokerhorse.core.domain.*
import cr.ac.tec.pokerhorse.core.engine.*
import org.json.JSONArray
import org.json.JSONObject

internal object ProtocoloLAN {
    const val VERSION = 3

    fun perfiles(j: JSONObject): PerfilesMesa = j.getJSONArray("perfiles").lista { p ->
        JugadorId(p.getInt("id")) to PerfilJugador(
            Personaje.valueOf(p.getString("personaje")), p.getBoolean("bot"))
    }.toMap()

    fun objeto(vararg pares: Pair<String, Any?>) = JSONObject().apply {
        pares.forEach { (k,v) -> put(k, v ?: JSONObject.NULL) }
    }
    private fun <T> arreglo(xs: Iterable<T>, f: (T) -> Any) =
        JSONArray().apply { xs.forEach { put(f(it)) } }
    private fun <T> JSONArray.lista(f: (JSONObject) -> T) =
        (0 until length()).map { f(getJSONObject(it)) }
    fun accion(a: Accion): JSONObject = when (a) {
        Accion.Fold -> objeto("tipo" to "FOLD")
        Accion.Check -> objeto("tipo" to "CHECK")
        Accion.Call -> objeto("tipo" to "CALL")
        Accion.AllIn -> objeto("tipo" to "ALL_IN")
        is Accion.Bet -> objeto("tipo" to "BET", "monto" to a.cantidad)
        is Accion.Raise -> objeto("tipo" to "RAISE", "monto" to a.hasta)
    }
    fun accion(j: JSONObject): Accion = when (j.getString("tipo")) {
        "FOLD" -> Accion.Fold
        "CHECK" -> Accion.Check
        "CALL" -> Accion.Call
        "ALL_IN" -> Accion.AllIn
        "BET" -> Accion.Bet(j.getLong("monto"))
        "RAISE" -> Accion.Raise(j.getLong("monto"))
        else -> error("Acción desconocida")
    }
    private fun carta(c: Carta) = objeto("palo" to c.palo.name, "rango" to c.rango.name)
    private fun carta(j: JSONObject) = Carta(Palo.valueOf(j.getString("palo")), Rango.valueOf(j.getString("rango")))
    fun vista(v: VistaVersionada, perfiles: PerfilesMesa = emptyMap()): JSONObject = with(v.vista) {
        objeto("tipo" to "ESTADO", "revision" to v.revision, "id" to jugadorId.identificador,
            "perfiles" to arreglo(perfiles.entries) { (id, perfil) ->
                objeto("id" to id.identificador, "personaje" to perfil.personaje.name, "bot" to perfil.bot)
            }, "variante" to variante.name, "calle" to calle.name, "boton" to boton.posicion,
            "turno" to turno?.identificador, "pozo" to pozo,
            "participantes" to arreglo(participantes) { p ->
                objeto("id" to p.id.identificador, "nombre" to p.nombre, "asiento" to p.asiento.posicion,
                    "fichas" to p.fichas, "aporteCalle" to p.aporteCalle, "aporteTotal" to p.aporteTotal,
                    "estado" to p.estado?.name, "visibles" to arreglo(p.cartasVisibles, ::carta),
                    "ocultas" to p.cantidadCartasOcultas)
            }, "propias" to arreglo(propias, ::carta), "comunitarias" to arreglo(comunitarias, ::carta),
            "acciones" to arreglo(accionesLegales, ::accion), "finalizada" to finalizada,
            "showdown" to showdown, "partidaFinalizada" to partidaFinalizada,
            "premios" to arreglo(premios) {
                objeto("id" to it.jugadorId.identificador, "cantidad" to it.cantidad, "tipo" to it.tipo.name)
            },
            "manos" to manosCompletadas, "montos" to arreglo(montosAcciones.entries) {
                objeto("accion" to accion(it.key), "monto" to it.value)
            })
    }
    fun vista(j: JSONObject): VistaVersionada = VistaVersionada(j.getLong("revision"), VistaJugador(
        jugadorId = JugadorId(j.getInt("id")), variante = Variante.valueOf(j.getString("variante")),
        calle = Calle.valueOf(j.getString("calle")), boton = Asiento(j.getInt("boton")),
        turno = if (j.isNull("turno")) null else JugadorId(j.getInt("turno")), pozo = j.getLong("pozo"),
        participantes = j.getJSONArray("participantes").lista { p ->
            VistaParticipante(JugadorId(p.getInt("id")), p.getString("nombre"), Asiento(p.getInt("asiento")),
                p.getLong("fichas"), p.getLong("aporteCalle"), p.getLong("aporteTotal"),
                if (p.isNull("estado")) null else EstadoJugador.valueOf(p.getString("estado")),
                p.getJSONArray("visibles").lista(::carta), p.getInt("ocultas"))
        }, propias = j.getJSONArray("propias").lista(::carta),
        comunitarias = j.getJSONArray("comunitarias").lista(::carta),
        accionesLegales = j.getJSONArray("acciones").lista(::accion), finalizada = j.getBoolean("finalizada"),
        premios = j.getJSONArray("premios").lista {
            PremioBote(JugadorId(it.getInt("id")), it.getLong("cantidad"), TipoPremio.valueOf(it.getString("tipo")))
        },
        manosCompletadas = j.getLong("manos"),
        montosAcciones = j.getJSONArray("montos").lista { accion(it.getJSONObject("accion")) to it.getLong("monto") }.toMap(),
        showdown = j.getBoolean("showdown"),
        partidaFinalizada = j.getBoolean("partidaFinalizada")
    ))
    fun respuesta(id: Long, r: RespuestaComando) = when (r) {
        is RespuestaComando.Aceptado -> objeto("tipo" to "RESPUESTA", "id" to id, "resultado" to "OK", "revision" to r.revision)
        is RespuestaComando.Rechazado -> objeto("tipo" to "RESPUESTA", "id" to id, "resultado" to r.error.name)
        RespuestaComando.RevisionObsoleta -> objeto("tipo" to "RESPUESTA", "id" to id, "resultado" to "OBSOLETA")
    }
    fun respuesta(j: JSONObject): RespuestaComando = when (val r = j.getString("resultado")) {
        "OK" -> RespuestaComando.Aceptado(j.getLong("revision"))
        "OBSOLETA" -> RespuestaComando.RevisionObsoleta
        else -> RespuestaComando.Rechazado(ErrorDominio.valueOf(r))
    }
}
