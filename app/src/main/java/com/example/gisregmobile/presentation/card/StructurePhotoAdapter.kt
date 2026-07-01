package com.example.gisregmobile.presentation.card

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.gisreg.R
import com.example.gisregmobile.data.local.StructureEntity
import java.io.File

/**
 * Адаптер для горизонтального RecyclerView сооружений на экране PhotoAddFragment
 * Каждый элемент содержит: номер сооружения, фото сооружения, фото таблички
 */
class StructurePhotoAdapter(
    private val onStructurePhotoClick: (Int) -> Unit,
    private val onPlatePhotoClick: (Int) -> Unit,
    private val onCopyPrevClick: (Int) -> Unit
) : RecyclerView.Adapter<StructurePhotoAdapter.StructureViewHolder>() {

    private var structures: List<StructureEntity> = emptyList()

    /**
     * Обновление списка сооружений
     */
    fun submitList(newStructures: List<StructureEntity>) {
        structures = newStructures
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): StructureViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_structure_photo, parent, false)
        return StructureViewHolder(view)
    }

    override fun onBindViewHolder(holder: StructureViewHolder, position: Int) {
        val structure = structures[position]
        holder.bind(structure, position)
    }

    override fun getItemCount(): Int = structures.size

    inner class StructureViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {

        private val tvNumber: TextView = itemView.findViewById(R.id.tvStructureNumber)
        private val btnStructurePhoto: ImageButton = itemView.findViewById(R.id.btnStructurePhoto)
        private val ivStructurePhoto: ImageView = itemView.findViewById(R.id.ivStructurePhoto)
        private val btnPlatePhoto: ImageButton = itemView.findViewById(R.id.btnPlatePhoto)
        private val ivPlatePhoto: ImageView = itemView.findViewById(R.id.ivPlatePhoto)

        fun bind(structure: StructureEntity, position: Int) {
            // Номер сооружения
            tvNumber.text = "№${position + 1}"

            // Фото сооружения
            if (structure.structurePhotoPath != null && File(structure.structurePhotoPath).exists()) {
                btnStructurePhoto.visibility = View.GONE
                ivStructurePhoto.visibility = View.VISIBLE
                Glide.with(itemView.context)
                    .load(File(structure.structurePhotoPath))
                    .centerCrop()
                    .into(ivStructurePhoto)
            } else {
                btnStructurePhoto.visibility = View.VISIBLE
                ivStructurePhoto.visibility = View.GONE
            }

            // Фото таблички
            if (structure.platePhotoPath != null && File(structure.platePhotoPath).exists()) {
                btnPlatePhoto.visibility = View.GONE
                ivPlatePhoto.visibility = View.VISIBLE
                Glide.with(itemView.context)
                    .load(File(structure.platePhotoPath))
                    .centerCrop()
                    .into(ivPlatePhoto)
            } else {
                btnPlatePhoto.visibility = View.VISIBLE
                ivPlatePhoto.visibility = View.GONE
            }

            // Слушатели нажатий
            btnStructurePhoto.setOnClickListener { onStructurePhotoClick(position) }
            ivStructurePhoto.setOnClickListener { onStructurePhotoClick(position) }
            btnPlatePhoto.setOnClickListener { onPlatePhotoClick(position) }
            ivPlatePhoto.setOnClickListener { onPlatePhotoClick(position) }
        }
    }
}