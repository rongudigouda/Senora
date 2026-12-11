package com.example.carecircle.ui.common

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast

// Opens the dialer with the number filled in. The user presses call themselves.
fun dial(context: Context, number: String) {
    val clean = number.filter { it.isDigit() || it == '+' }
    if (clean.isBlank()) {
        Toast.makeText(context, "No number saved yet. Add it in the profile.", Toast.LENGTH_LONG).show()
        return
    }
    try {
        context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + Uri.encode(clean))))
    } catch (e: Exception) {
        Toast.makeText(context, "No phone app found on this device.", Toast.LENGTH_LONG).show()
    }
}