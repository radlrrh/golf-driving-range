package com.elitefairway.golf.util

import android.view.View
import android.widget.ImageView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.bumptech.glide.request.RequestOptions
import com.elitefairway.golf.R
import com.google.android.material.snackbar.Snackbar

fun View.show() {
    visibility = View.VISIBLE
}

fun View.hide() {
    visibility = View.GONE
}

fun View.showIf(condition: Boolean) {
    visibility = if (condition) View.VISIBLE else View.GONE
}

fun View.snackbar(message: String, lengthLong: Boolean = false) {
    Snackbar.make(
        this,
        message,
        if (lengthLong) Snackbar.LENGTH_LONG else Snackbar.LENGTH_SHORT
    ).show()
}

/**
 * Loads a course image with rounded corners and a tonal placeholder.
 *
 * [source] can be either a remote URL (starts with "http") or the name of a
 * local drawable resource, e.g. "indor" for res/drawable/indor.jpg.
 */
fun ImageView.loadCourseImage(source: String?, cornerRadiusPx: Int = 0) {
    val options = RequestOptions()
        .placeholder(R.drawable.bg_course_placeholder)
        .error(R.drawable.bg_course_placeholder)
        .transform(CenterCrop(), RoundedCorners(cornerRadiusPx.coerceAtLeast(1)))
    val model: Any? = when {
        source.isNullOrBlank() -> null
        source.startsWith("http", ignoreCase = true) -> source
        else -> resources
            .getIdentifier(source, "drawable", context.packageName)
            .takeIf { it != 0 }
    }
    Glide.with(this).load(model).apply(options).into(this)
}

/** Loads a circular avatar image. */
fun ImageView.loadAvatar(url: String?) {
    Glide.with(this)
        .load(url)
        .placeholder(R.drawable.ic_person)
        .circleCrop()
        .into(this)
}
