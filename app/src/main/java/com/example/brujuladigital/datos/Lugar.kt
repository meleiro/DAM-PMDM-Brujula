package com.example.brujuladigital.datos

import androidx.room.Entity
import androidx.room.PrimaryKey

// Cada objeto Lugar representa una fila de la tabla lugares.
@Entity(tableName = "lugares")
data class Lugar(
    // SQLite genera un identificador único al insertar el registro.
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    // Nombre elegido por el usuario.
    val nombre: String,
    // Información adicional sobre el lugar.
    val descripcion: String,
    // Coordenadas geográficas en grados decimales.
    val latitud: Double,
    val longitud: Double,
    // Instante de creación en milisegundos desde el epoch Unix.
    val fecha: Long = System.currentTimeMillis()
)
