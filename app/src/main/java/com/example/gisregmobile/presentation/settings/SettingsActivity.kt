package com.example.gisregmobile.presentation.settings

import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.gisreg.databinding.ActivitySettingsBinding
import kotlinx.coroutines.launch

/**
 * Activity для настроек приложения
 */
class SettingsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySettingsBinding
    private val viewModel: SettingsViewModel by viewModels()

    // Регистрация обработчиков выбора файлов
    private val exportLauncher = registerForActivityResult(
        ActivityResultContracts.CreateDocument("application/x-sqlite3")
    ) { uri: Uri? ->
        uri?.let { viewModel.exportDatabase(it) }
    }

    private val importLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        uri?.let { viewModel.importDatabase(it) }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupServerSettings()
        setupPhotoSettings()
        setupButtons()
        observeData()
    }

    /**
     * Настройка полей сервера
     */
    private fun setupServerSettings() {
        // Адрес сервера
        binding.etServerUrl.setOnFocusChangeListener { _, hasFocus ->
            if (!hasFocus) {
                viewModel.setServerUrl(binding.etServerUrl.text.toString())
            }
        }

        // Порт
        binding.etServerPort.setOnFocusChangeListener { _, hasFocus ->
            if (!hasFocus) {
                viewModel.setServerPort(binding.etServerPort.text.toString())
            }
        }

        // API ключ
        binding.etApiKey.setOnFocusChangeListener { _, hasFocus ->
            if (!hasFocus) {
                viewModel.setApiKey(binding.etApiKey.text.toString())
            }
        }
    }

    /**
     * Настройка параметров фото
     */
    private fun setupPhotoSettings() {
        // Качество фото
        binding.sliderPhotoQuality.addOnChangeListener { _, value, fromUser ->
            if (fromUser) {
                viewModel.setPhotoQuality(value.toInt())
            }
        }

        // Размер фото
        binding.chipGroupPhotoSize.setOnCheckedChangeListener { _, checkedId ->
            val size = when (checkedId) {
                binding.chipSize1024.id -> 1024
                binding.chipSize2048.id -> 2048
                binding.chipSize4096.id -> 4096
                else -> 2048
            }
            viewModel.setPhotoSize(size)
        }
    }

    /**
     * Настройка кнопок
     */
    private fun setupButtons() {
        // Проверить соединение
        binding.btnTestConnection.setOnClickListener {
            viewModel.testConnection()
        }

        // Экспорт БД
        binding.btnExportData.setOnClickListener {
            exportLauncher.launch("burials_backup_${System.currentTimeMillis()}.db")
        }

        // Импорт БД
        binding.btnImportData.setOnClickListener {
            importLauncher.launch(arrayOf("application/x-sqlite3", "*/*"))
        }

        // Очистить данные
        binding.btnClearData.setOnClickListener {
            showClearDataConfirmation()
        }
    }

    /**
     * Наблюдение за данными
     */
    private fun observeData() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                // Загрузка настроек сервера
                launch {
                    viewModel.serverUrl.collect { url ->
                        if (binding.etServerUrl.text.toString() != url) {
                            binding.etServerUrl.setText(url)
                        }
                    }
                }

                launch {
                    viewModel.serverPort.collect { port ->
                        if (binding.etServerPort.text.toString() != port) {
                            binding.etServerPort.setText(port)
                        }
                    }
                }

                launch {
                    viewModel.apiKey.collect { key ->
                        if (binding.etApiKey.text.toString() != key) {
                            binding.etApiKey.setText(key)
                        }
                    }
                }

                // Загрузка настроек фото
                launch {
                    viewModel.photoQuality.collect { quality ->
                        binding.sliderPhotoQuality.value = quality.toFloat()
                    }
                }

                launch {
                    viewModel.photoSize.collect { size ->
                        when (size) {
                            1024 -> binding.chipSize1024.isChecked = true
                            2048 -> binding.chipSize2048.isChecked = true
                            4096 -> binding.chipSize4096.isChecked = true
                        }
                    }
                }

                // Путь к БД
                binding.tvDbPath.text = viewModel.dbPath

                // Статус соединения
                launch {
                    viewModel.connectionStatus.collect { status ->
                        when (status) {
                            is SettingsViewModel.ConnectionStatus.Testing -> {
                                binding.btnTestConnection.text = "Проверка..."
                                binding.btnTestConnection.isEnabled = false
                            }
                            is SettingsViewModel.ConnectionStatus.Success -> {
                                binding.btnTestConnection.text = "Проверить соединение"
                                binding.btnTestConnection.isEnabled = true
                                Toast.makeText(
                                    this@SettingsActivity,
                                    "Соединение успешно",
                                    Toast.LENGTH_SHORT
                                ).show()
                                viewModel.resetConnectionStatus()
                            }
                            is SettingsViewModel.ConnectionStatus.Error -> {
                                binding.btnTestConnection.text = "Проверить соединение"
                                binding.btnTestConnection.isEnabled = true
                                Toast.makeText(
                                    this@SettingsActivity,
                                    "Ошибка: ${status.message}",
                                    Toast.LENGTH_LONG
                                ).show()
                                viewModel.resetConnectionStatus()
                            }
                            null -> {}
                        }
                    }
                }

                // Результат операции
                launch {
                    viewModel.operationResult.collect { result ->
                        when (result) {
                            is SettingsViewModel.OperationResult.Success -> {
                                Toast.makeText(
                                    this@SettingsActivity,
                                    result.message,
                                    Toast.LENGTH_LONG
                                ).show()
                                viewModel.resetOperationResult()
                            }
                            is SettingsViewModel.OperationResult.Error -> {
                                Toast.makeText(
                                    this@SettingsActivity,
                                    result.message,
                                    Toast.LENGTH_LONG
                                ).show()
                                viewModel.resetOperationResult()
                            }
                            null -> {}
                        }
                    }
                }
            }
        }
    }

    /**
     * Показ диалога подтверждения очистки данных
     */
    private fun showClearDataConfirmation() {
        AlertDialog.Builder(this)
            .setTitle("Очистка данных")
            .setMessage("Вы уверены, что хотите удалить все данные?\n\nЭто действие необратимо!")
            .setPositiveButton("Очистить") { _, _ ->
                viewModel.clearAllData()
            }
            .setNegativeButton("Отмена", null)
            .show()
    }
}