package com.ongraph.flightsearch.utils

import android.os.Build
import androidx.annotation.RequiresApi
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter

class UtilityMethods {
    companion object {
        @RequiresApi(Build.VERSION_CODES.O)
        fun convertStringToTime(dateTime: String): String {
            val zonedDateTime = ZonedDateTime.parse(dateTime)

            // Convert to desired format
            val formatter = DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a")
            val formattedDate = zonedDateTime.format(formatter)
            return formattedDate
        }
    }
}