package com.example.aplicationcompanyapp.component.data

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.util.Log
import com.example.aplicationcompanyapp.computer.data.ComputerDatabaseHelper

class ComponentDatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "companyapp.db"
        private const val DATABASE_VERSION = 10  // ACTUALIZADO: Misma versión que las demás
        private const val TABLE_NAME = "components"
        private const val COLUMN_ID = "id"
        private const val COLUMN_TYPE = "type"
        private const val COLUMN_MANUFACTURER = "manufacturer"
        private const val COLUMN_CAPACITY = "capacity"
        private const val COLUMN_PRICE = "price"
        private const val COLUMN_COMPUTER_ID = "computer_id"
    }

    override fun onCreate(db: SQLiteDatabase) {
        Log.d("Database", "Creando tabla components...")
        val createTable = """
                CREATE TABLE IF NOT EXISTS $TABLE_NAME (
                    $COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                    $COLUMN_TYPE TEXT NOT NULL,
                    $COLUMN_MANUFACTURER TEXT NOT NULL,
                    $COLUMN_CAPACITY INTEGER NOT NULL,
                    $COLUMN_PRICE INTEGER NOT NULL,
                    $COLUMN_COMPUTER_ID INTEGER NOT NULL
                )
            """.trimIndent()
        db.execSQL(createTable)

        // Insertar componentes de ejemplo
        insertSampleComponents(db)
        Log.d("Database", "Tabla components creada exitosamente")
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        // Solo recrear si es necesario
        Log.d("Database", "INICIO CREACION TABLA COMPONENTS $newVersion")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_NAME")
        this.onCreate(db)
        Log.d("Database", "Tabla components actualizada a versión $newVersion")
    }

    private fun insertSampleComponents(db: SQLiteDatabase) {
        try {
            val components = listOf(
                ComponentDTO(0, "RAM", "SAMSUNG", 8, 250000, 1001),
                ComponentDTO(0, "DISCO_DURO", "SEAGATE", 512, 350000, 1001),
                ComponentDTO(0, "TARJETA_VIDEO", "NVIDIA", 8, 1200000, 1002),
                ComponentDTO(0, "RAM", "KINGSTON", 16, 450000, 1002)
            )

            components.forEach { component ->
                val result = addComponent(component, db)
                if (result != -1L) {
                    Log.d("Database", "Componente de ejemplo insertado para computador: ${component.computerId}")
                } else {
                    Log.e("Database", "Error insertando componente de ejemplo para computador: ${component.computerId}")
                }
            }
        } catch (e: Exception) {
            Log.e("Database", "Error insertando componentes de ejemplo: ${e.message}")
        }
    }

    fun addComponent(component: ComponentDTO, db: SQLiteDatabase? = null): Long {
        val db = readableDatabase
        if (!tableExists(db, TABLE_NAME)) {
            Log.e("Database", "La tabla ${TABLE_NAME} no existe. Creándola...")
            onCreate(db) // Forzar creación de la tabla
        }

        var database: SQLiteDatabase? = null
        return try {
            database = db ?: writableDatabase
            val values = ContentValues().apply {
                put(COLUMN_TYPE, component.type)
                put(COLUMN_MANUFACTURER, component.manufacturer)
                put(COLUMN_CAPACITY, component.capacity)
                put(COLUMN_PRICE, component.price)
                put(COLUMN_COMPUTER_ID, component.computerId)
            }
            val result = database.insert(TABLE_NAME, null, values)
            if (result == -1L) {
                Log.e("Database", "Error insertando componente para computador: ${component.computerId}")
            } else {
                Log.d("Database", "Componente insertado exitosamente ID: $result para computador: ${component.computerId}")
            }
            result
        } catch (e: Exception) {
            Log.e("Database", "Error agregando componente: ${e.message}")
            -1
        }
    }

    // ... resto de los métodos permanecen igual
    fun getComponents(): List<ComponentDTO> {
        val db = readableDatabase

        // Verificar si la tabla existe antes de consultar
        if (!tableExists(db, TABLE_NAME)) {
            Log.e("Database", "La tabla ${TABLE_NAME} no existe. Creándola...")
            onCreate(db) // Forzar creación de la tabla
        }

        val components = mutableListOf<ComponentDTO>()
        var cursor: Cursor? = null
        return try {
            val db = readableDatabase
            cursor = db.rawQuery("SELECT * FROM $TABLE_NAME ORDER BY $COLUMN_COMPUTER_ID, $COLUMN_TYPE", null)

            if (cursor.moveToFirst()) {
                do {
                    val id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID))
                    val type = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TYPE))
                    val manufacturer = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_MANUFACTURER))
                    val capacity = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_CAPACITY))
                    val price = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_PRICE))
                    val computerId = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_COMPUTER_ID))
                    components.add(ComponentDTO(id, type, manufacturer, capacity, price, computerId))
                } while (cursor.moveToNext())
            }
            Log.d("Database", "Componentes obtenidos: ${components.size}")
            components
        } catch (e: Exception) {
            Log.e("Database", "Error obteniendo componentes: ${e.message}")
            components
        } finally {
            cursor?.close()
        }
    }

    fun getComponentsByComputerId(computerId: Int): List<ComponentDTO> {
        val components = mutableListOf<ComponentDTO>()
        var cursor: Cursor? = null
        return try {
            val db = readableDatabase
            cursor = db.rawQuery("SELECT * FROM $TABLE_NAME WHERE $COLUMN_COMPUTER_ID = ? ORDER BY $COLUMN_TYPE", arrayOf(computerId.toString()))

            if (cursor.moveToFirst()) {
                do {
                    val id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID))
                    val type = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TYPE))
                    val manufacturer = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_MANUFACTURER))
                    val capacity = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_CAPACITY))
                    val price = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_PRICE))
                    val compId = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_COMPUTER_ID))
                    components.add(ComponentDTO(id, type, manufacturer, capacity, price, compId))
                } while (cursor.moveToNext())
            }
            Log.d("Database", "Componentes obtenidos para computador $computerId: ${components.size}")
            components
        } catch (e: Exception) {
            Log.e("Database", "Error obteniendo componentes por computerId: ${e.message}")
            components
        } finally {
            cursor?.close()
        }
    }

    fun getComponentById(id: Int): ComponentDTO? {
        var cursor: Cursor? = null
        return try {
            val db = readableDatabase
            cursor = db.rawQuery("SELECT * FROM $TABLE_NAME WHERE $COLUMN_ID = ?", arrayOf(id.toString()))

            if (cursor.moveToFirst()) {
                val componentId = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID))
                val type = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TYPE))
                val manufacturer = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_MANUFACTURER))
                val capacity = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_CAPACITY))
                val price = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_PRICE))
                val computerId = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_COMPUTER_ID))
                ComponentDTO(componentId, type, manufacturer, capacity, price, computerId)
            } else {
                null
            }
        } catch (e: Exception) {
            Log.e("Database", "Error obteniendo componente por ID: ${e.message}")
            null
        } finally {
            cursor?.close()
        }
    }

    fun updateComponent(component: ComponentDTO): Int {
        return try {
            val db = writableDatabase
            val values = ContentValues().apply {
                put(COLUMN_TYPE, component.type)
                put(COLUMN_MANUFACTURER, component.manufacturer)
                put(COLUMN_CAPACITY, component.capacity)
                put(COLUMN_PRICE, component.price)
                put(COLUMN_COMPUTER_ID, component.computerId)
            }
            val result = db.update(TABLE_NAME, values, "$COLUMN_ID = ?", arrayOf(component.id.toString()))
            if (result > 0) {
                Log.d("Database", "Componente actualizado ID: ${component.id}")
            } else {
                Log.e("Database", "Error actualizando componente ID: ${component.id}")
            }
            result
        } catch (e: Exception) {
            Log.e("Database", "Error actualizando componente: ${e.message}")
            0
        }
    }

    fun deleteComponentById(id: Int): Int {
        return try {
            val db = writableDatabase
            val result = db.delete(TABLE_NAME, "$COLUMN_ID = ?", arrayOf(id.toString()))
            if (result > 0) {
                Log.d("Database", "Componente eliminado ID: $id")
            } else {
                Log.e("Database", "Error eliminando componente ID: $id")
            }
            result
        } catch (e: Exception) {
            Log.e("Database", "Error eliminando componente: ${e.message}")
            0
        }
    }

    fun deleteComponentsByComputerId(computerId: Int): Int {
        return try {
            val db = writableDatabase
            val result = db.delete(TABLE_NAME, "$COLUMN_COMPUTER_ID = ?", arrayOf(computerId.toString()))
            if (result > 0) {
                Log.d("Database", "Componentes eliminados para computador: $computerId")
            } else {
                Log.e("Database", "Error eliminando componentes para computador: $computerId")
            }
            result
        } catch (e: Exception) {
            Log.e("Database", "Error eliminando componentes por computerId: ${e.message}")
            0
        }
    }

    private fun tableExists(db: SQLiteDatabase, tableName: String): Boolean {
        var cursor: Cursor? = null
        return try {
            cursor = db.rawQuery(
                "SELECT name FROM sqlite_master WHERE type='table' AND name='$tableName'",
                null
            )
            cursor.count > 0
        } catch (e: Exception) {
            Log.e("Database", "Error verificando existencia de tabla: ${e.message}")
            false
        } finally {
            cursor?.close()
        }
    }
}