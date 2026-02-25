package com.aibima.browser

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.aibima.browser.data.WordEntity
import com.aibima.browser.data.WordType
import java.util.*

class WordAdapter(
    private val onWordClick: (WordEntity) -> Unit,
    private val onPlayClick: (WordEntity) -> Unit
) : ListAdapter<WordEntity, WordAdapter.WordViewHolder>(WordDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): WordViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_word, parent, false)
        return WordViewHolder(view)
    }

    override fun onBindViewHolder(holder: WordViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class WordViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvWord: TextView = itemView.findViewById(R.id.tvWord)
        private val tvChinese: TextView = itemView.findViewById(R.id.tvChinese)
        private val tvType: TextView = itemView.findViewById(R.id.tvType)
        private val tvMeetCount: TextView = itemView.findViewById(R.id.tvMeetCount)
        private val btnPlay: ImageButton = itemView.findViewById(R.id.btnPlay)

        fun bind(word: WordEntity) {
            tvWord.text = word.word
            tvChinese.text = word.chinese
            tvMeetCount.text = "见面: ${word.meetCount}次"

            val (typeText, typeColor) = when (word.type) {
                WordType.IMPORTANT -> "重点" to 0xFFFF5722.toInt()
                WordType.EXCLUDED -> "排除" to 0xFF9E9E9E.toInt()
                WordType.NORMAL -> "普通" to 0xFF4CAF50.toInt()
            }
            tvType.text = typeText
            tvType.setTextColor(typeColor)

            itemView.setOnClickListener { onWordClick(word) }
            btnPlay.setOnClickListener { onPlayClick(word) }
        }
    }

    class WordDiffCallback : DiffUtil.ItemCallback<WordEntity>() {
        override fun areItemsTheSame(oldItem: WordEntity, newItem: WordEntity): Boolean {
            return oldItem.word == newItem.word
        }

        override fun areContentsTheSame(oldItem: WordEntity, newItem: WordEntity): Boolean {
            return oldItem == newItem
        }
    }
}
