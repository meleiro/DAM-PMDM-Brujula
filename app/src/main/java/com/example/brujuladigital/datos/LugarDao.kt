package com.example.brujuladigital.datos

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

// Room genera la implementación de esta interfaz.
@Dao
interface LugarDao {
    // Inserta un lugar y devuelve su identificador generado.
    // suspend permite invocar la operación desde una corrutina.
    @Insert
    suspend fun insertar(lugar: Lugar): Long

    // Recupera los lugares ordenados del más reciente al más antiguo.
    @Query("SELECT * FROM lugares ORDER BY fecha DESC")
    suspend fun obtenerTodos(): List<Lugar>

    // Busca por clave primaria; devuelve null si no existe.
    @Query("SELECT * FROM lugares WHERE id = :id")
    suspend fun buscarPorId(id: Long): Lugar?

    // TODO: implementar actualización, eliminación y búsqueda por nombre.
}
