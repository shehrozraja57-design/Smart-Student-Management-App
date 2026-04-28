package com.smartstudent.ui.splash
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.animation.AnimationUtils
import androidx.appcompat.app.AppCompatActivity
import com.smartstudent.R
import com.smartstudent.databinding.ActivitySplashBinding
import com.smartstudent.ui.Login.LoginActivity
import com.smartstudent.ui.dashboard.MainActivity
class SplashActivity : AppCompatActivity() {
    private lateinit var b: ActivitySplashBinding

    override fun onCreate(s: Bundle?) {
        super.onCreate(s)
        b = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(b.root)

        b.ivLogo.startAnimation(AnimationUtils.loadAnimation(this, R.anim.slide_up))
        b.tvAppName.startAnimation(AnimationUtils.loadAnimation(this, R.anim.fade_in))
        b.tvTagline.startAnimation(AnimationUtils.loadAnimation(this, R.anim.fade_in))

        Handler(Looper.getMainLooper()).postDelayed({
            // Goes to  not Dashboard
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }, 2000)
    }
}