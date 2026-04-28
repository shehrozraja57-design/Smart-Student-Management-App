package com.smartstudent.ui.Login

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.snackbar.Snackbar
import com.smartstudent.databinding.ActivityLoginBinding
import com.smartstudent.ui.dashboard.MainActivity

class LoginActivity : AppCompatActivity(){
    private lateinit var b: ActivityLoginBinding

    private val VALID_USERNAME = "admin"
    private val VALID_PASSWORD = "1234"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(b.root)

        // Check if already logged in — skip login screen
        val prefs = getSharedPreferences("SmartStudent", MODE_PRIVATE)
        if (prefs.getBoolean("isLoggedIn", false)) {
            goToDashboard()
            return
        }

        b.btnLogin.setOnClickListener {
            val username = b.etUsername.text.toString().trim()
            val password = b.etPassword.text.toString().trim()

            b.tilUsername.error = null
            b.tilPassword.error = null

            var valid = true
            if (username.isEmpty()) {
                b.tilUsername.error = "Username is required"
                valid = false
            }
            if (password.isEmpty()) {
                b.tilPassword.error = "Password is required"
                valid = false
            }
            if (!valid) return@setOnClickListener

            setLoading(true)

            b.root.postDelayed({
                setLoading(false)
                if (username == VALID_USERNAME && password == VALID_PASSWORD) {
                    prefs.edit().putBoolean("isLoggedIn", true).apply()
                    goToDashboard()
                } else {
                    Snackbar.make(b.root, "❌ Invalid username or password!", Snackbar.LENGTH_LONG).show()
                    b.etPassword.setText("")
                    b.etPassword.requestFocus()
                }
            }, 800)
        }
    }

    private fun setLoading(on: Boolean) {
        b.btnLogin.isEnabled = !on
        b.progress.visibility = if (on) View.VISIBLE else View.GONE
        b.btnLogin.text = if (on) "" else "LOGIN"
    }

    private fun goToDashboard() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }
}