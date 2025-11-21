package com.example.aplicationcompanyapp.computer.data

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.util.Log

class ComputerDatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "companyapp.db"
        private const val DATABASE_VERSION = 10
        private const val TABLE_NAME = "computers"
        private const val COLUMN_CODE = "code"
        private const val COLUMN_BRAND = "brand"
        private const val COLUMN_MODEL = "model"
        private const val COLUMN_PROCESSOR = "processor"
        private const val COLUMN_RAM = "ram"
        private const val COLUMN_STORAGE = "storage"
        private const val COLUMN_PRICE = "price"
    }

    override fun onCreate(db: SQLiteDatabase) {
        Log.d("Database", "Creando tabla computers...")
        val createTable = """
                CREATE TABLE $TABLE_NAME (
                    $COLUMN_CODE INTEGER PRIMARY KEY,
                    $COLUMN_BRAND TEXT NOT NULL,
                    $COLUMN_MODEL TEXT NOT NULL,
                    $COLUMN_PROCESSOR TEXT NOT NULL,
                    $COLUMN_RAM INTEGER NOT NULL,
                    $COLUMN_STORAGE INTEGER NOT NULL,
                    $COLUMN_PRICE INTEGER NOT NULL
                )
            """.trimIndent()
        db.execSQL(createTable)
        Log.d("Database", "Tabla computers creada exitosamente")
        insertSampleComputers(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        Log.d("Database", "INICIO CREACION TABLA COMPUTERS $newVersion")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_NAME")
        this.onCreate(db)
        Log.d("Database", "Tabla computers actualizada a versión $newVersion")
    }

    private fun insertSampleComputers(db: SQLiteDatabase) {
        try {
            val computers = listOf(
                ComputerDTO(1001, "LENOVO", "LAPTOP", "INTEL_CORE", 8, 512, 1200000),
                ComputerDTO(1002, "DELL", "DESKTOP", "INTEL_XEON", 16, 1024, 2500000),
                ComputerDTO(1003, "APPLE", "LAPTOP", "MARVELL_ARMADA", 16, 512, 3500000)
            )

            computers.forEach { computer ->
                if (!computerExists(computer.code, db)) {
                    val result = addComputer(computer, db)
                    if (result != -1L) {
                        Log.d("Database", "Computador de ejemplo insertado: ${computer.code}")
                    } else {
                        Log.e("Database", "Error insertando computador de ejemplo: ${computer.code}")
                    }
                }
            }
        } catch (e: Exception) {
            Log.e("Database", "Error insertando computadores de ejemplo: ${e.message}")
        }
    }

    private fun computerExists(code: Int, db: SQLiteDatabase): Boolean {
        var cursor: Cursor? = null
        return try {
            val query = "SELECT * FROM $TABLE_NAME WHERE $COLUMN_CODE = ?"
            cursor = db.rawQuery(query, arrayOf(code.toString()))
            val exists = cursor.count > 0
            Log.d("Database", "Verificando código $code: existe = $exists")
            exists
        } catch (e: Exception) {
            Log.e("Database", "Error verificando computador: ${e.message}")
            false
        } finally {
            cursor?.close()
        }
    }

    fun addComputer(computer: ComputerDTO, db: SQLiteDatabase? = null): Long {
        var database: SQLiteDatabase? = null
        var result: Long = -1

        try {
            database = db ?: writableDatabase

            // Verificar si el computador ya existe
            if (computerExists(computer.code, database)) {
                Log.e("Database", "El computador con código ${computer.code} ya existe")
                return -1
            }

            val values = ContentValues().apply {
                put(COLUMN_CODE, computer.code)
                put(COLUMN_BRAND, computer.brand)
                put(COLUMN_MODEL, computer.model)
                put(COLUMN_PROCESSOR, computer.processor)
                put(COLUMN_RAM, computer.ram)
                put(COLUMN_STORAGE, computer.storage)
                put(COLUMN_PRICE, computer.price)
            }

            result = database.insert(TABLE_NAME, null, values)

            if (result == -1L) {
                Log.e("Database", "Error en database.insert() para código: ${computer.code}")
                // Intentar obtener más información del error
                try {
                    // Verificar si la tabla existe
                    val cursor = database.rawQuery("SELECT name FROM sqlite_master WHERE type='table' AND name='$TABLE_NAME'", null)
                    val tableExists = cursor.count > 0
                    cursor.close()
                    Log.d("Database", "Tabla $TABLE_NAME existe: $tableExists")

                    // Verificar estructura de la tabla
                    if (tableExists) {
                        val structureCursor = database.rawQuery("PRAGMA table_info($TABLE_NAME)", null)
                        val columns = mutableListOf<String>()
                        while (structureCursor.moveToNext()) {
                            val columnName = structureCursor.getString(structureCursor.getColumnIndexOrThrow("name"))
                            columns.add(columnName)
                        }
                        structureCursor.close()
                        Log.d("Database", "Columnas de la tabla: $columns")
                    }
                } catch (e: Exception) {
                    Log.e("Database", "Error verificando estructura de tabla: ${e.message}")
                }
            } else {
                Log.d("Database", "Computador insertado exitosamente código: ${computer.code}, ID: $result")
            }
        } catch (e: Exception) {
            Log.e("Database", "Error agregando computador: ${e.message}")
            e.printStackTrace()
        }

        return result
    }

    fun getComputers(): List<ComputerDTO> {
        val db = readableDatabase

        // Verificar si la tabla existe antes de consultar
        if (!tableExists(db, TABLE_NAME)) {
            Log.e("Database", "La tabla $TABLE_NAME no existe. Creándola...")
            onCreate(db) // Forzar creación de la tabla
        }

        val computers = mutableListOf<ComputerDTO>()
        var cursor: Cursor? = null

        try {
            val db = readableDatabase
            cursor = db.rawQuery("SELECT * FROM $TABLE_NAME ORDER BY $COLUMN_CODE", null)

            if (cursor.moveToFirst()) {
                do {
                    val code = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_CODE))
                    val brand = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_BRAND))
                    val model = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_MODEL))
                    val processor = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PROCESSOR))
                    val ram = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_RAM))
                    val storage = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_STORAGE))
                    val price = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_PRICE))
                    computers.add(ComputerDTO(code, brand, model, processor, ram, storage, price))
                } while (cursor.moveToNext())
            }
            Log.d("Database", "Computadores obtenidos: ${computers.size}")
        } catch (e: Exception) {
            Log.e("Database", "Error obteniendo computadores: ${e.message}")
        } finally {
            cursor?.close()
        }

        return computers
    }

    fun getComputerByCode(code: Int): ComputerDTO? {
        var cursor: Cursor? = null
        return try {
            val db = readableDatabase
            cursor = db.rawQuery("SELECT * FROM $TABLE_NAME WHERE $COLUMN_CODE = ?", arrayOf(code.toString()))

            if (cursor.moveToFirst()) {
                val computerCode = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_CODE))
                val brand = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_BRAND))
                val model = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_MODEL))
                val processor = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PROCESSOR))
                val ram = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_RAM))
                val storage = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_STORAGE))
                val price = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_PRICE))
                ComputerDTO(computerCode, brand, model, processor, ram, storage, price)
            } else {
                null
            }
        } catch (e: Exception) {
            Log.e("Database", "Error obteniendo computador por código: ${e.message}")
            null
        } finally {
            cursor?.close()
        }
    }

    fun updateComputer(computer: ComputerDTO): Int {
        return try {
            val db = writableDatabase
            val values = ContentValues().apply {
                put(COLUMN_BRAND, computer.brand)
                put(COLUMN_MODEL, computer.model)
                put(COLUMN_PROCESSOR, computer.processor)
                put(COLUMN_RAM, computer.ram)
                put(COLUMN_STORAGE, computer.storage)
                put(COLUMN_PRICE, computer.price)
            }
            val result = db.update(TABLE_NAME, values, "$COLUMN_CODE = ?", arrayOf(computer.code.toString()))
            if (result > 0) {
                Log.d("Database", "Computador actualizado código: ${computer.code}")
            } else {
                Log.e("Database", "Error actualizando computador código: ${computer.code}")
            }
            result
        } catch (e: Exception) {
            Log.e("Database", "Error actualizando computador: ${e.message}")
            0
        }
    }

    fun deleteComputerByCode(code: Int): Int {
        return try {
            val db = writableDatabase
            val result = db.delete(TABLE_NAME, "$COLUMN_CODE = ?", arrayOf(code.toString()))
            if (result > 0) {
                Log.d("Database", "Computador eliminado código: $code")
            } else {
                Log.e("Database", "Error eliminando computador código: $code")
            }
            result
        } catch (e: Exception) {
            Log.e("Database", "Error eliminando computador: ${e.message}")
            0
        }
    }

    fun computerExists(code: Int): Boolean {
        return computerExists(code, readableDatabase)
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