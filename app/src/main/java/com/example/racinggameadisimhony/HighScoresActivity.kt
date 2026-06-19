package com.example.racinggameadisimhony

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity

class HighScoresActivity : AppCompatActivity() {

    private lateinit var scoresFragment: ScoresFragment
    private lateinit var mapFragment: MapFragment

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_high_scores)

        if (savedInstanceState == null) {
            scoresFragment = ScoresFragment()
            mapFragment = MapFragment()
            supportFragmentManager.beginTransaction()
                .add(R.id.scores_container, scoresFragment)
                .add(R.id.map_container, mapFragment)
                .commit()
        } else {
            scoresFragment = supportFragmentManager
                .findFragmentById(R.id.scores_container) as ScoresFragment
            mapFragment = supportFragmentManager
                .findFragmentById(R.id.map_container) as MapFragment
        }
    }

    /** Called by ScoresFragment when the user taps a row. */
    fun onScoreSelected(entry: ScoreEntry) {
        mapFragment.focusOnScore(entry)
    }
}