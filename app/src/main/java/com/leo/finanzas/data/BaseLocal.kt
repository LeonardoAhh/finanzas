package com.leo.finanzas.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

/**
 * Base local en el teléfono, con el SQLite que ya trae Android: sin librerías ni internet.
 * Vive en la carpeta privada de la app y queda fuera del respaldo (ver backup_rules.xml).
 *
 * Cuando cambie el esquema, se sube [VERSION] y se agrega el paso en [onUpgrade]; nunca se borra
 * la tabla para recrearla, porque ahí están los movimientos de Leo.
 */
class BaseLocal(context: Context) : SQLiteOpenHelper(context.applicationContext, NOMBRE, null, VERSION) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE $TABLA (
                $ID TEXT PRIMARY KEY NOT NULL,
                $TIPO TEXT NOT NULL,
                $MONTO INTEGER NOT NULL,
                $CATEGORIA TEXT NOT NULL,
                $FECHA INTEGER NOT NULL,
                $NOTA TEXT,
                $CREADO TEXT NOT NULL,
                $ACTUALIZADO TEXT NOT NULL
            )
            """.trimIndent(),
        )
        db.execSQL("CREATE INDEX idx_movimientos_fecha ON $TABLA ($FECHA)")
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        // Versión 1: aún no hay pasos.
    }

    fun leerTodos(): List<FilaMovimiento> = readableDatabase.query(
        TABLA,
        arrayOf(ID, TIPO, MONTO, CATEGORIA, FECHA, NOTA, CREADO, ACTUALIZADO),
        null,
        null,
        null,
        null,
        "$FECHA DESC, $CREADO DESC",
    ).use { cursor ->
        buildList {
            while (cursor.moveToNext()) {
                add(
                    FilaMovimiento(
                        id = cursor.getString(0),
                        tipo = cursor.getString(1),
                        montoCentavos = cursor.getLong(2),
                        categoriaId = cursor.getString(3),
                        fechaDia = cursor.getLong(4),
                        nota = if (cursor.isNull(5)) null else cursor.getString(5),
                        creadoEn = cursor.getString(6),
                        actualizadoEn = cursor.getString(7),
                    ),
                )
            }
        }
    }

    fun guardar(fila: FilaMovimiento) {
        val valores = ContentValues().apply {
            put(ID, fila.id)
            put(TIPO, fila.tipo)
            put(MONTO, fila.montoCentavos)
            put(CATEGORIA, fila.categoriaId)
            put(FECHA, fila.fechaDia)
            if (fila.nota == null) putNull(NOTA) else put(NOTA, fila.nota)
            put(CREADO, fila.creadoEn)
            put(ACTUALIZADO, fila.actualizadoEn)
        }
        writableDatabase.insertWithOnConflict(TABLA, null, valores, SQLiteDatabase.CONFLICT_REPLACE)
    }

    fun borrar(id: String): Int = writableDatabase.delete(TABLA, "$ID = ?", arrayOf(id))

    fun borrarTodos() {
        writableDatabase.delete(TABLA, null, null)
    }

    private companion object {
        const val NOMBRE = "finanzas.db"
        const val VERSION = 1
        const val TABLA = "movimientos"
        const val ID = "id"
        const val TIPO = "tipo"
        const val MONTO = "monto_centavos"
        const val CATEGORIA = "categoria_id"
        const val FECHA = "fecha_dia"
        const val NOTA = "nota"
        const val CREADO = "creado_en"
        const val ACTUALIZADO = "actualizado_en"
    }
}
