package com.example.gisregmobile.presentation.burials

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.gisreg.R
import com.example.gisreg.databinding.ItemBurialBinding
import com.example.gisregmobile.data.local.database.entity.BurialEntity
import java.io.File
import java.text.SimpleDateFormat
import java.util.Locale

/**
 * Адаптер для списка захоронений
 */
class BurialsAdapter(
    private val onItemClick: (BurialEntity) -> Unit,
    private val onItemLongClick: (BurialEntity) -> Unit
) : ListAdapter<BurialEntity, BurialsAdapter.BurialViewHolder>(BurialDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BurialViewHolder {
        val binding = ItemBurialBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return BurialViewHolder(binding)
    }

    override fun onBindViewHolder(holder: BurialViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class BurialViewHolder(
        private val binding: ItemBurialBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        private val dateFormat = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())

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

        fun bind(burial: BurialEntity) {
            // Основное фото
            if (burial.mainPhotoPath != null && File(burial.mainPhotoPath).exists()) {
                Glide.with(binding.ivPhoto.context)
                    .load(File(burial.mainPhotoPath))
                    .centerCrop()
                    .into(binding.ivPhoto)
            } else {
                binding.ivPhoto.setImageResource(R.drawable.ic_placeholder_photo)
            }

            // Ряд и место
            binding.tvRowPlace.text = "Ряд: ${burial.rowNumber}, Место: ${burial.placeNumber}"

            // Тип захоронения
            val typeText = when (burial.burialType) {
                "ordinary" -> "Обычное"
                "military" -> "Воинское"
                "famous" -> "Известного человека"
                "family" -> "Семейное"
                else -> burial.burialType
            }
            binding.tvBurialType.text = typeText

            // Дополнительная информация
            val infoList = mutableListOf<String>()
            if (burial.isCared) infoList.add("Ухоженное")
            if (burial.hasFence) infoList.add("Ограда")
            if (!burial.size.isNullOrBlank()) infoList.add("Размер: ${burial.size}")

            binding.tvAdditionalInfo.text = infoList.joinToString(" • ")

            // Дата создания
            binding.tvCreatedDate.text = dateFormat.format(burial.timestamp)

            // Цветовая индикация по типу
            val iconRes = when (burial.burialType) {
                "military" -> R.drawable.ic_military
                "famous" -> R.drawable.ic_famous
                "family" -> R.drawable.ic_family
                else -> R.drawable.ic_ordinary
            }
            binding.ivTypeIcon.setImageResource(iconRes)
        }
    }

    /**
     * DiffUtil для сравнения захоронений
     */
    class BurialDiffCallback : DiffUtil.ItemCallback<BurialEntity>() {
        override fun areItemsTheSame(oldItem: BurialEntity, newItem: BurialEntity): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: BurialEntity, newItem: BurialEntity): Boolean {
            return oldItem == newItem
        }
    }
}