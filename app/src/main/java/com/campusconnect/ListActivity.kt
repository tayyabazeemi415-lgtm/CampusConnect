package com.campusconnect

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import com.campusconnect.features.*
import com.google.android.gms.tasks.Task
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.Query

// Shared screen: list, search, filter, add, view, edit, delete
class ListActivity : AppCompatActivity() {
    private lateinit var f: Feature
    private lateinit var search: EditText
    private lateinit var filters: Map<String, Spinner>
    private lateinit var status: TextView
    private lateinit var list: ListView
    private var docs = listOf<DocumentSnapshot>()
    private var shown = listOf<DocumentSnapshot>()
    private var codes = listOf<String>()
    private var parentId: String? = null
    private var uid = ""
    private var myName = ""
    private var admin = false

    override fun onCreate(state: Bundle?) {
        super.onCreate(state)
        val user = auth.currentUser ?: return finish()   // private page
        uid = user.uid
        f = allFeatures.first { it.id == intent.getStringExtra("feature") }
        parentId = intent.getStringExtra("parent")
        title = f.title
        val box = column()
        search = box.input("Search by keyword")
        filters = f.filters.associateWith { box.spinner(listOf("All $it")) }
        val add = box.button("Add new") { form(null) }
        add.isEnabled = false
        status = box.text("Loading…")
        list = ListView(this); box.addView(list, LinearLayout.LayoutParams(-1, 0, 1f))
        setContentView(box)

        db.collection("users").document(uid).get().addOnSuccessListener {
            admin = it.getString("role") == "admin"; myName = it.getString("name").orEmpty(); add.isEnabled = true
        }.addOnFailureListener { toast(it.message) }
        db.collection("courses").get().addOnSuccessListener { s -> codes = s.mapNotNull { it.getString("title") }.sorted() }

        search.doAfterTextChanged { show() }
        filters.values.forEach {
            it.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(p: AdapterView<*>?, v: View?, i: Int, id: Long) = show()
                override fun onNothingSelected(p: AdapterView<*>?) {}
            }
        }
        list.setOnItemClickListener { _, _, i, _ -> details(shown[i]) }

        var query: Query = db.collection(f.id)
        parentId?.let { query = query.whereEqualTo("parentId", it) }
        query.addSnapshotListener(this) { snap, error ->
            if (error != null || snap == null) { status.text = "Could not load: ${error?.message}"; return@addSnapshotListener }
            docs = snap.documents.sortedByDescending { it.getLong("createdAt") ?: 0L }
            filters.forEach { (key, spinner) ->
                val current = spinner.selectedItem
                val options = listOf("All $key") + docs.mapNotNull { it.getString(key) }.distinct().sorted()
                spinner.adapter = choices(options)
                spinner.setSelection(options.indexOf(current).coerceAtLeast(0))
            }
            show()
        }
    }

    private fun show() {
        val word = search.text.toString().trim()
        shown = docs.filter { d ->
            f.fields.any { d.getString(it.key).orEmpty().contains(word, true) } &&
                filters.all { (key, s) -> s.selectedItemPosition <= 0 || d.getString(key) == s.selectedItem }
        }
        status.text = if (shown.isEmpty()) "Nothing found" else "${shown.size} item(s). Tap to open."
        list.adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1,
            shown.map { "${it.getString("title")}\nby ${it.getString("authorName")}" })
    }

    private fun details(d: DocumentSnapshot) {
        val body = f.fields.joinToString("\n\n") { "${it.label}: ${d.getString(it.key).orEmpty()}" }
        val dialog = AlertDialog.Builder(this).setMessage("$body\n\nBy ${d.getString("authorName")}")
        if (admin || d.getString("authorId") == uid) {
            dialog.setPositiveButton("Edit") { _, _ -> form(d) }
            dialog.setNegativeButton("Delete") { _, _ -> confirmDelete(d) }
        }
        f.child?.let { child ->
            dialog.setNeutralButton(child.replaceFirstChar { it.uppercase() }) { _, _ ->
                startActivity(Intent(this, ListActivity::class.java).putExtra("feature", child).putExtra("parent", d.id))
            }
        }
        d.getString("link")?.let { link ->
            dialog.setNeutralButton("Open link") { _, _ ->
                runCatching { startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(link))) }.onFailure { toast("Cannot open link") }
            }
        }
        dialog.show()
    }

    private fun confirmDelete(d: DocumentSnapshot) {
        AlertDialog.Builder(this).setTitle("Delete this item?").setMessage(d.getString("title"))
            .setPositiveButton("Delete") { _, _ ->
                d.reference.delete().addOnSuccessListener { toast("Deleted") }.addOnFailureListener { toast(it.message) }
            }.setNegativeButton("Cancel", null).show()
    }

    private fun form(d: DocumentSnapshot?) {
        val box = column()
        val inputs = f.fields.filter { admin || !it.adminOnly }.map { field ->
            val old = d?.getString(field.key).orEmpty()
            val options = if (field.key == "course") codes else field.options
            val read: () -> String
            if (options.isEmpty()) {
                val e = box.input(field.label, old); read = { e.text.toString().trim() }
            } else {
                box.text(field.label)
                val s = box.spinner(options, old); read = { s.selectedItem.toString() }
            }
            field to read
        }
        formDialog(if (d == null) "Add" else "Edit", box) { dialog ->
            val values = inputs.associate { it.first.key to it.second() }
            val empty = inputs.firstOrNull { it.second().isEmpty() }
            if (empty != null) toast("${empty.first.label} is required")
            else if (values.getValue("title").length !in 3..200) toast("${f.fields[0].label}: 3 to 200 characters")
            else if (values["link"]?.startsWith("https://") == false) toast("Link must start with https://")
            else {
                val data = HashMap<String, Any>(values)
                if (d == null) {
                    data["authorId"] = uid; data["authorName"] = myName
                    data["createdAt"] = System.currentTimeMillis()
                    parentId?.let { data["parentId"] = it }
                    f.fields.filter { it.adminOnly }.forEach { data[it.key] = it.options[0] }
                }
                val task: Task<*> = if (d == null) db.collection(f.id).add(data) else d.reference.update(data as Map<String, Any>)
                finishSave(dialog, task)
            }
        }
    }
}
