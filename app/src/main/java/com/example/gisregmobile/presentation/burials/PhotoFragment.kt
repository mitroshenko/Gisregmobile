package com.example.gisregmobile.presentation.burials

import android.R
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.bumptech.glide.Glide
import com.example.gisreg.databinding.FragmentPhotoBinding
import com.example.gisregmobile.data.local.StructureEntity
import com.example.gisregmobile.data.local.database.entity.BurialEntity
import java.io.File

/**
 * Фрагмент для отображения фотографий захоронения (левая половина экрана)
 * Вертикальная прокрутка, фото по ширине фрагмента
 */
class PhotoFragment : Fragment() {

    private var _binding: FragmentPhotoBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPhotoBinding.inflate(inflater, container, false)
        return binding.root
    }

    /**
     * Отображение фотографий выбранного захоронения
     * Вызывается из SearchBurialActivity при выборе карточки
     */
    fun displayPhotos(burial: BurialEntity, structures: List<StructureEntity>) {
        // Скрываем заглушку
        binding.tvNoPhoto.visibility = View.GONE

        // Очищаем контейнер перед добавлением новых фото
        binding.llPhotoContainer.removeAllViews()

        val context = requireContext()
        val containerWidth = binding.llPhotoContainer.width

        // === Основное фото ===
        addPhotoSection("Основное фото", burial.mainPhotoPath, containerWidth)

        // === Фото справа ===
        addPhotoSection("Фото с правого угла", burial.rightPhotoPath, containerWidth)

        // === Фото слева ===
        addPhotoSection("Фото с левого угла", burial.leftPhotoPath, containerWidth)

        // === Фото сооружений ===
        structures.forEachIndexed { index, structure ->
            // Фото сооружения
            addPhotoSection(
                "Фото сооружения №${index + 1}",
                structure.structurePhotoPath,
                containerWidth
            )
            // Фото таблички сооружения
            addPhotoSection(
                "Фото надписи сооружения №${index + 1}",
                structure.platePhotoPath,
                containerWidth
            )
        }
    }

    /**
     * Добавление блока с подписью и фото в контейнер
     */
    private fun addPhotoSection(label: String, photoPath: String?, containerWidth: Int) {
        val context = requireContext()

        // Заголовок фото
        val tvLabel = TextView(context).apply {
            text = label
            textSize = 14f
            setTextColor(Color.parseColor("#424242"))
            setPadding(0, 12, 0, 4)
        }
        binding.llPhotoContainer.addView(tvLabel)

        // ImageView для фото
        val ivPhoto = ImageView(context).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,  // По ширине фрагмента
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                setMargins(0, 0, 0, 8)
            }
            scaleType = ImageView.ScaleType.CENTER_CROP
            adjustViewBounds = true
        }

        // Загрузка фото через Glide
        if (photoPath != null && File(photoPath).exists()) {
            Glide.with(this)
                .load(File(photoPath))
                .into(ivPhoto)
        } else {
            // Фото отсутствует - показываем заглушку
            ivPhoto.setImageResource(R.color.darker_gray)
            ivPhoto.layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                200  // Высота заглушки
            )
        }

        binding.llPhotoContainer.addView(ivPhoto)
    }

    /**
     * Сброс отображения
     */
    fun clearPhotos() {
        binding.llPhotoContainer.removeAllViews()
        binding.tvNoPhoto.visibility = View.VISIBLE
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}