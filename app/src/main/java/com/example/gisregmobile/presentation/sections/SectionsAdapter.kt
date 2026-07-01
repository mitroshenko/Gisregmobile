package com.example.gisregmobile.presentation.sections

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.gisreg.databinding.ItemSectionBinding
import com.example.gisregmobile.data.local.SectionEntity

/**
 * Адаптер для списка секций
 */
class SectionsAdapter(
    private val onItemClick: (SectionEntity) -> Unit,
    private val onItemLongClick: (SectionEntity) -> Unit
) : ListAdapter<SectionEntity, SectionsAdapter.SectionViewHolder>(SectionDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SectionViewHolder {
        val binding = ItemSectionBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return SectionViewHolder(binding)
    }

    override fun onBindViewHolder(holder: SectionViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class SectionViewHolder(
        private val binding: ItemSectionBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        init {
            binding.root.setOnClickListener {
                val position = bindingAdapterPosition
                if (position != RecyclerView.NO_POSITION) {
                    onItemClick(getItem(position))
                }
            }

            binding.root.setOnLongClickListener {
                val position = bindingAdapterPosition
                if (position != RecyclerView.NO_POSITION) {
                    onItemLongClick(getItem(position))
                }
                true
            }
        }

        fun bind(section: SectionEntity) {
            binding.tvSectionName.text = section.name

            val countText = if (section.burialCount > 0) {
                "Захоронений: ${section.burialCount}"
            } else {
                "Нет захоронений"
            }
            binding.tvBurialCount.text = countText

            // Цветовая индикация
            val backgroundColor = when {
                section.burialCount == 0 -> "#FFF3E0" // Оранжевый - пустая
                section.burialCount > 50 -> "#E8F5E9" // Зелёный - много
                else -> "#FFFFFF" // Белый - нормально
            }
            binding.root.setCardBackgroundColor(Color.parseColor(backgroundColor))
        }
    }

    /**
     * DiffUtil для сравнения секций
     */
    class SectionDiffCallback : DiffUtil.ItemCallback<SectionEntity>() {
        override fun areItemsTheSame(oldItem: SectionEntity, newItem: SectionEntity): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: SectionEntity, newItem: SectionEntity): Boolean {
            return oldItem == newItem
        }
    }
}