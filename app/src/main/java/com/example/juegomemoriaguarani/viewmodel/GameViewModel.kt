package com.example.juegomemoriaguarani.viewmodel

import android.content.Context
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.juegomemoriaguarani.data.getInitialCards
import com.example.juegomemoriaguarani.model.GuaraniCard
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// Clave para guardar el mejor resultado en SharedPreferences
private const val PREFS_NAME = "GuaraniMemoryPrefs"
private const val KEY_BEST_SCORE = "best_score"

// Usaremos el producto (Tiempo * Movimientos) como puntuación, menor es mejor.
private const val DEFAULT_BEST_SCORE = Long.MAX_VALUE

class GameViewModel(private val context: Context) : ViewModel() {

    // --- LiveData del Juego ---
    private val _cards = MutableLiveData<List<GuaraniCard>>()
    val cards: LiveData<List<GuaraniCard>> = _cards

    private val _moves = MutableLiveData(0)
    val moves: LiveData<Int> = _moves

    private val _time = MutableLiveData(0L)
    val time: LiveData<Long> = _time

    private val _isGameOver = MutableLiveData(false)
    val isGameOver: LiveData<Boolean> = _isGameOver

    // LiveData del Mejor Resultado (High Score)
    private val _bestScore = MutableLiveData<Long>()
    val bestScore: LiveData<Long> = _bestScore

    // --- Lógica Interna ---
    private var cardsToCompare = mutableListOf<Int>()
    private var isProcessing = false
    private var timerJob: Job? = null
    private var gameStarted = false

    init {
        _cards.value = getInitialCards()
        loadBestScore() // Cargar el mejor resultado al inicio
    }

    // --- Lógica de Puntuación ---

    private fun loadBestScore() {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val score = prefs.getLong(KEY_BEST_SCORE, DEFAULT_BEST_SCORE)
        _bestScore.value = score
    }

    private fun saveBestScore(score: Long) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putLong(KEY_BEST_SCORE, score).apply()
        _bestScore.value = score
    }

    /**
     * Inicia el cronómetro del juego.
     */
    private fun startTimer() {
        if (timerJob == null) {
            timerJob = viewModelScope.launch {
                while (!_isGameOver.value!!) {
                    delay(1000L)
                    _time.value = (_time.value ?: 0L) + 1L
                }
            }
        }
    }

    fun onCardClicked(position: Int) {
        val currentCards = _cards.value ?: return

        if (_isGameOver.value == true || isProcessing || currentCards[position].isFlipped || currentCards[position].isMatched) {
            return
        }

        if (!gameStarted) {
            gameStarted = true
            startTimer()
        }

        val newCards = currentCards.toMutableList()
        newCards[position] = newCards[position].copy(isFlipped = true)
        _cards.value = newCards
        cardsToCompare.add(position)

        if (cardsToCompare.size == 2) {
            _moves.value = (_moves.value ?: 0) + 1

            isProcessing = true
            viewModelScope.launch {
                delay(1000)
                checkMatch(newCards)
                cardsToCompare.clear()
                isProcessing = false
            }
        }
    }

    private fun checkMatch(cardsList: MutableList<GuaraniCard>) {
        val pos1 = cardsToCompare[0]
        val pos2 = cardsToCompare[1]

        if (cardsList[pos1].matchId == cardsList[pos2].matchId) {
            cardsList[pos1] = cardsList[pos1].copy(isMatched = true)
            cardsList[pos2] = cardsList[pos2].copy(isMatched = true)

            checkIfGameOver(cardsList)
        } else {
            cardsList[pos1] = cardsList[pos1].copy(isFlipped = false)
            cardsList[pos2] = cardsList[pos2].copy(isFlipped = false)
        }

        _cards.value = cardsList.toList()
    }

    private fun checkIfGameOver(cardsList: List<GuaraniCard>) {
        if (cardsList.all { it.isMatched }) {
            _isGameOver.value = true
            timerJob?.cancel()

            val finalTime = _time.value ?: 1L
            val finalMoves = _moves.value ?: 1

            // Puntuación = Tiempo * Movimientos (menor es mejor)
            val finalScore = finalTime * finalMoves.toLong()

            val currentBestScore = _bestScore.value ?: DEFAULT_BEST_SCORE

            if (finalScore < currentBestScore) {
                saveBestScore(finalScore)
            }
        }
    }

    fun resetGame() {
        timerJob?.cancel()
        timerJob = null
        gameStarted = false
        _moves.value = 0
        _time.value = 0L
        _isGameOver.value = false
        _cards.value = getInitialCards()
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }
}

// Factory para inicializar GameViewModel con Context
class GameViewModelFactory(private val context: Context) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(GameViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return GameViewModel(context.applicationContext) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}