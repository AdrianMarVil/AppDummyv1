package edu.martinez1Adrian.appdummy.navegacion

import kotlinx.serialization.Serializable

// Rutas type-safe: cada destino es un tipo, así el compilador comprueba los argumentos
@Serializable
object Inicio

@Serializable
object Listado

@Serializable
data class Detalle(val id: String)

@Serializable
object Favoritos

@Serializable
object Permisos

@Serializable
data object NuevoLibro

@Serializable
object Estadisticas
