package com.leo.finanzas.ui.screens.comun

import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.unit.dp
import com.leo.finanzas.ui.components.AppBottomSheet
import com.leo.finanzas.ui.components.AppButton
import com.leo.finanzas.ui.components.AppPill
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import com.leo.finanzas.R
import com.leo.finanzas.data.CategoriasBase
import com.leo.finanzas.domain.calculo.Totales
import com.leo.finanzas.domain.formato.EtiquetaDia
import com.leo.finanzas.domain.formato.FormateadorFechas
import com.leo.finanzas.domain.formato.TipoMonto
import com.leo.finanzas.domain.model.Movimiento
import com.leo.finanzas.domain.model.TipoMovimiento
import com.leo.finanzas.domain.model.TonoCategoria
import com.leo.finanzas.domain.periodo.TipoPeriodo
import com.leo.finanzas.presentacion.PeriodoUi
import com.leo.finanzas.ui.components.AmountSize
import com.leo.finanzas.ui.components.AmountText
import com.leo.finanzas.ui.components.AppCard
import com.leo.finanzas.ui.components.AppDivider
import com.leo.finanzas.ui.components.AppSegmentedControl
import com.leo.finanzas.ui.components.MovementRow
import com.leo.finanzas.ui.components.PeriodNavigator
import com.leo.finanzas.ui.components.ProportionBar
import com.leo.finanzas.ui.components.focusRing
import com.leo.finanzas.ui.components.movementRowDescription
import com.leo.finanzas.ui.components.pressedLayer
import com.leo.finanzas.ui.theme.AppShapes
import com.leo.finanzas.ui.theme.AppSizes
import com.leo.finanzas.ui.theme.AppElevation
import com.leo.finanzas.ui.theme.AppSpacing
import com.leo.finanzas.ui.theme.AppTheme
import java.time.LocalDate
import java.util.UUID

/** Zona tocable sin ripple: foco visible y capa pressed, como el resto de los componentes. */
fun Modifier.tocable(
    onClickLabel: String?,
    shape: Shape = RectangleShape,
    onClick: () -> Unit,
): Modifier = composed {
    val interaction = remember { MutableInteractionSource() }
    this
        .focusRing(shape, interaction)
        .clip(shape)
        .pressedLayer(interaction, AppTheme.colors.text, shape)
        .clickable(
            interactionSource = interaction,
            indication = null,
            onClickLabel = onClickLabel,
            role = Role.Button,
            onClick = onClick,
        )
}

/**
 * Chip de rango del periodo ("18 al 24 dic"): reemplaza al segmentado fijo arriba de Inicio y
 * Movimientos. Abre [HojaPeriodo], donde se elige Semana, Mes o Año y se navega.
 */
@Composable
fun ChipPeriodo(periodo: PeriodoUi, onClick: () -> Unit, modifier: Modifier = Modifier) {
    AppPill(
        text = periodo.nombre,
        onClick = onClick,
        onClickLabel = stringResource(R.string.periodo_cambiar),
        leadingIcon = painterResource(R.drawable.ic_calendar_today),
        trailingIcon = painterResource(R.drawable.ic_expand_more),
        modifier = modifier,
    )
}

/** Hoja del periodo: Semana, Mes o Año, el navegador y volver a hoy. Comparten el periodo activo. */
@Composable
fun HojaPeriodo(
    periodo: PeriodoUi,
    onTipo: (TipoPeriodo) -> Unit,
    onAnterior: () -> Unit,
    onSiguiente: () -> Unit,
    onHoy: () -> Unit,
    onCerrada: () -> Unit,
) {
    val tipos = TipoPeriodo.entries
    AppBottomSheet(onDismissRequest = onCerrada, title = stringResource(R.string.periodo_titulo)) { cerrar ->
        AppSegmentedControl(
            options = listOf(
                stringResource(R.string.periodo_semana),
                stringResource(R.string.periodo_mes),
                stringResource(R.string.periodo_anio),
            ),
            selectedIndex = tipos.indexOf(periodo.periodo.tipo),
            onSelect = { onTipo(tipos[it]) },
        )
        Spacer(Modifier.height(AppSpacing.Space12))
        PeriodNavigator(
            periodLabel = periodo.nombre,
            onPrevious = onAnterior,
            onNext = onSiguiente,
            nextEnabled = periodo.siguienteHabilitado,
            showToday = !periodo.esActual,
            onToday = onHoy,
        )
        if (periodo.periodo.tipo == TipoPeriodo.SEMANA) {
            Text(
                text = stringResource(R.string.periodo_semana_nota),
                style = AppTheme.typography.caption,
                color = AppTheme.colors.textMuted,
                modifier = Modifier.padding(horizontal = AppSpacing.Space8),
            )
        }
        Spacer(Modifier.height(AppSpacing.Space16))
        AppButton(text = stringResource(R.string.listo), onClick = cerrar, fullWidth = true)
    }
}

/**
 * Lo que mide la barra flotante de abajo. Las pestañas lo suman al espacio final de su contenido
 * para que lo último no quede debajo de la barra. En detalles vale 0.
 */
val LocalEspacioNavegacion = compositionLocalOf { 0.dp }

/** Nombres visibles de las categorías, para buscar y para leer en voz alta. */
@Composable
fun rememberNombresCategorias(): Map<String, String> {
    val nombres = CategoriasBase.todas.map { it.id to stringResource(it.nombreRes) }
    return remember(nombres) { nombres.toMap() }
}

/** Hoy, Ayer o la fecha en es-MX. */
@Composable
fun textoDia(fecha: LocalDate, hoy: LocalDate): String =
    when (val etiqueta = FormateadorFechas.etiquetaDia(fecha, hoy)) {
        EtiquetaDia.Hoy -> stringResource(R.string.periodo_hoy)
        EtiquetaDia.Ayer -> stringResource(R.string.ayer)
        is EtiquetaDia.Fecha -> etiqueta.texto
    }

@Composable
fun nombreTipo(tipo: TipoMovimiento): String = stringResource(
    if (tipo == TipoMovimiento.GASTO) R.string.tipo_gasto else R.string.tipo_ingreso,
)

/**
 * Fila de un movimiento. El título es la nota o, si no hay, la categoría.
 * [mostrarFecha] en false para listas agrupadas por día, donde la fecha ya está en el encabezado.
 */
@Composable
fun FilaMovimiento(
    movimiento: Movimiento,
    hoy: LocalDate,
    nombres: Map<String, String>,
    mostrarFecha: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    resaltada: Boolean = false,
) {
    val categoria = CategoriasBase.porId(movimiento.categoriaId)
    val nombreCategoria = nombres[movimiento.categoriaId].orEmpty()
    val dia = textoDia(movimiento.fecha, hoy)
    val partes = buildList {
        if (movimiento.nota != null) add(nombreCategoria)
        if (mostrarFecha) add(dia)
    }
    val subtitulo = if (partes.isEmpty()) nombreTipo(movimiento.tipo) else partes.joinToString(" · ")
    val descripcion = movementRowDescription(movimiento.tipo, movimiento.montoCentavos, nombreCategoria, dia)
    MovementRow(
        title = movimiento.nota ?: nombreCategoria,
        subtitle = subtitulo,
        icon = painterResource(categoria?.iconoRes ?: R.drawable.ic_more_horiz),
        amountCentavos = movimiento.montoCentavos,
        tipo = movimiento.tipo,
        accessibilityLabel = movimiento.nota?.let { "$descripcion. $it" } ?: descripcion,
        onClick = onClick,
        modifier = modifier,
        iconTone = AppTheme.colors.tono(categoria?.tono ?: TonoCategoria.PIZARRA),
        highlighted = resaltada,
    )
}

/**
 * Varias filas de movimientos en una tarjeta sin padding, con divisores alineados al texto.
 * [resaltadoId] marca la fila del último movimiento que se abrió.
 */
@Composable
fun TarjetaMovimientos(
    movimientos: List<Movimiento>,
    hoy: LocalDate,
    nombres: Map<String, String>,
    mostrarFecha: Boolean,
    onAbrir: (Movimiento) -> Unit,
    modifier: Modifier = Modifier,
    encabezado: (@Composable ColumnScope.() -> Unit)? = null,
    resaltadoId: UUID? = null,
) {
    AppCard(modifier = modifier, contentPadding = PaddingValues()) {
        if (encabezado != null) {
            encabezado()
            AppDivider()
        }
        movimientos.forEachIndexed { indice, movimiento ->
            if (indice > 0) AppDivider(startInset = AppSizes.RowTextInset)
            FilaMovimiento(
                movimiento = movimiento,
                hoy = hoy,
                nombres = nombres,
                mostrarFecha = mostrarFecha,
                onClick = { onAbrir(movimiento) },
                resaltada = movimiento.id == resaltadoId,
            )
        }
    }
}

/**
 * Tarjeta de saldo: el saldo del periodo es el foco de la pantalla. Debajo, Ingresos y Gastos en
 * dos columnas que se apilan con texto grande. Cada columna puede abrir su lista filtrada.
 */
@Composable
fun TarjetaSaldo(
    totales: Totales,
    modifier: Modifier = Modifier,
    onAbrir: (() -> Unit)? = null,
    onIngresos: (() -> Unit)? = null,
    onGastos: (() -> Unit)? = null,
    pie: String? = null,
    mostrarProporcion: Boolean = false,
    pieIcono: Painter? = null,
    pieColorIcono: Color? = null,
) {
    val colors = AppTheme.colors
    AppCard(
        elevation = AppElevation.Raised,
        modifier = modifier,
        onClick = onAbrir,
        onClickLabel = if (onAbrir != null) stringResource(R.string.inicio_abrir_detalle_periodo) else null,
        contentPadding = PaddingValues(),
    ) {
        Column(modifier = Modifier.padding(AppSpacing.CardPadding)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(R.string.inicio_saldo_del_periodo),
                    style = AppTheme.typography.caption,
                    color = colors.textMuted,
                    modifier = Modifier.weight(1f),
                )
                if (onAbrir != null) {
                    Icon(
                        painter = painterResource(R.drawable.ic_chevron_right),
                        contentDescription = null,
                        tint = colors.textMuted,
                        modifier = Modifier.size(AppSizes.IconSm),
                    )
                }
            }
            Spacer(Modifier.height(AppSpacing.Space4))
            AmountText(centavos = totales.saldo, tipo = TipoMonto.SALDO, size = AmountSize.Main)
            if (mostrarProporcion) ProporcionGastada(totales)
        }
        AppDivider()
        val apilar = LocalDensity.current.fontScale >= ESCALA_PARA_APILAR
        val ingresos: @Composable (Modifier) -> Unit = { mod ->
            ColumnaTotal(
                etiqueta = stringResource(R.string.inicio_ingresos),
                centavos = totales.ingresos,
                tipo = TipoMonto.INGRESO,
                onClickLabel = stringResource(R.string.inicio_ver_ingresos),
                onClick = onIngresos,
                modifier = mod,
            )
        }
        val gastos: @Composable (Modifier) -> Unit = { mod ->
            ColumnaTotal(
                etiqueta = stringResource(R.string.inicio_gastos),
                centavos = totales.gastos,
                tipo = TipoMonto.GASTO,
                onClickLabel = stringResource(R.string.inicio_ver_gastos),
                onClick = onGastos,
                modifier = mod,
            )
        }
        if (apilar) {
            Column(modifier = Modifier.padding(AppSpacing.Space8)) {
                ingresos(Modifier.fillMaxWidth())
                gastos(Modifier.fillMaxWidth())
            }
        } else {
            Row(
                modifier = Modifier
                    .height(IntrinsicSize.Min)
                    .padding(AppSpacing.Space8),
            ) {
                ingresos(Modifier.weight(1f))
                // Línea fina entre columnas: separa sin agregar peso visual.
                Box(
                    modifier = Modifier
                        .padding(vertical = AppSpacing.Space8)
                        .fillMaxHeight()
                        .width(AppSizes.Border)
                        .background(colors.border),
                )
                gastos(Modifier.weight(1f))
            }
        }
        if (pie != null) {
            // El pie dice el cambio contra el periodo anterior; la flecha repite hacia dónde fue.
            Row(
                modifier = Modifier.padding(
                    start = AppSpacing.CardPadding,
                    end = AppSpacing.CardPadding,
                    bottom = AppSpacing.CardPadding,
                ),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (pieIcono != null) {
                    Icon(
                        painter = pieIcono,
                        contentDescription = null,
                        tint = pieColorIcono ?: colors.textMuted,
                        modifier = Modifier.size(AppSizes.IconSm),
                    )
                    Spacer(Modifier.width(AppSpacing.Space8))
                }
                Text(text = pie, style = AppTheme.typography.body, color = colors.textMuted)
            }
        }
    }
}

/**
 * Qué parte de lo que entró se fue en gastos: barra y una frase que dice el número.
 * Sin ingresos ni gastos no se muestra nada; con gastos pero sin ingresos, solo la frase.
 */
@Composable
private fun ProporcionGastada(totales: Totales) {
    val porcentaje = totales.porcentajeGastado
    val proporcion = totales.proporcionGastada
    if (porcentaje == null && totales.gastos == 0L) return
    Spacer(Modifier.height(AppSpacing.Space12))
    if (proporcion != null) {
        ProportionBar(fraction = proporcion, color = AppTheme.colors.expense)
        Spacer(Modifier.height(AppSpacing.Space8))
    }
    Text(
        text = if (porcentaje != null) {
            stringResource(R.string.inicio_porcentaje_gastado, porcentaje)
        } else {
            stringResource(R.string.inicio_sin_ingresos)
        },
        style = AppTheme.typography.caption,
        color = AppTheme.colors.textMuted,
    )
}

@Composable
private fun ColumnaTotal(
    etiqueta: String,
    centavos: Long,
    tipo: TipoMonto,
    onClickLabel: String,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .then(if (onClick != null) Modifier.tocable(onClickLabel, AppShapes.Sm, onClick) else Modifier)
            .defaultMinSize(minHeight = AppSizes.TouchTarget)
            .padding(AppSpacing.Space8),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.Space4),
        ) {
            // La flecha repite el tipo con forma, no solo con color.
            Icon(
                painter = painterResource(
                    if (tipo == TipoMonto.INGRESO) R.drawable.ic_trending_up else R.drawable.ic_trending_down,
                ),
                contentDescription = null,
                tint = if (tipo == TipoMonto.INGRESO) AppTheme.colors.income else AppTheme.colors.expense,
                modifier = Modifier.size(AppSizes.IconSm),
            )
            Text(text = etiqueta, style = AppTheme.typography.caption, color = AppTheme.colors.textMuted)
        }
        Spacer(Modifier.height(AppSpacing.Space4))
        AmountText(centavos = centavos, tipo = tipo, size = AmountSize.Summary)
    }
}

/**
 * Contenedor de 40 con el icono de la categoría, igual que en las filas. Con [grande], contenedor
 * de 56 e icono de 24, para encabezar el detalle de un movimiento.
 */
@Composable
fun IconoCategoria(categoriaId: String, modifier: Modifier = Modifier, grande: Boolean = false) {
    val categoria = CategoriasBase.porId(categoriaId)
    val tono = AppTheme.colors.tono(categoria?.tono ?: TonoCategoria.PIZARRA)
    Box(
        modifier = modifier
            .size(if (grande) AppSizes.IconContainerLg else AppSizes.IconContainer)
            .clip(AppShapes.Full)
            .background(tono.fondo),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(categoria?.iconoRes ?: R.drawable.ic_more_horiz),
            contentDescription = null,
            tint = tono.icono,
            modifier = Modifier.size(if (grande) AppSizes.IconMd else AppSizes.IconSm),
        )
    }
}

/** Espacio debajo del contenido desplazable para que lo último no quede pegado a la barra fija. */
val EspacioFinal = AppSpacing.SectionGap

/** Con texto al 150 % o más, las columnas de totales se apilan para que nada se corte. */
private const val ESCALA_PARA_APILAR = 1.5f
