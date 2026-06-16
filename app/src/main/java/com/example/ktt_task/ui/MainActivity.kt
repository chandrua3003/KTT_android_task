package com.example.ktt_task.ui

import android.Manifest
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.PopupMenu
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.view.isVisible
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.ktt_task.R
import com.example.ktt_task.common.BaseActivity
import com.example.ktt_task.data.LocationRepository
import com.example.ktt_task.data.SessionManager
import com.example.ktt_task.data.UserRepository
import com.example.ktt_task.databinding.ActivityMainBinding
import com.example.ktt_task.location.LocationScheduler
import com.example.ktt_task.ui.map.MapActivity
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : BaseActivity<ActivityMainBinding>(ActivityMainBinding::inflate) {

    @Inject
    lateinit var session: SessionManager

    @Inject
    lateinit var locationRepository: LocationRepository

    @Inject
    lateinit var userRepository: UserRepository

    private val adapter = LocationAdapter { openMap(it.id) }

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val userId = session.currentUserId
        if (userId == null) {
            startActivity(Intent(this, ChooseAccountActivity::class.java))
            finish()
            return
        }

        binding.btnAccount.text = userRepository.getById(userId)
            ?.name?.trim()?.firstOrNull()?.uppercase().orEmpty()
        binding.btnAccount.setOnClickListener { showAccountMenu(it) }

        binding.rvLocations.layoutManager = LinearLayoutManager(this)
        binding.rvLocations.adapter = adapter
        binding.btnPlayback.setOnClickListener { openMap(null) }

        requestPermissions()
        LocationScheduler.schedule(applicationContext)
        observeLocations(userId)
    }

    private fun observeLocations(userId: String) {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                locationRepository.observe(userId).collectLatest { points ->
                    val items = points.map {
                        LocationItem(it.id.toHexString(), it.latitude, it.longitude, it.timestamp)
                    }
                    binding.tvEmpty.isVisible = items.isEmpty()
                    adapter.submitList(items)
                }
            }
        }
    }

    private fun openMap(pointId: String?) {
        startActivity(
            Intent(this, MapActivity::class.java)
                .putExtra(MapActivity.EXTRA_POINT_ID, pointId)
        )
    }

    private fun requestPermissions() {
        val permissions = mutableListOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissions.add(Manifest.permission.POST_NOTIFICATIONS)
        }
        permissionLauncher.launch(permissions.toTypedArray())
    }

    private fun showAccountMenu(anchor: View) {
        PopupMenu(this, anchor).apply {
            menuInflater.inflate(R.menu.menu_main, menu)
            setOnMenuItemClickListener { item ->
                when (item.itemId) {
                    R.id.action_switch -> {
                        startActivity(Intent(this@MainActivity, ChooseAccountActivity::class.java))
                        true
                    }

                    R.id.action_signout -> {
                        session.signOut()
                        LocationScheduler.cancel(applicationContext)
                        startActivity(
                            Intent(this@MainActivity, ChooseAccountActivity::class.java)
                                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                        )
                        finish()
                        true
                    }

                    else -> false
                }
            }
            show()
        }
    }
}
