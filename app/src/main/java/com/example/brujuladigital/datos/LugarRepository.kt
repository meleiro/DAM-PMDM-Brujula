package com.example.brujuladigital.datos

/**
 * Repositorio encargado de centralizar las operaciones
 * de acceso a los lugares almacenados en la base de datos.
 *
 * Actúa como intermediario entre las actividades de Android
 * y el DAO, separando la interfaz gráfica del acceso a datos.
 */
class LugarRepository(

    // Recibimos el DAO mediante el constructor.
    // Este objeto nos permite realizar operaciones sobre
    // la tabla lugares de la base de datos SQLite.
    private val lugarDao: LugarDao

) {

    /**
     * Inserta un nuevo lugar en la base de datos.
     *
     * @param lugar Objeto Lugar que queremos almacenar.
     * @return Identificador generado automáticamente por SQLite.
     *
     * La palabra reservada suspend permite ejecutar esta
     * función desde una corrutina o desde otra función suspendida.
     */
    suspend fun insertar(lugar: Lugar): Long {

        // Delegamos la operación de inserción en el DAO.
        // Room se encarga de ejecutar la sentencia INSERT.
        return lugarDao.insertar(lugar)
    }

    /**
     * Busca un lugar almacenado mediante su identificador.
     *
     * @param id Identificador único del lugar que queremos recuperar.
     * @return Objeto Lugar si existe o null si no se encuentra.
     */
    suspend fun buscarPorId(id: Long): Lugar? {

        // Enviamos el identificador al DAO para que realice
        // una consulta SELECT con una condición WHERE.
        return lugarDao.buscarPorId(id)
    }

    /**
     * Recupera todos los lugares almacenados en la base de datos.
     *
     * @return Lista de objetos Lugar ordenados según
     * la consulta definida en el DAO.
     *
     * Si no existen registros, devuelve una lista vacía.
     */
    suspend fun obtenerTodos(): List<Lugar> {

        // Delegamos la consulta en el DAO.
        // Room transforma los registros de SQLite
        // en una lista de objetos de la clase Lugar.
        return lugarDao.obtenerTodos()
    }
}