package com.example.ktt_task.ui.map

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.example.ktt_task.R
import com.example.ktt_task.common.BaseActivity
import com.example.ktt_task.data.LocationRepository
import com.example.ktt_task.data.SessionManager
import com.example.ktt_task.data.model.LocationPoint
import com.example.ktt_task.databinding.ActivityMapBinding
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.Marker
import com.google.android.gms.maps.model.MarkerOptions
import com.google.android.gms.maps.model.PolylineOptions
import com.google.android.gms.tasks.CancellationTokenSource
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

@AndroidEntryPoint
class MapActivity : BaseActivity<ActivityMapBinding>(ActivityMapBinding::inflate), OnMapReadyCallback {

    @Inject
    lateinit var session: SessionManager

    @Inject
    lateinit var locationRepository: LocationRepository

    private lateinit var map: GoogleMap
    private val points = mutableListOf<LocationPoint>()
    private val markers = HashMap<String, Marker>()
    private val timeFormat = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())

    private var playbackMarker: Marker? = null
    private var playbackJob: Job? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val mapFragment = supportFragmentManager
            .findFragmentById(R.id.mapFragment) as SupportMapFragment
        mapFragment.getMapAsync(this)

        binding.btnPlayback.setOnClickListener { startPlayback() }
    }

    override fun onMapReady(googleMap: GoogleMap) {
        map = googleMap
        map.uiSettings.isZoomControlsEnabled = true
        map.setInfoWindowAdapter(InfoWindowAdapter())
        enableMyLocation()

        val userId = session.currentUserId ?: run { finish(); return }
        points.addAll(locationRepository.history(userId))
        if (points.isNotEmpty()) drawHistory() else binding.btnPlayback.isEnabled = false

        val selected = intent.getStringExtra(EXTRA_POINT_ID)?.let { markers[it] }
        if (selected != null) {
            map.moveCamera(CameraUpdateFactory.newLatLngZoom(selected.position, 16f))
            selected.showInfoWindow()
        } else {
            moveToCurrentLocation()
        }
    }

    @SuppressLint("MissingPermission")
    private fun enableMyLocation() {
        if (hasLocationPermission()) map.isMyLocationEnabled = true
    }

    @SuppressLint("MissingPermission")
    private fun moveToCurrentLocation() {
        if (!hasLocationPermission()) return
        LocationServices.getFusedLocationProviderClient(this)
            .getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, CancellationTokenSource().token)
            .addOnSuccessListener { location ->
                location ?: return@addOnSuccessListener
                map.animateCamera(
                    CameraUpdateFactory.newLatLngZoom(LatLng(location.latitude, location.longitude), 15f)
                )
            }
    }

    private fun hasLocationPermission() = ContextCompat.checkSelfPermission(
        this, Manifest.permission.ACCESS_FINE_LOCATION
    ) == PackageManager.PERMISSION_GRANTED

    private fun drawHistory() {
        val route = PolylineOptions().width(8f).color(0xFF3B82F6.toInt())
        points.forEach { point ->
            val pos = LatLng(point.latitude, point.longitude)
            route.add(pos)
            map.addMarker(
                MarkerOptions()
                    .position(pos)
                    .title(timeFormat.format(Date(point.timestamp)))
                    .snippet(coordinates(point))
            )?.let { markers[point.id.toHexString()] = it }
        }
        map.addPolyline(route)
    }

    private fun startPlayback() {
        if (points.size < 2) return
        playbackJob?.cancel()
        playbackJob = lifecycleScope.launch {
            val start = LatLng(points.first().latitude, points.first().longitude)
            playbackMarker?.remove()
            playbackMarker = map.addMarker(
                MarkerOptions()
                    .position(start)
                    .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_AZURE))
            )
            map.animateCamera(CameraUpdateFactory.newLatLngZoom(start, 15f))

            for (i in 0 until points.size - 1) {
                animateBetween(
                    LatLng(points[i].latitude, points[i].longitude),
                    LatLng(points[i + 1].latitude, points[i + 1].longitude)
                )
            }
        }
    }

    private suspend fun animateBetween(from: LatLng, to: LatLng) {
        val steps = 60
        repeat(steps + 1) { step ->
            val t = step / steps.toFloat()
            val pos = LatLng(
                from.latitude + (to.latitude - from.latitude) * t,
                from.longitude + (to.longitude - from.longitude) * t
            )
            playbackMarker?.position = pos
            map.moveCamera(CameraUpdateFactory.newLatLng(pos))
            delay(25)
        }
    }

    private fun coordinates(point: LocationPoint) =
        String.format(Locale.getDefault(), "%.5f, %.5f", point.latitude, point.longitude)

    private inner class InfoWindowAdapter : GoogleMap.InfoWindowAdapter {
        private val content = layoutInflater.inflate(R.layout.info_window, null)

        override fun getInfoContents(marker: Marker): View? = null

        override fun getInfoWindow(marker: Marker): View {
            content.findViewById<TextView>(R.id.tvTime).text = marker.title
            content.findViewById<TextView>(R.id.tvCoordinates).text = marker.snippet
            return content
        }
    }

    companion object {
        const val EXTRA_POINT_ID = "point_id"
    }
}
