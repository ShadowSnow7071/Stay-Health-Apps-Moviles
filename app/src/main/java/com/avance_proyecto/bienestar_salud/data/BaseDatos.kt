package com.avance_proyecto.bienestar_salud.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Delete
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Update
import com.avance_proyecto.bienestar_salud.model.META_VASOS
import kotlinx.coroutines.flow.Flow

// TABLAS (entidades de Room)
@Entity(
    tableName = "usuarios",
    indices = [Index(value = ["nombreUsuario"], unique = true)]
)
data class Usuario(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nombreUsuario: String,
    val passwordHash: String
)

// Una fila por usuario y por día: check-in + agua + hábitos.
// Así se conserva el historial y se puede consultar por día.
@Entity(
    tableName = "registros_dia",
    primaryKeys = ["usuarioId", "fecha"],
    foreignKeys = [
        ForeignKey(
            entity = Usuario::class,
            parentColumns = ["id"],
            childColumns = ["usuarioId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("usuarioId")]
)
data class RegistroDia(
    val usuarioId: Long,
    val fecha: String,                    // formato yyyy-MM-dd
    val sueno: String? = null,            // nombre del enum Sueno
    val energia: String? = null,          // nombre del enum Energia
    val animo: String? = null,            // nombre del enum Animo
    val vasos: Int = 0,
    val pausaHecha: Boolean = false,
    val concentracionHecha: Boolean = false
) {
    fun checkinCompleto(): Boolean = sueno != null && energia != null && animo != null

    // La hidratación se completa sola al llegar a la meta de agua.
    fun hidratacionHecha(): Boolean = vasos >= META_VASOS
}

@Entity(
    tableName = "tareas",
    foreignKeys = [
        ForeignKey(
            entity = Usuario::class,
            parentColumns = ["id"],
            childColumns = ["usuarioId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("usuarioId")]
)
data class Tarea(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val usuarioId: Long,
    val nombre: String,
    val fecha: String,                    // yyyy-MM-dd
    val hora: String? = null,             // HH:mm (opcional)
    val esfuerzo: String,                 // nombre del enum Esfuerzo
    val hecha: Boolean = false,
    val fechaHecha: String? = null        // para contar tareas listas por semana
)

// CONSULTAS (DAO = objeto de acceso a datos)

@Dao
interface UsuarioDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertar(usuario: Usuario): Long

    @Query("SELECT * FROM usuarios WHERE nombreUsuario = :nombre COLLATE NOCASE LIMIT 1")
    suspend fun buscarPorNombre(nombre: String): Usuario?

    @Query("SELECT * FROM usuarios WHERE id = :id")
    suspend fun buscarPorId(id: Long): Usuario?

    @Query("DELETE FROM usuarios WHERE id = :id")
    suspend fun eliminar(id: Long)
}

@Dao
interface RegistroDao {
    @Query("SELECT * FROM registros_dia WHERE usuarioId = :usuarioId AND fecha = :fecha")
    fun observar(usuarioId: Long, fecha: String): Flow<RegistroDia?>

    @Query("SELECT * FROM registros_dia WHERE usuarioId = :usuarioId AND fecha BETWEEN :desde AND :hasta ORDER BY fecha")
    fun observarRango(usuarioId: Long, desde: String, hasta: String): Flow<List<RegistroDia>>

    @Query("SELECT * FROM registros_dia WHERE usuarioId = :usuarioId AND fecha = :fecha")
    suspend fun obtener(usuarioId: Long, fecha: String): RegistroDia?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardar(registro: RegistroDia)
}

@Dao
interface TareaDao {
    @Query("SELECT * FROM tareas WHERE usuarioId = :usuarioId ORDER BY fecha, hora")
    fun observar(usuarioId: Long): Flow<List<Tarea>>

    @Query("SELECT * FROM tareas WHERE id = :id AND usuarioId = :usuarioId")
    suspend fun obtener(id: Long, usuarioId: Long): Tarea?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardar(tarea: Tarea): Long

    @Update
    suspend fun actualizar(tarea: Tarea)

    @Delete
    suspend fun eliminar(tarea: Tarea)
}


// BASE DE DATOS

@Database(
    entities = [Usuario::class, RegistroDia::class, Tarea::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun usuarioDao(): UsuarioDao
    abstract fun registroDao(): RegistroDao
    abstract fun tareaDao(): TareaDao

    companion object {
        @Volatile
        private var instancia: AppDatabase? = null

        fun obtener(contexto: Context): AppDatabase {
            return instancia ?: synchronized(this) {
                instancia ?: Room.databaseBuilder(
                    contexto.applicationContext,
                    AppDatabase::class.java,
                    "stay_healthy.db"
                ).build().also { instancia = it }
            }
        }
    }
}

// PREFERENCIAS (sesión y recordatorios)

// Sesión ("mantener sesión iniciada" por 1 semana) y ajustes de recordatorios.
class Preferencias(contexto: Context) {
    private val sp = contexto.applicationContext
        .getSharedPreferences("stay_healthy_prefs", Context.MODE_PRIVATE)

    var sesionUsuarioId: Long
        get() = sp.getLong("sesion_usuario_id", -1L)
        set(valor) { sp.edit().putLong("sesion_usuario_id", valor).apply() }

    var sesionExpiracionMs: Long
        get() = sp.getLong("sesion_expiracion_ms", 0L)
        set(valor) { sp.edit().putLong("sesion_expiracion_ms", valor).apply() }

    val sesionActivaYValida: Boolean
        get() {
            val id = sesionUsuarioId
            val expiracion = sesionExpiracionMs
            return id > 0L && System.currentTimeMillis() < expiracion
        }

    fun guardarSesion(usuarioId: Long, diasValidez: Int = 7) {
        val expiracionMs = System.currentTimeMillis() + (diasValidez * 24 * 60 * 60 * 1000L)
        sp.edit()
            .putLong("sesion_usuario_id", usuarioId)
            .putLong("sesion_expiracion_ms", expiracionMs)
            .apply()
    }

    fun limpiarSesion() {
        sp.edit()
            .putLong("sesion_usuario_id", -1L)
            .putLong("sesion_expiracion_ms", 0L)
            .apply()
    }

    var recordarAgua: Boolean
        get() = sp.getBoolean("recordar_agua", false)
        set(valor) { sp.edit().putBoolean("recordar_agua", valor).apply() }

    var horasEntreAgua: Int
        get() = sp.getInt("horas_entre_agua", 2)
        set(valor) { sp.edit().putInt("horas_entre_agua", valor).apply() }

    var recordarPausas: Boolean
        get() = sp.getBoolean("recordar_pausas", false)
        set(valor) { sp.edit().putBoolean("recordar_pausas", valor).apply() }
}
