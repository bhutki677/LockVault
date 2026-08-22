package com.lockvault.app

import android.app.AlertDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ResolveInfo
import android.graphics.drawable.Drawable
import android.os.Build
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.lockvault.app.databinding.ActivitySelectAppsBinding
import com.lockvault.app.databinding.ItemAppBinding
import com.lockvault.app.lock.AdManager
import com.lockvault.app.util.Prefs

/**
 * Lists installed launcher apps so the user can pick which ones to protect.
 * Selections are held in memory until saved, then persisted via
 * Prefs.setLockedApps(). Includes a searchable filter.
 */
class SelectAppsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySelectAppsBinding
    private val selected = mutableSetOf<String>()
    private val allApps = mutableListOf<AppItem>()
    private lateinit var adapter: AppAdapter

    private data class AppItem(
        val packageName: String,
        val label: String,
        val icon: Drawable
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Prefs.init(this)

        binding = ActivitySelectAppsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        selected.addAll(Prefs.getLockedApps())
        allApps.addAll(loadApps())

        adapter = AppAdapter()
        binding.appList.layoutManager = LinearLayoutManager(this)
        binding.appList.adapter = adapter
        adapter.submit(allApps)

        binding.saveBtn.setOnClickListener { save() }
        binding.saveAppsBtn.setOnClickListener { save() }
        binding.searchInput.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
            override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
            override fun afterTextChanged(s: Editable?) {
                filter(s?.toString().orEmpty())
            }
        })

        binding.upgradeBanner.setOnClickListener {
            startActivity(Intent(this, UpgradeActivity::class.java))
        }

        refreshProUi()
        updateSaveLabel()
    }

    override fun onResume() {
        super.onResume()
        refreshProUi()
    }

    /** Show/hide the upgrade + ad banners depending on Free/Pro state. */
    private fun refreshProUi() {
        val pro = Prefs.isPro()
        binding.upgradeBanner.visibility = if (pro) View.GONE else View.VISIBLE
        // Free tier is ad-supported; Pro is ad-free.
        AdManager.maybeShowBanner(binding.adBanner)
    }

    /** Alert the user they've hit the free app limit and steer them to Pro. */
    private fun showFreeLimitDialog() {
        AlertDialog.Builder(this)
            .setTitle(R.string.free_limit_title)
            .setMessage(R.string.free_limit_message)
            .setPositiveButton(R.string.upgrade) { _, _ ->
                startActivity(Intent(this, UpgradeActivity::class.java))
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private fun loadApps(): List<AppItem> {
        val pm = packageManager
        val main = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val resolveInfos: List<ResolveInfo> =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.queryIntentActivities(main, PackageManager.ResolveInfoFlags.of(0L))
            } else {
                @Suppress("DEPRECATION")
                pm.queryIntentActivities(main, 0)
            }
        val list = mutableListOf<AppItem>()
        for (ri in resolveInfos) {
            val pkg = ri.activityInfo?.packageName ?: continue
            if (pkg == packageName) continue // don't allow locking ourself
            val label = ri.loadLabel(pm).toString()
            val icon = ri.loadIcon(pm)
            list.add(AppItem(pkg, label, icon))
        }
        list.sortBy { it.label.lowercase() }
        return list
    }

    private fun filter(query: String) {
        if (query.isBlank()) {
            adapter.submit(allApps)
            return
        }
        val q = query.lowercase()
        adapter.submit(allApps.filter { it.label.lowercase().contains(q) || it.packageName.lowercase().contains(q) })
    }

    private fun save() {
        Prefs.setLockedApps(selected)
        finish()
    }

    private fun updateSaveLabel() {
        binding.saveAppsBtn.text = getString(R.string.save_apps, selected.size)
    }

    private fun toggle(pkg: String, on: Boolean) {
        if (on) selected.add(pkg) else selected.remove(pkg)
        updateSaveLabel()
    }

    private inner class AppAdapter : RecyclerView.Adapter<AppAdapter.VH>() {
        private val items = mutableListOf<AppItem>()

        inner class VH(val vb: ItemAppBinding) : RecyclerView.ViewHolder(vb.root)

        fun submit(list: List<AppItem>) {
            items.clear()
            items.addAll(list)
            notifyDataSetChanged()
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
            val vb = ItemAppBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            return VH(vb)
        }

        override fun getItemCount(): Int = items.size

        override fun onBindViewHolder(holder: VH, position: Int) {
            val item = items[position]
            holder.vb.appName.text = item.label
            holder.vb.appPackage.text = item.packageName
            holder.vb.appIcon.setImageDrawable(item.icon)
            holder.vb.appIcon.setColorFilter(
                ContextCompat.getColor(this@SelectAppsActivity, R.color.accent_2)
            )
            val checked = item.packageName in selected
            holder.vb.appSwitch.isChecked = checked
            holder.vb.appSwitch.setOnCheckedChangeListener { btn, isChecked ->
                // Free users can only lock up to the free limit; Pro is unlimited.
                if (isChecked && !Prefs.canLockMoreApps(selected.size)) {
                    btn.isChecked = false // revert the toggle so the UI stays truthful
                    showFreeLimitDialog()
                    return@setOnCheckedChangeListener
                }
                toggle(item.packageName, isChecked)
            }
        }
    }
}
