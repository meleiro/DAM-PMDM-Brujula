// TODO: Definir RoomDatabase, registrar Lugar, indicar versión y crear una instancia singleton con el contexto de aplicación.
package com.example.brujuladigital.datos

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [Lugar::class],
    version = 1,
    exportSchema = false
)

abstract class AppDatabase : RoomDatabase(){
    abstract fun LugarDao(): LugarDao

    companion object {

        @Volatile
        private var INSTANCIA: AppDatabase? = null
    }

    fun  obtenerBaseDatos(context: Context): AppDatabase {
        return INSTANCIA ?: synchronized(this){
            INSTANCIA ?: Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "brujula.db"
            ).build().also {
                INSTANCIA = it
            }
        }


    }
}

