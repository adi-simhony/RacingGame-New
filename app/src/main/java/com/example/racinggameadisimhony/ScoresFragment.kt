package com.example.racinggameadisimhony

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class ScoresFragment : Fragment() {

    private lateinit var recyclerView: RecyclerView

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_scores, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        recyclerView = view.findViewById(R.id.rv_scores)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        loadScores()
    }

    fun loadScores() {
        val scores = ScoreManager.getScores(requireContext())
        recyclerView.adapter = ScoreAdapter(scores) { entry ->
            (activity as? HighScoresActivity)?.onScoreSelected(entry)
        }
    }

    override fun onResume() {
        super.onResume()
        if (::recyclerView.isInitialized) loadScores()
    }
}