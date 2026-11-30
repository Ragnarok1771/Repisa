package com.repisa.app.ui

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import com.repisa.app.R

/**
 * Los iconos de la app que se pueden elegir en Ajustes. Cada uno es un «activity-alias» del manifiesto con su
 * propio icono y solo uno está activo: el lanzador muestra el activo. El 0 es el icono de siempre
 * (alias «.MainActivity», el nombre de antes, para que los accesos directos que ya había sigan funcionando).
 * La elección la guarda el propio sistema (qué alias está activo), así que no hay nada más que recordar.
 */
object AppIcons {
    class Choice(val alias: String, val image: Int, val name: Int)

    val all: List<Choice> = listOf(
        Choice("MainActivity", R.drawable.icono_00, R.string.icon_name_00),
        Choice("Icono01", R.drawable.icono_01, R.string.icon_name_01),
        Choice("Icono02", R.drawable.icono_02, R.string.icon_name_02),
        Choice("Icono03", R.drawable.icono_03, R.string.icon_name_03),
        Choice("Icono04", R.drawable.icono_04, R.string.icon_name_04),
        Choice("Icono05", R.drawable.icono_05, R.string.icon_name_05),
        Choice("Icono06", R.drawable.icono_06, R.string.icon_name_06),
        Choice("Icono07", R.drawable.icono_07, R.string.icon_name_07),
        Choice("Icono08", R.drawable.icono_08, R.string.icon_name_08),
        Choice("Icono09", R.drawable.icono_09, R.string.icon_name_09),
        Choice("Icono10", R.drawable.icono_10, R.string.icon_name_10),
        Choice("Icono11", R.drawable.icono_11, R.string.icon_name_11),
        Choice("Icono12", R.drawable.icono_12, R.string.icon_name_12),
        Choice("Icono13", R.drawable.icono_13, R.string.icon_name_13),
        Choice("Icono14", R.drawable.icono_14, R.string.icon_name_14),
        Choice("Icono15", R.drawable.icono_15, R.string.icon_name_15),
        Choice("Icono16", R.drawable.icono_16, R.string.icon_name_16),
        Choice("Icono17", R.drawable.icono_17, R.string.icon_name_17),
        Choice("Icono18", R.drawable.icono_18, R.string.icon_name_18),
        Choice("Icono19", R.drawable.icono_19, R.string.icon_name_19),
        Choice("Icono20", R.drawable.icono_20, R.string.icon_name_20),
        Choice("Icono21", R.drawable.icono_21, R.string.icon_name_21),
        Choice("Icono22", R.drawable.icono_22, R.string.icon_name_22),
    )

    private fun component(ctx: Context, c: Choice) = ComponentName(ctx.packageName, "com.repisa.app.${c.alias}")

    private fun enabled(ctx: Context, i: Int): Boolean =
        when (runCatching { ctx.packageManager.getComponentEnabledSetting(component(ctx, all[i])) }.getOrNull()) {
            PackageManager.COMPONENT_ENABLED_STATE_ENABLED -> true
            PackageManager.COMPONENT_ENABLED_STATE_DEFAULT -> i == 0 // en el manifiesto solo el 0 viene activo
            else -> false
        }

    /** El icono activo ahora (0 si no se puede saber). */
    fun current(ctx: Context): Int = all.indices.firstOrNull { enabled(ctx, it) } ?: 0

    /**
     * Cambia el icono sin cerrar Repisa: primero se activa el nuevo y luego se apagan los demás (así nunca se queda
     * la app sin entrada en el lanzador). El lanzador puede tardar unos segundos en mostrar el cambio.
     */
    fun set(ctx: Context, index: Int): Boolean {
        if (index !in all.indices) return false
        val pm = ctx.packageManager
        return runCatching {
            pm.setComponentEnabledSetting(component(ctx, all[index]),
                PackageManager.COMPONENT_ENABLED_STATE_ENABLED, PackageManager.DONT_KILL_APP)
            all.indices.filter { it != index && enabled(ctx, it) }.forEach {
                pm.setComponentEnabledSetting(component(ctx, all[it]),
                    PackageManager.COMPONENT_ENABLED_STATE_DISABLED, PackageManager.DONT_KILL_APP)
            }
        }.isSuccess
    }
}
