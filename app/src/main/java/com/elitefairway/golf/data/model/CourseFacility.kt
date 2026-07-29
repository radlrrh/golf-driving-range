package com.elitefairway.golf.data.model

import androidx.annotation.DrawableRes
import com.elitefairway.golf.R


enum class CourseFacility(
    val label: String,
    @DrawableRes val iconRes: Int
) {
    WIFI("Free WiFi", R.drawable.ic_wifi),
    CAFE("Cafe & Bar", R.drawable.ic_local_cafe),
    PRO_SHOP("Pro Shop", R.drawable.ic_shopping_bag),
    VALET("Valet Parking", R.drawable.ic_directions_car);

    companion object {
        fun fromName(value: String): CourseFacility? =
            entries.firstOrNull { it.name.equals(value, ignoreCase = true) }
    }
}
