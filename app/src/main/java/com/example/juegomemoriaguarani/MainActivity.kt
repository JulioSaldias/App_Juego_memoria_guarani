package com.example.juegomemoriaguarani

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.juegomemoriaguarani.adapter.CardAdapter
import com.example.juegomemoriaguarani.adapter.CardClickListener
import com.example.juegomemoriaguarani.viewmodel.GameViewModel
import com.example.juegomemoriaguarani.viewmodel.GameViewModelFactory

class MainActivity : AppCompatActivity(), CardClickListener {

    // Inicializa el ViewModel usando el Factory
    private val viewModel: GameViewModel by viewModels {
        GameViewModelFactory(applicationContext)
    }

    private lateinit var recyclerView: RecyclerView
    private lateinit var cardAdapter: CardAdapter
    private lateinit var movesCounterText: TextView
    private lateinit var timeCounterText: TextView
    private lateinit var resetButton: Button
    private lateinit var bestScoreText: TextView // Nuevo TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Asignación de vistas de control
        recyclerView = findViewById(R.id.card_recycler_view)
        movesCounterText = findViewById(R.id.moves_counter_text)
        timeCounterText = findViewById(R.id.time_counter_text)
        resetButton = findViewById(R.id.reset_button)
        bestScoreText = findViewById(R.id.best_score_text) // Nueva asignación

        setupRecyclerView()
        setupListeners()
        observeViewModel()
    }

    private fun setupRecyclerView() {
        cardAdapter = CardAdapter(emptyList(), this)
        val layoutManager = GridLayoutManager(this, 4)
        recyclerView.layoutManager = layoutManager
        recyclerView.adapter = cardAdapter
    }

    private fun setupListeners() {
        resetButton.setOnClickListener {
            viewModel.resetGame()
        }
    }

    private fun observeViewModel() {
        viewModel.cards.observe(this) { cards ->
            cardAdapter.updateCards(cards)
        }

        viewModel.moves.observe(this) { moves ->
            movesCounterText.text = "Movimientos: $moves"
        }

        viewModel.time.observe(this) { time ->
            timeCounterText.text = "Tiempo: ${time}s"
        }

        // Nuevo: Observar el mejor resultado (puntuación)
        viewModel.bestScore.observe(this) { score ->
            bestScoreText.text = formatBestScore(score)
        }

        // Observa si el juego ha terminado
        viewModel.isGameOver.observe(this) { isGameOver ->
            if (isGameOver) {
                showGameOverDialog()
            }
        }
    }

    private fun formatBestScore(score: Long): String {
        return if (score == Long.MAX_VALUE) {
            "Mejor Puntuación: N/A"
        } else {
            "Mejor Puntuación: $score"
        }
    }

    private fun showGameOverDialog() {
        val moves = viewModel.moves.value ?: 0
        val time = viewModel.time.value ?: 0L
        val finalScore = time * moves.toLong()
        val bestScore = viewModel.bestScore.value ?: Long.MAX_VALUE

        val newRecordMessage = if (finalScore < bestScore) {
            "\n¡NUEVO RÉCORD! Tu puntuación es ${finalScore}."
        } else {
            ""
        }

        val message = "¡Felicidades! Completaste el juego de la Memoria Guaraní.\n" +
                "Tiempo total: ${time} segundos\n" +
                "Movimientos: ${moves}" +
                newRecordMessage

        AlertDialog.Builder(this)
            .setTitle("🎉 ¡Juego Acabado! 🎉")
            .setMessage(message)
            .setPositiveButton("Jugar de Nuevo") { _, _ ->
                viewModel.resetGame()
            }
            .setNegativeButton("Cerrar") { dialog, _ ->
                dialog.dismiss()
            }
            .setCancelable(false)
            .show()
    }

    override fun onCardClick(position: Int) {
        viewModel.onCardClicked(position)
    }
}