package com.campusconnect

import android.content.Intent
import android.os.Bundle
import android.text.InputType
import android.view.View
import android.widget.ProgressBar
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.UserProfileChangeRequest

class AuthActivity : AppCompatActivity() {
    private val domain = Regex(".+@(student\\.)?umt\\.edu\\.pk")
    private lateinit var bar: ProgressBar

    override fun onCreate(state: Bundle?) {
        super.onCreate(state)
        bar = ProgressBar(this).apply { visibility = View.GONE }
        if (auth.currentUser?.isEmailVerified == true) return ensureProfile()   // stay logged in
        val box = column(); setContentView(box)
        box.text("CampusConnect", 26f)
        val name = box.input("Full name (only to register)")
        val email = box.input("UMT email", type = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS)
        val pass = box.input("Password", type = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD)
        fun mail() = email.text.toString().trim().lowercase()
        fun valid(): Boolean {
            if (!domain.matches(mail())) email.setError("Use your UMT email")
            else if (pass.text.length < 6) pass.setError("At least 6 characters")
            else return true
            return false
        }
        box.button("Log in") {
            if (valid()) {
                bar.visibility = View.VISIBLE
                auth.signInWithEmailAndPassword(mail(), pass.text.toString()).addOnSuccessListener {
                    if (it.user!!.isEmailVerified) ensureProfile()
                    else { it.user!!.sendEmailVerification(); auth.signOut(); fail("Verify your email first. Link sent.") }
                }.addOnFailureListener { fail(it.message) }
            }
        }
        box.button("Register") {
            val full = name.text.toString().trim()
            if (full.length < 3) name.setError("Enter your name")
            else if (valid()) {
                bar.visibility = View.VISIBLE
                auth.createUserWithEmailAndPassword(mail(), pass.text.toString()).addOnSuccessListener { r ->
                    r.user!!.updateProfile(UserProfileChangeRequest.Builder().setDisplayName(full).build())
                        .addOnCompleteListener {
                            r.user!!.sendEmailVerification(); auth.signOut()
                            fail("Account created. Verify your email, then log in.")
                        }
                }.addOnFailureListener { fail(it.message) }
            }
        }
        box.button("Forgot password") {
            if (!domain.matches(mail())) email.setError("Enter your UMT email")
            else auth.sendPasswordResetEmail(mail())
                .addOnSuccessListener { toast("Reset link sent") }.addOnFailureListener { toast(it.message) }
        }
        box.addView(bar)
    }

    private fun fail(message: String?) { bar.visibility = View.GONE; toast(message) }

    private fun ensureProfile() {
        val u = auth.currentUser!!
        val ref = db.collection("users").document(u.uid)
        ref.get().addOnSuccessListener {
            if (it.exists()) openHome()
            else ref.set(mapOf("name" to (u.displayName ?: "Student"), "email" to u.email,
                "role" to "student", "program" to "", "semester" to ""))
                .addOnSuccessListener { openHome() }.addOnFailureListener { e -> fail(e.message) }
        }.addOnFailureListener { fail(it.message) }
    }

    private fun openHome() { startActivity(Intent(this, HomeActivity::class.java)); finish() }
}
