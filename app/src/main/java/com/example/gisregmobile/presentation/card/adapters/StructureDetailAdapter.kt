package com.example.gisregmobile.presentation.card.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.gisregmobile.R
import com.example.gisregmobile.data.local.StructureEntity
import com.example.gisregmobile.databinding.ItemStructureBinding
import java.io.File

/**
 * Адаптер для списка сооружений на карточке
 */
class StructureAdapter(
    private val onEditClick: (StructureEntity) -> Unit,
    private val onDeleteClick: (StructureEntity) -> Unit,
    private val onPhotoClick: (String?) -> Unit
) : ListAdapter<StructureEntity, StructureAdapter.StructureViewHolder>(StructureDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): StructureViewHolder {
        val binding = ItemStructureBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return StructureViewHolder(binding)
    }

    override fun onBindViewHolder(holder: StructureViewHolder, position: Int) {
        holder.bind(getItem(position), position + 1)
    }

    inner class StructureViewHolder(
        private val binding: ItemStructureBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(structure: StructureEntity, number: Int) {
            // Номер сооружения
            binding.tvStructureNumber.text = "Сооружение #$number"

            // Фото
            if (structure.photoPath != null && File(structure.photoPath).exists()) {
                Glide.with(binding.ivStructurePhoto.context)
                    .load(File(structure.photoPath))
                    .centerCrop()
                    .into(binding.ivStructurePhoto)
            } else {
                binding.ivStructurePhoto.setImageResource(R.drawable.ic_placeholder_photo)
            }

            binding.ivStructurePhoto.setOnClickListener {
                onPhotoClick(structure.photoPath)
            }

            // Данные о человеке
            val personText = buildString {
                if (!structure.surname.isNullOrBlank()) {
                    append(structure.surname)
                }
                if (!structure.firstName.isNullOrBlank()) {
                    if (isNotBlank()) append(" ")
                    append(structure.firstName)
                }
                if (!structure.patronymic.isNullOrBlank()) {
                    if (isNotBlank()) append(" ")
                    append(structure.patronymic)
                }
            }

            binding.tvPersonName.text = if (personText.isNotBlank()) personText else "Не указано"

            // Даты
            val datesText = buildString {
                if (!structure.birthDate.isNullOrBlank()) {
                    append("Род.: ${structure.birthDate}")
                }
                if (!structure.deathDate.isNullOrBlank()) {
                    if (isNotBlank()) append("\n")
                    append("Умер: ${structure.deathDate}")
                }
            }

            binding.tvDates.text = if (datesText.isNotBlank()) datesText else "Даты не указаны"

            // Кнопки действий
            binding.btnEdit.setOnClickListener {
                onEditClick(structure)
            }

            binding.btnDelete.setOnClickListener {
                onDeleteClick(structure)
            }
        }
    }

    /**
     * DiffUtil для сравнения сооружений
     */
    class StructureDiffCallback : DiffUtil.ItemCallback<StructureEntity>() {
        override fun areItemsTheSame(oldItem: StructureEntity, newItem: StructureEntity): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: StructureEntity, newItem: StructureEntity): Boolean {
            return oldItem == newItem
        }
    }
}