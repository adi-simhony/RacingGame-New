package com.example.racinggameadisimhony

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker

class MapFragment : Fragment() {

    private lateinit var mapView: MapView

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        Configuration.getInstance().userAgentValue = requireContext().packageName
        mapView = MapView(requireContext())
        mapView.setTileSource(TileSourceFactory.MAPNIK)
        mapView.setMultiTouchControls(true)
        return mapView
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        mapView.controller.setZoom(3.0)
        mapView.controller.setCenter(GeoPoint(30.0, 20.0))
        showAllMarkers()
    }

    /** Place a marker for every score that has a valid location. */
    fun showAllMarkers() {
        mapView.overlays.clear()
        ScoreManager.getScores(requireContext()).forEach { entry ->
            if (entry.latitude != 0.0 || entry.longitude != 0.0) {
                val marker = Marker(mapView)
                marker.position = GeoPoint(entry.latitude, entry.longitude)
                marker.title = entry.name
                marker.snippet = "Score: ${entry.score}"
                marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                mapView.overlays.add(marker)
            }
        }
        mapView.invalidate()
    }

    /** Called when the user taps a row in ScoresFragment. */
    fun focusOnScore(entry: ScoreEntry) {
        if (entry.latitude != 0.0 || entry.longitude != 0.0) {
            mapView.controller.animateTo(GeoPoint(entry.latitude, entry.longitude))
            mapView.controller.setZoom(12.0)
        }
    }

    override fun onResume() {
        super.onResume()
        mapView.onResume()
        showAllMarkers()
    }

    override fun onPause() {
        super.onPause()
        mapView.onPause()
    }
}