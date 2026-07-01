package com.example.gisregmobile.presentation.info.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.gisreg.R
import com.example.gisreg.databinding.ItemStructureInfoBinding
import com.example.gisregmobile.data.local.StructureEntity
import java.io.File

/**
 * Адаптер для просмотра сооружений (только чтение)
 */
class StructureInfoAdapter : ListAdapter<StructureEntity, StructureInfoAdapter.StructureViewHolder>(StructureDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): StructureViewHolder {
        val binding = ItemStructureInfoBinding.inflate(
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
        private val binding: ItemStructureInfoBinding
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

            // ФИО
            val fio = buildString {
                if (!structure.surname.isNullOrBlank()) append(structure.surname)
                if (!structure.firstName.isNullOrBlank()) {
                    if (isNotBlank()) append(" ")
                    append(structure.firstName)
                }
                if (!structure.patronymic.isNullOrBlank()) {
                    if (isNotBlank()) append(" ")
                    append(structure.patronymic)
                }
            }
            binding.tvPersonName.text = if (fio.isNotBlank()) fio else "Не указано"

            // Даты
            val dates = mutableListOf<String>()
            if (!structure.birthDate.isNullOrBlank()) dates.add("Род.: ${structure.birthDate}")
            if (!structure.deathDate.isNullOrBlank()) dates.add("Умер: ${structure.deathDate}")
            binding.tvDates.text = if (dates.isNotEmpty()) dates.joinToString("\n") else "Даты не указаны"
        }
    }

    class StructureDiffCallback : DiffUtil.ItemCallback<StructureEntity>() {
        override fun areItemsTheSame(oldItem: StructureEntity, newItem: StructureEntity): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: StructureEntity, newItem: StructureEntity): Boolean {
            return oldItem == newItem
        }
    }
}