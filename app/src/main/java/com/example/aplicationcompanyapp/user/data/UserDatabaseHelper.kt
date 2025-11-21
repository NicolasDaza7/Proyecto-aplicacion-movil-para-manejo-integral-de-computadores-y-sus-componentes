package com.example.aplicationcompanyapp.user.data

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.util.Log

class UserDatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "companyapp.db"
        private const val DATABASE_VERSION = 10  // Volver a versión 1 para evitar conflictos
        private const val TABLE_NAME = "users"
        private const val COLUMN_ID = "id"
        private const val COLUMN_USERNAME = "username"
        private const val COLUMN_PASSWORD = "password"
    }

    override fun onCreate(db: SQLiteDatabase) {
        try {
            Log.d("Database", "Creando tabla users...")
            val createTable = """
                CREATE TABLE $TABLE_NAME (
                    $COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                    $COLUMN_USERNAME TEXT NOT NULL UNIQUE,
                    $COLUMN_PASSWORD TEXT NOT NULL,
                    COLUMN_EXAMPLE TEXT
                )
            """.trimIndent()
            db.execSQL(createTable)

            // Insertar usuarios de ejemplo
            insertSampleUsers(db)
            Log.d("Database", "Tabla users creada exitosamente")
        } catch (e: Exception) {
            Log.e("Database", "Error creando tabla: ${e.message}")
        }
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        try {
            // Solo recrear si es necesario
            db.execSQL("DROP TABLE IF EXISTS $TABLE_NAME")
            onCreate(db)
            Log.d("Database", "Base de datos actualizada de $oldVersion a $newVersion")
        } catch (e: Exception) {
            Log.e("Database", "Error en upgrade: ${e.message}")
        }
    }

    private fun insertSampleUsers(db: SQLiteDatabase) {
        try {
            val users = listOf(
                "Nicolas" to "1234",
                "admin" to "admin123",
                "user" to "user123"
            )

            users.forEach { (username, password) ->
                // Verificar si el usuario ya existe antes de insertar
                if (!userExists(username, db)) {
                    val values = ContentValues().apply {
                        put(COLUMN_USERNAME, username)
                        put(COLUMN_PASSWORD, password)
                    }
                    val result = db.insert(TABLE_NAME, null, values)
                    if (result != -1L) {
                        Log.d("Database", "Usuario creado: $username")
                    } else {
                        Log.e("Database", "Error creando usuario: $username")
                    }
                }
            }
        } catch (e: Exception) {
            Log.e("Database", "Error insertando usuarios: ${e.message}")
        }
    }

    private fun userExists(username: String, db: SQLiteDatabase): Boolean {
        var cursor: Cursor? = null
        return try {
            val query = "SELECT * FROM $TABLE_NAME WHERE $COLUMN_USERNAME = ?"
            cursor = db.rawQuery(query, arrayOf(username))
            cursor.count > 0
        } catch (e: Exception) {
            Log.e("Database", "Error verificando usuario: ${e.message}")
            false
        } finally {
            cursor?.close()
        }
    }

    // Validar usuario
    fun validateUser(username: String, password: String): Boolean {
        var cursor: Cursor? = null
        return try {
            val db = readableDatabase
            val query = "SELECT * FROM $TABLE_NAME WHERE $COLUMN_USERNAME = ? AND $COLUMN_PASSWORD = ?"
            cursor = db.rawQuery(query, arrayOf(username, password))
            val exists = cursor.count > 0
            Log.d("Database", "Validando: $username - Existe: $exists")
            exists
        } catch (e: Exception) {
            Log.e("Database", "Error validando usuario: ${e.message}")
            false
        } finally {
            cursor?.close()
        }
    }

    // Verificar si usuario existe (para registro)
    fun userExists(username: String): Boolean {
        var cursor: Cursor? = null
        return try {
            val db = readableDatabase
            val query = "SELECT * FROM $TABLE_NAME WHERE $COLUMN_USERNAME = ?"
            cursor = db.rawQuery(query, arrayOf(username))
            val exists = cursor.count > 0
            exists
        } catch (e: Exception) {
            Log.e("Database", "Error verificando usuario: ${e.message}")
            false
        } finally {
            cursor?.close()
        }
    }

    fun insertUser(user: UserDTO): Boolean {
        return try {
            val db = writableDatabase
            val values = ContentValues().apply {
                put(COLUMN_USERNAME, user.username)
                put(COLUMN_PASSWORD, user.password)
            }
            val result = db.insert(TABLE_NAME, null, values)
            val success = result != -1L
            Log.d("Database", "Usuario insertado ${user.username}: $success")
            success
        } catch (e: Exception) {
            Log.e("Database", "Error insertando usuario: ${e.message}")
            false
        }
    }

    // Resto de métodos permanecen igual...
    fun getUserByUsername(username: String): UserDTO? {
        var cursor: Cursor? = null
        return try {
            val db = readableDatabase
            val query = "SELECT * FROM $TABLE_NAME WHERE $COLUMN_USERNAME = ?"
            cursor = db.rawQuery(query, arrayOf(username))

            val user = if (cursor.moveToFirst()) {
                val id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID))
                val userUsername = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USERNAME))
                val userPassword = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PASSWORD))
                UserDTO(id, userUsername, userPassword)
            } else {
                null
            }
            user
        } catch (e: Exception) {
            Log.e("Database", "Error obteniendo usuario: ${e.message}")
            null
        } finally {
            cursor?.close()
        }
    }

    fun updateUserPassword(username: String, newPassword: String): Boolean {
        return try {
            val db = writableDatabase
            val values = ContentValues().apply {
                put(COLUMN_PASSWORD, newPassword)
            }
            val result = db.update(TABLE_NAME, values, "$COLUMN_USERNAME = ?", arrayOf(username))
            val success = result > 0
            Log.d("Database", "Contraseña actualizada para $username: $success")
            success
        } catch (e: Exception) {
            Log.e("Database", "Error actualizando contraseña: ${e.message}")
            false
        }
    }

    fun updateUser(user: UserDTO): Boolean {
        return try {
            val db = writableDatabase
            val values = ContentValues().apply {
                put(COLUMN_USERNAME, user.username)
                put(COLUMN_PASSWORD, user.password)
            }
            val result = db.update(TABLE_NAME, values, "$COLUMN_ID = ?", arrayOf(user.id.toString()))
            val success = result > 0
            Log.d("Database", "Usuario actualizado ${user.username}: $success")
            success
        } catch (e: Exception) {
            Log.e("Database", "Error actualizando usuario: ${e.message}")
            false
        }
    }

    fun getAllUsers(): List<UserDTO> {
        val users = mutableListOf<UserDTO>()
        var cursor: Cursor? = null
        return try {
            val db = readableDatabase
            cursor = db.rawQuery("SELECT * FROM $TABLE_NAME", null)

            while (cursor.moveToNext()) {
                val id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID))
                val username = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USERNAME))
                val password = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PASSWORD))
                users.add(UserDTO(id, username, password))
            }
            users
        } catch (e: Exception) {
            Log.e("Database", "Error obteniendo usuarios: ${e.message}")
            users
        } finally {
            cursor?.close()
        }
    }

    fun getUserById(userId: Int): UserDTO? {
        var cursor: Cursor? = null
        return try {
            val db = readableDatabase
            val query = "SELECT * FROM $TABLE_NAME WHERE $COLUMN_ID = ?"
            cursor = db.rawQuery(query, arrayOf(userId.toString()))

            val user = if (cursor.moveToFirst()) {
                val id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID))
                val username = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USERNAME))
                val password = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PASSWORD))
                UserDTO(id, username, password)
            } else {
                null
            }
            user
        } catch (e: Exception) {
            Log.e("Database", "Error obteniendo usuario por ID: ${e.message}")
            null
        } finally {
            cursor?.close()
        }
    }

    fun deleteUserById(userId: Int): Boolean {
        return try {
            val db = writableDatabase
            val result = db.delete(TABLE_NAME, "$COLUMN_ID = ?", arrayOf(userId.toString()))
            val success = result > 0
            Log.d("Database", "Usuario eliminado ID $userId: $success")
            success
        } catch (e: Exception) {
            Log.e("Database", "Error eliminando usuario: ${e.message}")
            false
        }
    }
}