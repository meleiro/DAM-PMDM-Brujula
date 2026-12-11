
package com.example.brujuladigital

// Permite acceder a las constantes de los permisos de Android.
import android.Manifest

// Permite comprobar si un permiso está concedido.
import android.content.pm.PackageManager

// Permite recuperar y guardar el estado de una actividad.
import android.os.Bundle

// Componentes gráficos de la interfaz.
import android.widget.Button
import android.widget.TextView

// Permite solicitar permisos y recibir sus resultados.
import androidx.activity.result.contract.ActivityResultContracts

// Proporciona funciones compatibles con diferentes versiones de Android.
import androidx.core.content.ContextCompat

// Actividad que permite trabajar con fragmentos de AndroidX.
import androidx.fragment.app.FragmentActivity

// Clases relacionadas con los servicios de ubicación.
import com.google.android.gms.location.*

// Permite cancelar una solicitud de ubicación.
import com.google.android.gms.tasks.CancellationTokenSource

// Clase principal de MapLibre.
import org.maplibre.android.MapLibre

// Componente gráfico que muestra el mapa.
import org.maplibre.android.maps.MapView

// Objeto que permite controlar el mapa.
import org.maplibre.android.maps.MapLibreMap

// Permite configurar el estilo cartográfico.
import org.maplibre.android.maps.Style

// Permite recibir el evento de mapa preparado.
import org.maplibre.android.maps.OnMapReadyCallback

// Representa coordenadas geográficas.
import org.maplibre.android.geometry.LatLng

// Permite modificar la cámara del mapa.
import org.maplibre.android.camera.CameraUpdateFactory

// Permite configurar marcadores.
import org.maplibre.android.annotations.MarkerOptions

// Representa un marcador existente.
import org.maplibre.android.annotations.Marker


/**
 * Pantalla encargada de mostrar un mapa y obtener
 * la ubicación puntual del dispositivo.
 *
 * FragmentActivity:
 * Actividad de AndroidX que proporciona soporte para
 * fragmentos y otras funcionalidades de AndroidX.
 *
 * OnMapReadyCallback:
 * Interfaz de MapLibre que permite recibir una notificación
 * cuando el mapa está preparado para utilizarse.
 *
 * Utilizamos:
 *
 * - OpenStreetMap: datos geográficos.
 * - OpenFreeMap: proveedor de mapas vectoriales.
 * - MapLibre: representación gráfica del mapa.
 * - Google Play Services: obtención de la ubicación.
 *
 * No necesitamos una API Key ni un método de pago
 * para utilizar esta configuración cartográfica.
 */
class MapaActivity : FragmentActivity(), OnMapReadyCallback {


    // =====================================================
    // 1. DECLARACIÓN DE PROPIEDADES
    // =====================================================

    // Componente gráfico donde mostraremos las coordenadas,
    // la precisión y los mensajes relacionados con la ubicación.
    //
    // lateinit permite inicializarlo posteriormente en onCreate().
    private lateinit var txtUbicacion: TextView


    // Botón que permite solicitar una nueva ubicación.
    private lateinit var btnActualizarUbicacion: Button


    // Cliente de Google Play Services encargado de solicitar
    // la ubicación del dispositivo.
    //
    // Puede utilizar diferentes fuentes de información:
    // GPS, redes Wi-Fi y redes móviles.
    private lateinit var cliente: FusedLocationProviderClient


    // Componente gráfico del mapa definido en el archivo XML.
    //
    // MapView representa la parte visual del mapa.
    private lateinit var mapView: MapView


    // Objeto que permite controlar el mapa.
    //
    // A través de él podemos:
    // - Mover la cámara.
    // - Cambiar el zoom.
    // - Añadir y eliminar marcadores.
    // - Configurar el estilo cartográfico.
    //
    // Inicialmente es null porque el mapa todavía no está preparado.
    private var mapa: MapLibreMap? = null


    // Variable booleana que indica si el estilo cartográfico
    // ha terminado de cargarse.
    //
    // false: todavía no podemos representar nuestra ubicación.
    // true: el estilo está preparado.
    private var estiloCargado = false


    // Almacena el marcador que representa nuestra ubicación.
    //
    // Guardamos su referencia para poder eliminarlo cuando
    // solicitemos una nueva ubicación.
    private var marcador: Marker? = null


    // Almacena las últimas coordenadas obtenidas del dispositivo.
    //
    // LatLng permite representar un punto geográfico.
    // Para nuestro proyecto utilizaremos:
    // - Latitud.
    // - Longitud.
    //
    // Inicialmente es null porque todavía no tenemos ubicación.
    private var ultimaUbicacion: LatLng? = null


    // Objeto que permitirá cancelar una solicitud de ubicación.
    //
    // Será útil para evitar solicitudes simultáneas o cancelar
    // una búsqueda cuando abandonemos la actividad.
    private var cancelacion: CancellationTokenSource? = null



    // =====================================================
    // 2. SOLICITUD DE PERMISOS
    // =====================================================

    /*
     * Android necesita autorización del usuario para acceder
     * a la ubicación del dispositivo.
     *
     * registerForActivityResult() permite registrar una operación
     * y recibir posteriormente su resultado.
     *
     * RequestMultiplePermissions() permite solicitar varios
     * permisos en una misma operación.
     *
     * El resultado se recibe de forma asíncrona, es decir,
     * cuando el usuario responde al diálogo de permisos.
     */
    private val solicitarPermisos = registerForActivityResult(

        ActivityResultContracts.RequestMultiplePermissions()

    ) { permisos ->

        /*
         * La variable permisos contiene un mapa:
         *
         * Clave: nombre del permiso.
         * Valor: true si se ha concedido o false si se ha denegado.
         *
         * ACCESS_FINE_LOCATION:
         * Permite acceder a una ubicación precisa.
         *
         * ACCESS_COARSE_LOCATION:
         * Permite acceder a una ubicación aproximada.
         *
         * El operador || representa un OR lógico.
         * Es suficiente con que uno de los permisos sea true.
         */

        if (
            permisos[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            permisos[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        ) {

            // Si tenemos autorización, solicitamos la ubicación.
            obtenerUbicacion()

        } else {

            // Si no tenemos autorización, informamos al usuario.
            txtUbicacion.text =
                "Permiso denegado. Puedes volver a solicitarlo o revisar Ajustes."
        }
    }



    // =====================================================
    // 3. INICIALIZACIÓN DE LA ACTIVIDAD
    // =====================================================

    /*
     * onCreate() forma parte del ciclo de vida de Android.
     *
     * Se ejecuta cuando se crea una instancia de la actividad.
     *
     * En este método cargamos la interfaz gráfica,
     * localizamos sus componentes e inicializamos los servicios
     * que necesitaremos posteriormente.
     */
    override fun onCreate(savedInstanceState: Bundle?) {

        // Ejecutamos el método onCreate() de la clase padre.
        super.onCreate(savedInstanceState)


        // Inicializamos la biblioteca MapLibre.
        //
        // Debemos hacerlo antes de cargar el XML porque
        // nuestro layout contiene un componente MapView.
        MapLibre.getInstance(this)


        // Asociamos esta actividad con su archivo de diseño XML.
        // El archivo se encuentra en res/layout/activity_mapa.xml.
        setContentView(R.layout.activity_mapa)


        // Buscamos el TextView mediante su identificador.
        // Guardamos su referencia para poder modificar su texto.
        txtUbicacion = findViewById(R.id.txtUbicacion)


        // Localizamos el botón de actualización de ubicación.
        btnActualizarUbicacion =
            findViewById(R.id.btnActualizarUbicacion)


        /*
         * Inicializamos el cliente de ubicación.
         *
         * LocationServices proporciona acceso a los servicios
         * de posicionamiento de Google Play Services.
         *
         * getFusedLocationProviderClient() devuelve un objeto
         * que permite realizar solicitudes de ubicación.
         *
         * Esta instrucción no obtiene todavía las coordenadas.
         * Únicamente prepara el cliente.
         */
        cliente =
            LocationServices.getFusedLocationProviderClient(this)


        // Localizamos el componente gráfico del mapa.
        mapView = findViewById(R.id.mapView)


        // Inicializamos los recursos internos del mapa.
        //
        // savedInstanceState permite recuperar el estado
        // anterior del componente, si existe.
        mapView.onCreate(savedInstanceState)


        // Solicitamos que MapLibre nos avise cuando el mapa
        // esté preparado.
        //
        // this indica que esta actividad recibirá el resultado
        // mediante el método onMapReady().
        mapView.getMapAsync(this)


        // Programamos el evento de pulsación del botón.
        btnActualizarUbicacion.setOnClickListener {

            // Comprobamos los permisos antes de solicitar
            // una nueva ubicación.
            comprobarPermisos()
        }


        // Comprobamos los permisos al abrir la actividad.
        //
        // Si ya tenemos autorización, obtenemos la ubicación.
        // Si no la tenemos, mostramos el diálogo de permisos.
        comprobarPermisos()
    }



    // =====================================================
    // 4. CARGA DEL MAPA
    // =====================================================

    /*
     * Este método pertenece a la interfaz OnMapReadyCallback.
     *
     * MapLibre lo ejecuta automáticamente cuando el objeto
     * que permite controlar el mapa está disponible.
     *
     * mapaRecibido es el objeto MapLibreMap que nos proporciona
     * la biblioteca.
     */
    override fun onMapReady(mapaRecibido: MapLibreMap) {

        // Guardamos la referencia al mapa en nuestra propiedad.
        mapa = mapaRecibido


        // El objeto mapa está preparado, pero todavía
        // no hemos cargado el estilo cartográfico.
        estiloCargado = false


        // URL del estilo Liberty proporcionado por OpenFreeMap.
        //
        // Esta dirección contiene la configuración necesaria
        // para representar mapas basados en OpenStreetMap.
        val urlEstilo =
            "https://tiles.openfreemap.org/styles/liberty"


        // Solicitamos la carga del estilo cartográfico.
        //
        // Style.Builder() permite construir la configuración.
        // fromUri() indica desde qué dirección se obtiene.
        mapaRecibido.setStyle(

            Style.Builder().fromUri(urlEstilo)

        ) {

            // Este bloque se ejecuta cuando el estilo
            // cartográfico está preparado.
            estiloCargado = true


            // Si todavía no tenemos la ubicación del dispositivo,
            // mostramos provisionalmente unas coordenadas fijas.
            if (ultimaUbicacion == null) {

                // Conservamos las coordenadas de tu código original.
                val posicionInicial = LatLng(
                    39.8379,
                    -5.6742
                )


                // Movemos la cámara a la posición inicial.
                //
                // El valor 13.0 representa el nivel de zoom.
                mapaRecibido.moveCamera(

                    CameraUpdateFactory.newLatLngZoom(
                        posicionInicial,
                        13.0
                    )
                )
            }


            // Si ya hemos obtenido las coordenadas del dispositivo,
            // podemos representar su ubicación en el mapa.
            mostrarUbicacionEnMapa()
        }
    }



    // =====================================================
    // 5. COMPROBAR UN PERMISO
    // =====================================================

    /*
     * Esta función recibe el nombre de un permiso.
     *
     * Devuelve:
     *
     * true: si el permiso está concedido.
     * false: si el permiso no está concedido.
     *
     * De esta forma podemos reutilizar la misma función
     * para comprobar diferentes permisos.
     */
    private fun tienePermiso(permiso: String): Boolean {

        return ContextCompat.checkSelfPermission(
            this,
            permiso
        ) == PackageManager.PERMISSION_GRANTED
    }



    // =====================================================
    // 6. COMPROBAR LOS PERMISOS DE UBICACIÓN
    // =====================================================

    private fun comprobarPermisos() {

        // Comprobamos si tenemos permiso de ubicación precisa.
        val precisa = tienePermiso(
            Manifest.permission.ACCESS_FINE_LOCATION
        )


        // Comprobamos si tenemos permiso de ubicación aproximada.
        val aproximada = tienePermiso(
            Manifest.permission.ACCESS_COARSE_LOCATION
        )


        // Es suficiente con tener uno de los dos permisos.
        if (precisa || aproximada) {

            // Ya tenemos autorización para obtener la ubicación.
            obtenerUbicacion()

        } else {

            // Todavía no tenemos autorización.
            //
            // launch() inicia la operación que registramos
            // anteriormente mediante registerForActivityResult().
            solicitarPermisos.launch(

                // Creamos un array con los permisos solicitados.
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }



    // =====================================================
    // 7. OBTENER LA UBICACIÓN DEL DISPOSITIVO
    // =====================================================

    private fun obtenerUbicacion() {

        // Volvemos a comprobar los permisos como medida de seguridad.
        val precisa = tienePermiso(
            Manifest.permission.ACCESS_FINE_LOCATION
        )

        val aproximada = tienePermiso(
            Manifest.permission.ACCESS_COARSE_LOCATION
        )


        // Si no tenemos ninguno de los dos permisos,
        // terminamos inmediatamente la función.
        //
        // ! representa una negación lógica.
        if (!precisa && !aproximada) {

            return
        }


        // Cancelamos una posible solicitud anterior.
        //
        // El operador ?. ejecuta cancel() únicamente
        // si la propiedad cancelacion no es null.
        cancelacion?.cancel()


        // Creamos un nuevo objeto que permitirá cancelar
        // la solicitud de ubicación que vamos a realizar.
        val token = CancellationTokenSource()


        // Guardamos la referencia a la solicitud actual.
        cancelacion = token


        // Informamos al usuario de que estamos buscando
        // la ubicación del dispositivo.
        txtUbicacion.text = "Buscando ubicación..."



        // -------------------------------------------------
        // 7.1. CONFIGURACIÓN DE LA SOLICITUD
        // -------------------------------------------------

        /*
         * CurrentLocationRequest.Builder() permite configurar
         * las características de nuestra solicitud.
         *
         * Todavía no estamos obteniendo las coordenadas.
         * Estamos indicando cómo queremos obtenerlas.
         */
        val solicitud = CurrentLocationRequest.Builder()

            // Establecemos la prioridad de la solicitud.
            .setPriority(

                if (precisa) {

                    // Solicitamos una ubicación de alta precisión.
                    Priority.PRIORITY_HIGH_ACCURACY

                } else {

                    // Buscamos un equilibrio entre precisión
                    // y consumo de batería.
                    Priority.PRIORITY_BALANCED_POWER_ACCURACY
                }
            )

            // No queremos utilizar una ubicación antigua
            // almacenada previamente en la caché.
            .setMaxUpdateAgeMillis(0)

            // Limitamos la duración de la búsqueda a 20 segundos.
            // El valor está expresado en milisegundos.
            .setDurationMillis(20000)

            // Construimos el objeto definitivo de la solicitud.
            .build()



        // -------------------------------------------------
        // 7.2. EJECUCIÓN DE LA SOLICITUD
        // -------------------------------------------------

        try {

            /*
             * getCurrentLocation() solicita una ubicación puntual.
             *
             * Recibe dos parámetros:
             *
             * solicitud: configuración de la búsqueda.
             * token.token: mecanismo para cancelar la operación.
             *
             * Es una operación asíncrona.
             */
            cliente.getCurrentLocation(
                solicitud,
                token.token
            )


                // -----------------------------------------
                // RESULTADO CORRECTO DE LA SOLICITUD
                // -----------------------------------------

                .addOnSuccessListener(this) { ubicacion ->

                    // Comprobamos que el resultado pertenece
                    // a la solicitud que está actualmente activa.
                    //
                    // !== compara si dos referencias apuntan
                    // a objetos diferentes.
                    if (cancelacion !== token) {

                        return@addOnSuccessListener
                    }


                    // Una solicitud puede finalizar correctamente
                    // sin haber conseguido obtener una ubicación.
                    //
                    // Por eso comprobamos que no sea null.
                    if (ubicacion != null) {


                        // Obtenemos la latitud del dispositivo.
                        val latitud = ubicacion.latitude


                        // Obtenemos la longitud del dispositivo.
                        val longitud = ubicacion.longitude


                        // Obtenemos la precisión estimada en metros.
                        val precision = ubicacion.accuracy


                        // Mostramos los datos en el TextView.
                        //
                        // $ permite introducir el valor de una
                        // variable dentro de una cadena.
                        //
                        // \n introduce un salto de línea.
                        txtUbicacion.text =
                            "Latitud: $latitud\n" +
                                    "Longitud: $longitud\n" +
                                    "Precisión: ${precision.toInt()} m"


                        // Transformamos las coordenadas obtenidas
                        // en un objeto LatLng de MapLibre.
                        ultimaUbicacion = LatLng(
                            latitud,
                            longitud
                        )


                        // Representamos las coordenadas en el mapa.
                        mostrarUbicacionEnMapa()

                    } else {

                        // No se ha conseguido obtener una ubicación.
                        txtUbicacion.text =
                            "Ubicación no disponible. " +
                                    "Activa la ubicación y vuelve a intentarlo."
                    }
                }


                // -----------------------------------------
                // ERROR DURANTE LA SOLICITUD
                // -----------------------------------------

                .addOnFailureListener(this) { error ->

                    // Comprobamos que el error corresponde
                    // a la solicitud actual.
                    if (cancelacion === token) {

                        // Mostramos el mensaje de la excepción.
                        txtUbicacion.text =
                            "Error: ${error.message}"
                    }
                }


        } catch (error: SecurityException) {

            // Controlamos posibles errores relacionados
            // con los permisos de ubicación.
            txtUbicacion.text =
                "No hay permiso de ubicación."
        }
    }



    // =====================================================
    // 8. MOSTRAR LA UBICACIÓN EN EL MAPA
    // =====================================================

    /*
     * Esta función se encarga de:
     *
     * 1. Comprobar que tenemos un mapa.
     * 2. Comprobar que el estilo está preparado.
     * 3. Comprobar que tenemos coordenadas.
     * 4. Eliminar el marcador anterior.
     * 5. Crear un nuevo marcador.
     * 6. Centrar la cámara en nuestra ubicación.
     */
    private fun mostrarUbicacionEnMapa() {

        // El operador Elvis ?: permite finalizar la función
        // si la propiedad mapa contiene null.
        val mapaActual = mapa ?: return


        // Si el estilo cartográfico todavía no está preparado,
        // terminamos la función.
        if (!estiloCargado) {

            return
        }


        // Si todavía no tenemos coordenadas, terminamos.
        val posicion = ultimaUbicacion ?: return



        // -------------------------------------------------
        // 8.1. ELIMINAR EL MARCADOR ANTERIOR
        // -------------------------------------------------

        // let ejecuta su bloque únicamente si marcador
        // contiene un objeto distinto de null.
        marcador?.let {

            // it representa el marcador existente.
            mapaActual.removeMarker(it)
        }



        // -------------------------------------------------
        // 8.2. CREAR UN NUEVO MARCADOR
        // -------------------------------------------------

        // MarkerOptions permite configurar las características
        // del marcador que vamos a representar.
        marcador = mapaActual.addMarker(

            MarkerOptions()

                // Indicamos las coordenadas del marcador.
                .position(posicion)

                // Establecemos el título del marcador.
                .title("Mi ubicación")
        )



        // -------------------------------------------------
        // 8.3. DESPLAZAR LA CÁMARA
        // -------------------------------------------------

        // animateCamera() permite desplazar la cámara
        // utilizando una animación.
        mapaActual.animateCamera(

            CameraUpdateFactory.newLatLngZoom(

                // Coordenadas a las que queremos desplazarnos.
                posicion,

                // Nivel de zoom.
                // 16.0 permite visualizar el entorno cercano.
                16.0
            )
        )
    }



    // =====================================================
    // 9. CICLO DE VIDA DEL MAPA
    // =====================================================

    /*
     * MapView necesita recibir los eventos del ciclo de vida
     * de la actividad para gestionar correctamente sus recursos.
     *
     * Es una idea similar a la gestión de los sensores
     * que realizamos en MainActivity.
     */


    // Se ejecuta cuando la actividad comienza a ser visible.
    override fun onStart() {

        super.onStart()

        // Iniciamos los recursos del mapa.
        mapView.onStart()
    }


    // Se ejecuta cuando la actividad pasa a primer plano.
    override fun onResume() {

        super.onResume()

        // Reanudamos el funcionamiento del mapa.
        mapView.onResume()
    }


    // Se ejecuta cuando la actividad pierde el primer plano.
    override fun onPause() {

        // Pausamos el funcionamiento del mapa.
        mapView.onPause()

        super.onPause()
    }


    // Se ejecuta cuando la actividad deja de ser visible.
    override fun onStop() {

        // Cancelamos una posible solicitud de ubicación pendiente.
        cancelacion?.cancel()


        // Eliminamos la referencia a la solicitud cancelada.
        cancelacion = null


        // Detenemos los recursos del mapa.
        mapView.onStop()

        super.onStop()
    }


    // Se ejecuta cuando Android necesita liberar memoria.
    override fun onLowMemory() {

        super.onLowMemory()

        // Informamos al mapa de la situación.
        mapView.onLowMemory()
    }


    // Permite guardar el estado de la actividad.
    override fun onSaveInstanceState(outState: Bundle) {

        super.onSaveInstanceState(outState)

        // Guardamos también el estado del mapa.
        mapView.onSaveInstanceState(outState)
    }


    // Se ejecuta cuando la actividad se destruye.
    override fun onDestroy() {

        // Liberamos los recursos utilizados por MapView.
        mapView.onDestroy()

        super.onDestroy()
    }
}
