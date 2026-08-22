package com.lockvault.app

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.lockvault.app.databinding.ActivityAboutBinding

/**
 * Developer / About card crediting @ur._vishal__ with a working link to the
 * Instagram profile.
 */
class AboutActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val binding = ActivityAboutBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.instagramBtn.setOnClickListener {
            openInstagram()
        }
    }

    private fun openInstagram() {
        val url = "https://www.instagram.com/ur._vishal__"
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        if (intent.resolveActivity(packageManager) != null) {
            startActivity(intent)
        } else {
            Toast.makeText(this, R.string.about_version, Toast.LENGTH_SHORT).show()
        }
    }
}
