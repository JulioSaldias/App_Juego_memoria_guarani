package com.example.juegomemoriaguarani.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.juegomemoriaguarani.R
import com.example.juegomemoriaguarani.model.GuaraniCard

/**
 * Interface para manejar los clics de la tarjeta en la Activity/ViewModel.
 */
interface CardClickListener {
    fun onCardClick(position: Int)
}

class CardAdapter(
    private var cards: List<GuaraniCard>,
    private val listener: CardClickListener
) : RecyclerView.Adapter<CardAdapter.CardViewHolder>() {

    fun updateCards(newCards: List<GuaraniCard>) {
        cards = newCards
        // Utilizamos notifyDataSetChanged para refrescar la vista completamente tras el cambio de estado.
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CardViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_card, parent, false)
        return CardViewHolder(view)
    }

    override fun onBindViewHolder(holder: CardViewHolder, position: Int) {
        holder.bind(cards[position], position, listener)
    }

    override fun getItemCount(): Int = cards.size

    class CardViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val contentView: TextView = itemView.findViewById(R.id.card_content_text)
        private val backView: View = itemView.findViewById(R.id.card_back_view)
        private val backText: TextView = itemView.findViewById(R.id.card_back_text)

        fun bind(card: GuaraniCard, position: Int, listener: CardClickListener) {

            contentView.text = card.displayContent

            // Determinar si la tarjeta debe mostrar el contenido o el dorso
            val showContent = card.isFlipped || card.isMatched

            contentView.visibility = if (showContent) View.VISIBLE else View.INVISIBLE
            backView.visibility = if (showContent) View.INVISIBLE else View.VISIBLE
            backText.visibility = if (showContent) View.INVISIBLE else View.VISIBLE

            // Atenuar la tarjeta si ya ha sido matcheada
            itemView.alpha = if (card.isMatched) 0.5f else 1.0f

            // Manejar el clic
            itemView.setOnClickListener {
                if (!card.isMatched) { // Solo si no está ya emparejada
                    listener.onCardClick(position)
                }
            }
        }
    }
}
