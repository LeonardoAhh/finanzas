package com.leo.finanzas.domain.formato

import com.leo.finanzas.domain.model.Movimiento

/** Qué representa un monto: define su signo y su color. */
enum class TipoMonto { INGRESO, GASTO, SALDO }

/** Signo visible del monto. NINGUNO para saldos en cero o positivos y para montos en cero. */
enum class SignoMonto { POSITIVO, NEGATIVO, NINGUNO }

/**
 * Monto listo para pintar y anunciar.
 *
 * @property texto texto visible, por ejemplo "-$1,234.50".
 * @property signo signo del monto, que decide color y frase.
 * @property pesos parte entera en valor absoluto.
 * @property pesosAgrupados parte entera con separador de miles, por ejemplo "1,234".
 * @property centavos parte decimal, de 0 a 99.
 */
data class MontoFormateado(
    val texto: String,
    val signo: SignoMonto,
    val pesos: Long,
    val pesosAgrupados: String,
    val centavos: Int,
)

/** Resultado de leer lo que el usuario escribió en un campo de monto. */
sealed interface ResultadoMonto {
    data class Valido(val centavos: Long) : ResultadoMonto
    data object Vacio : ResultadoMonto
    data object Invalido : ResultadoMonto
    data object Cero : ResultadoMonto
    data object DemasiadosDecimales : ResultadoMonto
    data object ExcedeMaximo : ResultadoMonto
}

/**
 * Único formateador de montos MXN de la app (formato es-MX: $1,234.50).
 *
 * Trabaja solo con centavos enteros. Las palabras de la frase para lectores de pantalla
 * ("pesos", "centavos", "menos") viven en recursos de strings; aquí solo se calculan sus partes.
 */
object FormateadorMontos {

    const val SIMBOLO = "$"
    private const val SIGNO_MAS = "+"
    private const val SIGNO_MENOS = "-"
    private const val SEPARADOR_MILES = ','
    private const val SEPARADOR_DECIMAL = '.'
    private const val CENTAVOS_POR_PESO = 100L
    private const val DECIMALES = 2
    private const val DIGITOS_GRUPO = 3
    private const val MAXIMO_DIGITOS_PESOS = 9

    const val MAXIMO_CENTAVOS = Movimiento.MONTO_MAXIMO_CENTAVOS

    /**
     * Formatea un monto en centavos.
     *
     * - INGRESO y GASTO reciben el valor absoluto (cero o mayor). Con valor mayor a cero llevan
     *   signo + o -; en cero se muestran como $0.00, sin signo.
     * - SALDO acepta negativos: negativo lleva -, cero o positivo no lleva signo.
     */
    fun formatear(centavos: Long, tipo: TipoMonto): MontoFormateado {
        require(centavos != Long.MIN_VALUE) { "Monto fuera de rango." }
        if (tipo != TipoMonto.SALDO) {
            require(centavos >= 0) { "Ingresos y gastos se pasan en valor absoluto." }
        }
        val signo = when {
            centavos == 0L -> SignoMonto.NINGUNO
            tipo == TipoMonto.INGRESO -> SignoMonto.POSITIVO
            tipo == TipoMonto.GASTO -> SignoMonto.NEGATIVO
            centavos < 0 -> SignoMonto.NEGATIVO
            else -> SignoMonto.NINGUNO
        }
        val absoluto = if (centavos < 0) -centavos else centavos
        val pesos = absoluto / CENTAVOS_POR_PESO
        val resto = (absoluto % CENTAVOS_POR_PESO).toInt()
        val agrupados = agruparMiles(pesos)
        val prefijoSigno = when (signo) {
            SignoMonto.POSITIVO -> SIGNO_MAS
            SignoMonto.NEGATIVO -> SIGNO_MENOS
            SignoMonto.NINGUNO -> ""
        }
        val texto = prefijoSigno + SIMBOLO + agrupados + SEPARADOR_DECIMAL + dosDigitos(resto)
        return MontoFormateado(
            texto = texto,
            signo = signo,
            pesos = pesos,
            pesosAgrupados = agrupados,
            centavos = resto,
        )
    }

    /** Texto para un campo de monto al perder el foco, sin $ (el campo lo pinta fijo): "1,234.50". */
    fun formatearParaCampo(centavos: Long): String {
        require(centavos >= 0) { "Un campo de monto no lleva signo." }
        return agruparMiles(centavos / CENTAVOS_POR_PESO) + SEPARADOR_DECIMAL +
            dosDigitos((centavos % CENTAVOS_POR_PESO).toInt())
    }

    /**
     * Lee lo que el usuario escribió y lo convierte a centavos.
     *
     * - Acepta punto o coma como separador decimal, porque algunos teclados muestran coma.
     * - Un punto siempre es decimal. Las comas seguidas de grupos de 3 dígitos son separador de
     *   miles ("1,234" es 1234, como lo deja el propio formateador al perder el foco).
     *   Una sola coma seguida de 0 a 2 dígitos es decimal ("12,5" es 12.50).
     * - Máximo 2 decimales, sin signo, mayor a cero y hasta $999,999,999.99.
     * - Ignora espacios a los lados y un $ al inicio, por si se pega un monto copiado.
     */
    fun parsear(texto: String): ResultadoMonto {
        val limpio = texto.trim().removePrefix(SIMBOLO).trim()
        if (limpio.isEmpty()) return ResultadoMonto.Vacio
        if (limpio.any { !it.isDigit() && it != '.' && it != ',' }) return ResultadoMonto.Invalido
        if (limpio.any { it.isDigit() && it !in '0'..'9' }) return ResultadoMonto.Invalido

        val partes = separarEnteroYDecimal(limpio) ?: return ResultadoMonto.Invalido
        val (entero, decimal) = partes
        if (entero.isEmpty() && decimal.isEmpty()) return ResultadoMonto.Invalido
        if (decimal.length > DECIMALES) return ResultadoMonto.DemasiadosDecimales

        val enteroSinCeros = entero.trimStart('0')
        if (enteroSinCeros.length > MAXIMO_DIGITOS_PESOS) return ResultadoMonto.ExcedeMaximo
        val pesos = if (enteroSinCeros.isEmpty()) 0L else enteroSinCeros.toLong()
        val centavos = decimal.padEnd(DECIMALES, '0').toLong()
        val total = pesos * CENTAVOS_POR_PESO + centavos

        return when {
            total == 0L -> ResultadoMonto.Cero
            total > MAXIMO_CENTAVOS -> ResultadoMonto.ExcedeMaximo
            else -> ResultadoMonto.Valido(total)
        }
    }

    /** Devuelve la parte entera (solo dígitos) y la decimal, o null si los separadores no tienen sentido. */
    private fun separarEnteroYDecimal(texto: String): Pair<String, String>? {
        val puntos = texto.count { it == '.' }
        val comas = texto.count { it == ',' }
        return when {
            puntos > 1 -> null
            puntos == 1 -> {
                val (entero, decimal) = texto.split('.')
                if (decimal.contains(',')) return null
                quitarMiles(entero)?.let { it to decimal }
            }
            comas == 0 -> texto to ""
            else -> {
                val miles = quitarMiles(texto)
                if (miles != null) return miles to ""
                if (comas == 1) {
                    val (entero, decimal) = texto.split(',')
                    entero to decimal
                } else {
                    val ultima = texto.lastIndexOf(',')
                    val decimal = texto.substring(ultima + 1)
                    quitarMiles(texto.substring(0, ultima))?.let { it to decimal }
                }
            }
        }
    }

    /** "1,234,567" -> "1234567". Sin comas se devuelve igual. null si los grupos no son de 3. */
    private fun quitarMiles(texto: String): String? {
        if (!texto.contains(',')) return texto
        val grupos = texto.split(',')
        val primeroValido = grupos.first().length in 1..DIGITOS_GRUPO
        val restoValido = grupos.drop(1).all { it.length == DIGITOS_GRUPO }
        return if (primeroValido && restoValido) grupos.joinToString("") else null
    }

    private fun agruparMiles(pesos: Long): String =
        pesos.toString()
            .reversed()
            .chunked(DIGITOS_GRUPO)
            .joinToString(SEPARADOR_MILES.toString())
            .reversed()

    private fun dosDigitos(valor: Int): String = valor.toString().padStart(DECIMALES, '0')
}
