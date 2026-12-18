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
        crearTablasPlan(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        // De la 1 a la 2: llegan presupuestos, movimientos fijos y metas. Los movimientos no se tocan.
        if (oldVersion < 2) crearTablasPlan(db)
    }

    private fun crearTablasPlan(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS presupuestos (
                categoria_id TEXT PRIMARY KEY NOT NULL,
                tope_centavos INTEGER NOT NULL
            )
            """.trimIndent(),
        )
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS fijos (
                id TEXT PRIMARY KEY NOT NULL,
                tipo TEXT NOT NULL,
                monto_centavos INTEGER NOT NULL,
                categoria_id TEXT NOT NULL,
                nota TEXT,
                frecuencia TEXT NOT NULL,
                inicio_dia INTEGER NOT NULL,
                anotadas INTEGER NOT NULL,
                creado_en TEXT NOT NULL
            )
            """.trimIndent(),
        )
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS metas (
                id TEXT PRIMARY KEY NOT NULL,
                nombre TEXT NOT NULL,
                objetivo_centavos INTEGER NOT NULL,
                ahorrado_centavos INTEGER NOT NULL,
                creada_en TEXT NOT NULL
            )
            """.trimIndent(),
        )
    }

    // Presupuestos, fijos y metas: filas simples, leídas y escritas igual que los movimientos.

    fun leerPresupuestos(): List<Pair<String, Long>> =
        readableDatabase.rawQuery("SELECT categoria_id, tope_centavos FROM presupuestos", null).use { c ->
            buildList { while (c.moveToNext()) add(c.getString(0) to c.getLong(1)) }
        }

    fun guardarPresupuesto(categoriaId: String, topeCentavos: Long) {
        val valores = ContentValues().apply {
            put("categoria_id", categoriaId)
            put("tope_centavos", topeCentavos)
        }
        writableDatabase.insertWithOnConflict("presupuestos", null, valores, SQLiteDatabase.CONFLICT_REPLACE)
    }

    fun borrarPresupuesto(categoriaId: String) {
        writableDatabase.delete("presupuestos", "categoria_id = ?", arrayOf(categoriaId))
    }

    fun leerFijos(): List<FilaFijo> = readableDatabase.rawQuery(
        "SELECT id, tipo, monto_centavos, categoria_id, nota, frecuencia, inicio_dia, anotadas, creado_en " +
            "FROM fijos ORDER BY creado_en",
        null,
    ).use { c ->
        buildList {
            while (c.moveToNext()) {
                add(
                    FilaFijo(
                        id = c.getString(0),
                        tipo = c.getString(1),
                        montoCentavos = c.getLong(2),
                        categoriaId = c.getString(3),
                        nota = if (c.isNull(4)) null else c.getString(4),
                        frecuencia = c.getString(5),
                        inicioDia = c.getLong(6),
                        anotadas = c.getInt(7),
                        creadoEn = c.getString(8),
                    ),
                )
            }
        }
    }

    fun guardarFijo(fila: FilaFijo) {
        val valores = ContentValues().apply {
            put("id", fila.id)
            put("tipo", fila.tipo)
            put("monto_centavos", fila.montoCentavos)
            put("categoria_id", fila.categoriaId)
            if (fila.nota == null) putNull("nota") else put("nota", fila.nota)
            put("frecuencia", fila.frecuencia)
            put("inicio_dia", fila.inicioDia)
            put("anotadas", fila.anotadas)
            put("creado_en", fila.creadoEn)
        }
        writableDatabase.insertWithOnConflict("fijos", null, valores, SQLiteDatabase.CONFLICT_REPLACE)
    }

    fun borrarFijo(id: String) {
        writableDatabase.delete("fijos", "id = ?", arrayOf(id))
    }

    fun leerMetas(): List<FilaMeta> = readableDatabase.rawQuery(
        "SELECT id, nombre, objetivo_centavos, ahorrado_centavos, creada_en FROM metas ORDER BY creada_en",
        null,
    ).use { c ->
        buildList {
            while (c.moveToNext()) {
                add(FilaMeta(c.getString(0), c.getString(1), c.getLong(2), c.getLong(3), c.getString(4)))
            }
        }
    }

    fun guardarMeta(fila: FilaMeta) {
        val valores = ContentValues().apply {
            put("id", fila.id)
            put("nombre", fila.nombre)
            put("objetivo_centavos", fila.objetivoCentavos)
            put("ahorrado_centavos", fila.ahorradoCentavos)
            put("creada_en", fila.creadaEn)
        }
        writableDatabase.insertWithOnConflict("metas", null, valores, SQLiteDatabase.CONFLICT_REPLACE)
    }

    fun borrarMeta(id: String) {
        writableDatabase.delete("metas", "id = ?", arrayOf(id))
    }

    /** Borra todo lo de la app: movimientos, topes, fijos y metas. */
    fun borrarTodoElPlan() {
        writableDatabase.delete("presupuestos", null, null)
        writableDatabase.delete("fijos", null, null)
        writableDatabase.delete("metas", null, null)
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
        const val VERSION = 2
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
