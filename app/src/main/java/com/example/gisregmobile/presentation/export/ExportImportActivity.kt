package com.example.gisregmobile.presentation.export

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Activity для экспорта и импорта данных
 */
@AndroidEntryPoint
class ExportImportActivity : AppCompatActivity() {

    private lateinit var binding: ActivityExportImportBinding
    private val viewModel: ExportImportViewModel by viewModels()

    private val exportLauncher = registerForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        uri?.let {
            lifecycleScope.launch {
                val success = viewModel.exportToJson(this@ExportImportActivity, uri)
                if (success) {
                    Toast.makeText(this@ExportImportActivity, "Экспорт завершён", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private val importLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        uri?.let {
            lifecycleScope.launch {
                val success = viewModel.importFromJson(this@ExportImportActivity, uri)
                if (success) {
                    Toast.makeText(this@ExportImportActivity, "Импорт завершён", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityExportImportBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()
        setupButtons()
        observeData()
    }

    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener {
            finish()
        }
    }

    private fun setupButtons() {
        binding.btnExport.setOnClickListener {
            val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
            exportLauncher.launch("burials_export_$timestamp.json")
        }

        binding.btnImport.setOnClickListener {
            importLauncher.launch(arrayOf("application/json"))
        }
    }

    private fun observeData() {
        lifecycleScope.launch {
            viewModel.isExporting.collect { isExporting ->
                binding.btnExport.isEnabled = !isExporting
                binding.progressExport.visibility = if (isExporting) View.VISIBLE else View.GONE
            }
        }

        lifecycleScope.launch {
            viewModel.isImporting.collect { isImporting ->
                binding.btnImport.isEnabled = !isImporting
                binding.progressImport.visibility = if (isImporting) View.VISIBLE else View.GONE
            }
        }

        lifecycleScope.launch {
            viewModel.message.collect { message ->
                message?.let {
                    Toast.makeText(this@ExportImportActivity, it, Toast.LENGTH_LONG).show()
                    viewModel.clearMessage()
                }
            }
        }
    }
}