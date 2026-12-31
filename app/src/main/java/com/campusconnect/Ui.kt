package com.campusconnect

import android.content.Context
import android.text.InputType
import android.view.View
import android.widget.*
import androidx.appcompat.app.AlertDialog
import com.google.android.gms.tasks.Task
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

val db get() = FirebaseFirestore.getInstance()
val auth get() = FirebaseAuth.getInstance()

fun Context.toast(m: String?) = Toast.makeText(this, m ?: "Something went wrong", Toast.LENGTH_LONG).show()
fun Context.column() = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(40, 24, 40, 24) }
fun Context.choices(options: List<String>) = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, options)
fun LinearLayout.text(s: String, size: Float = 16f) = TextView(context).also { it.text = s; it.textSize = size; addView(it) }
fun LinearLayout.input(hint: String, value: String = "", type: Int = InputType.TYPE_CLASS_TEXT) =
    EditText(context).also { it.hint = hint; it.inputType = type; it.setText(value); addView(it) }
fun LinearLayout.button(s: String, onClick: () -> Unit) =
    Button(context).also { it.text = s; it.setOnClickListener { onClick() }; addView(it) }
fun LinearLayout.spinner(options: List<String>, value: String = "") = Spinner(context).also {
    it.adapter = context.choices(options); it.setSelection(options.indexOf(value).coerceAtLeast(0)); addView(it)
}

fun Context.formDialog(title: String, box: View, onSave: (AlertDialog) -> Unit) {
    val d = AlertDialog.Builder(this).setTitle(title).setView(ScrollView(this).apply { addView(box) })
        .setPositiveButton("Save", null).setNegativeButton("Cancel", null).show()
    d.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener { onSave(d) }
}

fun Context.finishSave(d: AlertDialog, task: Task<*>, done: () -> Unit = {}) {
    val b = d.getButton(AlertDialog.BUTTON_POSITIVE)
    b.isEnabled = false; b.text = "Saving…"
    task.addOnSuccessListener { toast("Saved"); d.dismiss(); done() }
        .addOnFailureListener { b.isEnabled = true; b.text = "Save"; toast(it.message) }
}
