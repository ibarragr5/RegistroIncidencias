package sv.edu.utec.etps1.registroincidencias.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(entities = [Incidencia::class], version = 2, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun incidenciaDao(): IncidenciaDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS Incidencia_new (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        concepto TEXT NOT NULL,
                        monto REAL NOT NULL,
                        categoria TEXT NOT NULL,
                        metodoPago TEXT NOT NULL,
                        diagnostico TEXT NOT NULL,
                        nota TEXT NOT NULL DEFAULT '',
                        fechaMillis INTEGER NOT NULL DEFAULT 0
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    INSERT INTO Incidencia_new (id, concepto, monto, categoria, metodoPago, diagnostico, nota, fechaMillis)
                    SELECT id, concepto, COALESCE(CAST(REPLACE(monto, ',', '.') AS REAL), 0.0), categoria, metodoPago, diagnostico, '', 0
                    FROM Incidencia
                    """.trimIndent()
                )
                db.execSQL("DROP TABLE Incidencia")
                db.execSQL("ALTER TABLE Incidencia_new RENAME TO Incidencia")
            }
        }

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "registro_incidencias_db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .setJournalMode(JournalMode.TRUNCATE)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
