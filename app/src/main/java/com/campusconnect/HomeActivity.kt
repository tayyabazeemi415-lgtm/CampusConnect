package com.campusconnect

import android.content.Intent
import android.text.InputType
import android.widget.ScrollView
import androidx.appcompat.app.AppCompatActivity
import com.campusconnect.features.*
import com.google.firebase.firestore.AggregateSource
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.Query

class HomeActivity : AppCompatActivity() {
    override fun onResume() {
        super.onResume()
        val u = auth.currentUser ?: return logout()
        db.collection("users").document(u.uid).get()
            .addOnSuccessListener { render(it) }.addOnFailureListener { toast(it.message) }
    }

    private fun render(me: DocumentSnapshot) {
        val admin = me.getString("role") == "admin"
        val box = column(); setContentView(ScrollView(this).apply { addView(box) })
        box.text("Hi ${me.getString("name")} (${me.getString("role")})", 22f)
        box.text("${me.getString("email")}\n${me.getString("program")}, semester ${me.getString("semester")}")
        box.text("Dashboard", 20f)
        fun stat(label: String, q: Query) {
            val t = box.text("$label: loading…")
            q.count().get(AggregateSource.SERVER)
                .addOnSuccessListener { t.text = "$label: ${it.count}" }
                .addOnFailureListener { t.text = "$label: unavailable" }
        }
        if (admin) stat("Users", db.collection("users"))
        listOf(feed, library, questions).forEach {
            val all = db.collection(it.id)
            if (admin) stat(it.title, all) else stat("My ${it.title.lowercase()}", all.whereEqualTo("authorId", me.id))
        }
        stat("Open issues", db.collection("issues").whereEqualTo("status", "Open"))
        fun open(f: Feature) = startActivity(Intent(this, ListActivity::class.java).putExtra("feature", f.id))
        listOf(feed, library, questions, issues).forEach { f -> box.button(f.title) { open(f) } }
        if (admin) box.button("Manage courses (admin)") { open(courses) }
        box.button("Edit profile") { editProfile(me) }
        box.button("Log out") { logout() }
    }

    private fun editProfile(me: DocumentSnapshot) {
        val box = column()
        val name = box.input("Name", me.getString("name").orEmpty())
        val program = box.input("Program", me.getString("program").orEmpty())
        val semester = box.input("Semester (1-8)", me.getString("semester").orEmpty(), InputType.TYPE_CLASS_NUMBER)
        formDialog("Edit profile", box) { d ->
            val n = name.text.toString().trim()
            val p = program.text.toString().trim()
            val s = semester.text.toString()
            if (n.length < 3) name.setError("Enter your name")
            else if (p.isEmpty()) program.setError("Required")
            else if (s.toIntOrNull() !in 1..8) semester.setError("Enter 1 to 8")
            else finishSave(d, me.reference.update(mapOf("name" to n, "program" to p, "semester" to s))) { recreate() }
        }
    }

    private fun logout() {
        auth.signOut()
        startActivity(Intent(this, AuthActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK))
    }
}
