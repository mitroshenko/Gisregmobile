package com.example.gisregmobile.presentation.info

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.example.gisreg.R
import com.example.gisreg.databinding.ActivityInfoBinding
import com.example.gisregmobile.data.local.database.entity.BurialEntity
import com.example.gisregmobile.presentation.card.MainActivity
import com.example.gisregmobile.presentation.info.adapters.StructureInfoAdapter
import dagger.hilt.android.AndroidEntryPoint
import java.io.File
import java.text.SimpleDateFormat
import java.util.Locale

/**
 * Activity для просмотра информации о захоронении
 * Только для чтения, с возможностью редактирования через FAB
 */
@AndroidEntryPoint
class InfoActivity : AppCompatActivity() {

    private lateinit var binding: ActivityInfoBinding
    private val viewModel: InfoViewModel by viewModels()
    private lateinit var structureAdapter: StructureInfoAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityInfoBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        setupToolbar()
        setupFab()
        observeData()
    }

    /**
     * Настройка RecyclerView для сооружений
     */
    private fun setupRecyclerView() {
        structureAdapter = StructureInfoAdapter()
        binding.rvStructures.apply {
            layoutManager = LinearLayoutManager(this@InfoActivity)
            adapter = structureAdapter
        }
    }

    /**
     * Настройка Toolbar
     */
    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener {
            finish()
        }
    }

    /**
     * Настройка FAB для редактирования
     */
    private fun setupFab() {
        binding.fabEdit.setOnClickListener {
            val burial = viewModel.burial.value ?: return@setOnClickListener

            val intent = Intent(this, MainActivity::class.java).apply {
                putExtra("SECTION_ID", burial.sectionId)
                putExtra("SECTION_NAME", viewModel.sectionName.value)
                putExtra("IS_EDIT", true)
                putExtra("BURIAL_ID", burial.id)
            }
            startActivity(intent)
            finish()
        }
    }

    /**
     * Наблюдение за данными
     */
    private fun observeData() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                // Данные захоронения
                launch {
                    viewModel.burial.collect { burial ->
                        burial?.let { bindBurialData(it) }
                    }
                }

                // Сооружения
                launch {
                    viewModel.structures.collect { structures ->
                        structureAdapter.submitList(structures)

                        if (structures.isEmpty()) {
                            binding.rvStructures.visibility = View.GONE
                        } else {
                            binding.rvStructures.visibility = View.VISIBLE
                        }
                    }
                }
            }
        }
    }

    /**
     * Привязка данных захоронения к UI
     */
    private fun bindBurialData(burial: BurialEntity) {
        // Основное фото (в шапке)
        if (burial.mainPhotoPath != null && File(burial.mainPhotoPath).exists()) {
            Glide.with(this)
                .load(File(burial.mainPhotoPath))
                .centerCrop()
                .into(binding.ivMainPhoto)
        } else {
            binding.ivMainPhoto.setImageResource(R.drawable.ic_placeholder_photo)
        }

        // Миниатюры
        loadThumbnail(binding.ivMainThumb, burial.mainPhotoPath)
        loadThumbnail(binding.ivRightThumb, burial.rightPhotoPath)
        loadThumbnail(binding.ivLeftThumb, burial.leftPhotoPath)

        // Основная информация
        binding.tvRowPlace.text = "Ряд: ${burial.rowNumber}, Место: ${burial.placeNumber}"

        val typeText = when (burial.burialType) {
            "ordinary" -> "Обычное"
            "military" -> "Воинское"
            "famous" -> "Известного человека"
            "family" -> "Семейное"
            else -> burial.burialType
        }
        binding.tvBurialType.text = "Тип: $typeText"

        val caredText = if (burial.isCared) "Да" else "Нет"
        val fenceText = if (burial.hasFence) "Да" else "Нет"
        binding.tvCaredFence.text = "Ухоженное: $caredText | Ограда: $fenceText"

        if (!burial.size.isNullOrBlank()) {
            binding.tvSize.visibility = View.VISIBLE
            binding.tvSize.text = "Размер: ${burial.size} м"
        } else {
            binding.tvSize.visibility = View.GONE
        }

        // Дата создания
        val dateFormat = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())
        binding.tvCreatedDate.text = "Создано: ${dateFormat.format(burial.timestamp)}"
    }

    /**
     * Загрузка миниатюры
     */
    private fun loadThumbnail(imageView: ImageView, path: String?) {
        if (path != null && File(path).exists()) {
            Glide.with(this)
                .load(File(path))
                .centerCrop()
                .into(imageView)
        } else {
            imageView.setImageResource(R.drawable.ic_placeholder_photo)
        }
    }
}