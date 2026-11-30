package com.mpazpro3.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        Rf05IntentosEntity::class,
        Rf05IntentosUtilizadosEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class Rf05Database : RoomDatabase() {

    abstract fun intentosDao(): Rf05IntentosDao

    companion object {

        @Volatile
        private var instancia: Rf05Database? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {

            override fun migrate(db: SupportSQLiteDatabase) {

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS rf05_intentos_utilizados (
                        estudianteId TEXT NOT NULL,
                        contenidoId TEXT NOT NULL,
                        intentosUtilizados INTEGER NOT NULL,
                        PRIMARY KEY(estudianteId, contenidoId)
                    )
                    """.trimIndent()
                )
            }
        }

        fun obtener(context: Context): Rf05Database =
            instancia ?: synchronized(this) {
                instancia ?: Room.databaseBuilder(
                    context.applicationContext,
                    Rf05Database::class.java,
                    "rf05_intentos.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { instancia = it }
            }
    }
}