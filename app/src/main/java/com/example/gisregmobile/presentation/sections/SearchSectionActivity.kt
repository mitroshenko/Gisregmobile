package com.example.gisregmobile.presentation.sections

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.addTextChangedListener
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.gisreg.databinding.ActivitySearchSectionBinding
import com.example.gisregmobile.presentation.burials.SearchBurialActivity
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

/**
 * Activity для поиска и управления секциями
 * Первый экран приложения (вертикальная ориентация)
 */
@AndroidEntryPoint
class SearchSectionActivity : AppCompatActivity() {

    // ViewBinding для доступа к элементам UI
    private lateinit var binding: ActivitySearchSectionBinding

    // ViewModel для управления данными
    private val viewModel: SearchSectionViewModel by viewModels()

    // Адаптер для RecyclerView
    private lateinit var adapter: SectionsAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Инициализация ViewBinding
        binding = ActivitySearchSectionBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Настройка RecyclerView
        setupRecyclerView()

        // Настройка слушателей
        setupListeners()

        // Наблюдение за данными
        observeData()
    }

    /**
     * Настройка RecyclerView с адаптером
     */
    private fun setupRecyclerView() {
        adapter = SectionsAdapter(
            onItemClick = { section ->
                // Переход к захоронениям секции
                val intent = Intent(this, SearchBurialActivity::class.java).apply {
                    putExtra("SECTION_ID", section.id)
                    putExtra("SECTION_NAME", section.name)
                }
                startActivity(intent)
            },
            onDeleteClick = { section ->
                // Удаление секции
                viewModel.deleteSection(section)
            }
        )

        binding.rvSections.adapter = adapter
    }

    /**
     * Настройка слушателей интерфейса
     */
    private fun setupListeners() {
        // Кнопка "Назад" - выход из приложения
        binding.btnBack.setOnClickListener {
            finish()
        }

        // Поле поиска - обновление при каждом символе
        binding.etSearch.addTextChangedListener { text ->
            viewModel.setSearchQuery(text?.toString() ?: "")
        }

        // Поле ввода новой секции - активация кнопки добавления
        binding.etNewSection.addTextChangedListener { text ->
            val isEnabled = !text.isNullOrBlank()
            binding.btnAddSection.isEnabled = isEnabled
            binding.btnAddSection.alpha = if (isEnabled) 1.0f else 0.5f
        }

        // Кнопка добавления секции
        binding.btnAddSection.setOnClickListener {
            val name = binding.etNewSection.text.toString()
            if (name.isNotBlank()) {
                viewModel.addSection(name)
            }
        }
    }

    /**
     * Наблюдение за изменениями данных
     */
    private fun observeData() {
        // Наблюдение за списком секций
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.sections.collect { sections ->
                    adapter.submitList(sections)

                    // Показ сообщения, если список пуст
                    binding.tvEmpty.visibility =
                        if (sections.isEmpty()) View.VISIBLE
                        else View.GONE
                }
            }
        }

        // Наблюдение за результатом добавления
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.addResult.collect { result ->
                    result?.let {
                        if (it.isSuccess) {
                            // Успешное добавление - очистка поля
                            binding.etNewSection.text?.clear()
                            Toast.makeText(
                                this@SearchSectionActivity,
                                "Секция добавлена",
                                Toast.LENGTH_SHORT
                            ).show()
                        } else {
                            // Ошибка - показ сообщения
                            Toast.makeText(
                                this@SearchSectionActivity,
                                "Такой сектор уже существует",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                        viewModel.resetAddResult()
                    }
                }
            }
        }
    }
}