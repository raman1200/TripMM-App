package com.raman.verma.tripmmapp.utils

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun formatDate(timeMillis: Long): String {
    val sdf = SimpleDateFormat("MMM dd,yyyy", Locale.getDefault())
    return sdf.format(Date(timeMillis))
}