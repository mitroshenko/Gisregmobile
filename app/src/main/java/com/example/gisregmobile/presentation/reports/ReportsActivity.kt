package com.example.gisregmobile.presentation.reports

import android.R
import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.gisreg.databinding.ActivityReportsBinding
import com.example.gisregmobile.data.local.SectionEntity
import com.example.gisregmobile.presentation.reports.ReportsViewModel.ReportType
import com.example.gisregmobile.presentation.reports.ReportsViewModel.ReportFormat
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

/**
 * Activity для генерации отчётов
 */
class ReportsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityReportsBinding
    private val viewModel: ReportsViewModel by viewModels()

    private val dateFormat = SimpleDateFormat("dd.MM.yyyy", Locale("ru"))
    private var sectionList: List<SectionEntity> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityReportsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupChipGroup()
        setupSectionDropdown()
        setupDatePickers()
        setupButtons()
        observeData()
    }

    /**
     * Настройка выбора типа отчёта
     */
    private fun setupChipGroup() {
        binding.chipGroupReportType.setOnCheckedChangeListener { _, checkedId ->
            when (checkedId) {
                binding.chipSection.id -> viewModel.setReportType(ReportType.SECTION)
                binding.chipCemetery.id -> viewModel.setReportType(ReportType.CEMETERY)
            }
        }

        // Показ/скрытие dropdown секции
        viewModel.reportType.observe(this) { type ->
            binding.tilSection.visibility =
                if (type == ReportType.SECTION) View.VISIBLE else View.GONE
        }
    }

    /**
     * Настройка dropdown для выбора секции
     */
    private fun setupSectionDropdown() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.sections.collect { sections ->
                    sectionList = sections
                    val names = sections.map { it.name }
                    val adapter = ArrayAdapter(
                        this@ReportsActivity,
                        R.layout.simple_dropdown_item_1line,
                        names
                    )
                    binding.actvSection.setAdapter(adapter)

                    binding.actvSection.setOnItemClickListener { _, _, position, _ ->
                        viewModel.setSelectedSection(sectionList[position])
                    }
                }
            }
        }
    }

    /**
     * Настройка выборщиков дат
     */
    private fun setupDatePickers() {
        binding.etDateFrom.setOnClickListener { showDatePicker(true) }
        binding.etDateTo.setOnClickListener { showDatePicker(false) }
    }

    /**
     * Показ диалога выбора даты
     */
    private fun showDatePicker(isFromDate: Boolean) {
        val calendar = Calendar.getInstance()
        DatePickerDialog(
            this,
            { _, year, month, day ->
                val selected = Calendar.getInstance().apply {
                    set(year, month, day, 0, 0, 0)
                }

                if (isFromDate) {
                    viewModel.setDateFrom(selected.timeInMillis)
                    binding.etDateFrom.setText(dateFormat.format(selected.time))
                } else {
                    viewModel.setDateTo(selected.timeInMillis)
                    binding.etDateTo.setText(dateFormat.format(selected.time))
                }
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    /**
     * Настройка кнопок
     */
    private fun setupButtons() {
        // Чекбоксы
        binding.cbIncludePhotos.setOnCheckedChangeListener { _, isChecked ->
            viewModel.toggleIncludePhotos()
        }

        binding.cbIncludeStructures.setOnCheckedChangeListener { _, isChecked ->
            viewModel.toggleIncludeStructures()
        }

        binding.cbOnlyMilitary.setOnCheckedChangeListener { _, isChecked ->
            viewModel.toggleOnlyMilitary()
        }

        // Предпросмотр
        binding.btnPreview.setOnClickListener {
            showPreview()
        }

        // Экспорт DOCX
        binding.btnExportDocx.setOnClickListener {
            viewModel.generateReport(ReportFormat.DOCX)
        }

        // Экспорт PDF
        binding.btnExportPdf.setOnClickListener {
            viewModel.generateReport(ReportFormat.PDF)
        }
    }

    /**
     * Наблюдение за данными
     */
    private fun observeData() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                // Состояние загрузки
                launch {
                    viewModel.isLoading.collect { isLoading ->
                        binding.progressBar.visibility =
                            if (isLoading) View.VISIBLE else View.GONE
                        binding.btnExportDocx.isEnabled = !isLoading
                        binding.btnExportPdf.isEnabled = !isLoading
                    }
                }

                // Результат генерации
                launch {
                    viewModel.reportResult.collect { result ->
                        result?.let {
                            when (it) {
                                is ReportsViewModel.ReportResult.Success -> {
                                    Toast.makeText(
                                        this@ReportsActivity,
                                        "Отчёт сохранён: ${it.filePath}",
                                        Toast.LENGTH_LONG
                                    ).show()
                                    openFile(it.filePath)
                                }
                                is ReportsViewModel.ReportResult.Error -> {
                                    Toast.makeText(
                                        this@ReportsActivity,
                                        it.message,
                                        Toast.LENGTH_LONG
                                    ).show()
                                }
                            }
                            viewModel.resetReportResult()
                        }
                    }
                }
            }
        }
    }

    /**
     * Показ предпросмотра отчёта
     */
    private fun showPreview() {
        // Показываем диалог с предпросмотром данных
        lifecycleScope.launch {
            val section = viewModel.selectedSection.value
            val burials = when (viewModel.reportType.value) {
                ReportType.SECTION -> {
                    if (section != null) {
                        // В реальном приложении загружаем из репозитория
                        emptyList()
                    } else {
                        emptyList()
                    }
                }
                ReportType.CEMETERY -> {
                    // Загружаем все захоронения
                    emptyList()
                }
            }

            val message = buildString {
                append("Тип отчёта: ${if (viewModel.reportType.value == ReportType.SECTION) "По секции" else "По кладбищу"}\n\n")
                if (section != null) {
                    append("Секция: ${section.name}\n")
                }
                append("Включить фото: ${if (viewModel.includePhotos.value) "Да" else "Нет"}\n")
                append("Включить сооружения: ${if (viewModel.includeStructures.value) "Да" else "Нет"}\n")
                append("Только воинские: ${if (viewModel.onlyMilitary.value) "Да" else "Нет"}\n")
            }

            AlertDialog.Builder(this@ReportsActivity)
                .setTitle("Предпросмотр")
                .setMessage(message)
                .setPositiveButton("OK", null)
                .show()
        }
    }

    /**
     * Открытие файла отчёта
     */
    private fun openFile(filePath: String) {
        val file = File(filePath)
        val uri = FileProvider.getUriForFile(
            this,
            "${packageName}.fileprovider",
            file
        )

        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, when {
                filePath.endsWith(".docx") -> "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
                filePath.endsWith(".pdf") -> "application/pdf"
                else -> "*/*"
            })
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        startActivity(Intent.createChooser(intent, "Открыть файл"))
    }
}