package com.aibima.browser

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.aibima.browser.data.LinkEntity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class LinkAdapter(
    private val onItemClick: (LinkEntity) -> Unit,
    private val onItemLongClick: (LinkEntity) -> Boolean,
    private val onDeleteClick: (LinkEntity) -> Unit
) : ListAdapter<LinkEntity, LinkAdapter.LinkViewHolder>(LinkDiffCallback()) {
    
    private val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LinkViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_link, parent, false)
        return LinkViewHolder(view)
    }
    
    override fun onBindViewHolder(holder: LinkViewHolder, position: Int) {
        val link = getItem(position)
        holder.bind(link, position)
    }
    
    inner class LinkViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val titleText: TextView = itemView.findViewById(R.id.titleText)
        private val urlText: TextView = itemView.findViewById(R.id.urlText)
        private val sourceText: TextView = itemView.findViewById(R.id.sourceText)
        private val dateText: TextView = itemView.findViewById(R.id.dateText)
        private val deleteBtn: ImageButton = itemView.findViewById(R.id.deleteBtn)
        private var currentPosition: Int = -1
        
        init {
            itemView.setOnClickListener {
                if (currentPosition != -1) {
                    onItemClick(getItem(currentPosition))
                }
            }
            
            itemView.setOnLongClickListener {
                if (currentPosition != -1) {
                    onItemLongClick(getItem(currentPosition))
                } else {
                    false
                }
            }
            
            deleteBtn.setOnClickListener {
                if (currentPosition != -1) {
                    onDeleteClick(getItem(currentPosition))
                }
            }
        }
        
        fun bind(link: LinkEntity, position: Int) {
            currentPosition = position
            titleText.text = if (link.title.isNotEmpty()) link.title else "无标题"
            urlText.text = link.url
            dateText.text = dateFormat.format(Date(link.addTime))
            
            if (link.sourceApp.isNotEmpty()) {
                sourceText.visibility = View.VISIBLE
                sourceText.text = "来源: ${link.sourceApp}"
            } else {
                sourceText.visibility = View.GONE
            }
        }
    }
    
    class LinkDiffCallback : DiffUtil.ItemCallback<LinkEntity>() {
        override fun areItemsTheSame(oldItem: LinkEntity, newItem: LinkEntity): Boolean {
            return oldItem.id == newItem.id
        }
        
        override fun areContentsTheSame(oldItem: LinkEntity, newItem: LinkEntity): Boolean {
            return oldItem == newItem
        }
    }
}
