package com.example.appdummy.navegacion

import kotlinx.serialization.Serializable

@Serializable
data object Inicio

@Serializable
data object Listado

@Serializable
data object Favoritos

@Serializable
data object Permisos

@Serializable
data class Detalle(val id: String)

@Serializable
data object Leidos

@Serializable
data object NuevoLibro
