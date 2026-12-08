package com.edu.iub.gimapp.ui.entradas

import java.math.BigDecimal

fun String.decimalEntrada(decimales: Int): BigDecimal? {
    val limpio = trim().replace(',', '.')
    return limpio.takeIf { Regex("[0-9]{1,${14 - decimales}}(\\.[0-9]{1,$decimales})?").matches(it) }
        ?.toBigDecimalOrNull()
}
