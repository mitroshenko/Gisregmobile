package com.example.gisregmobile.presentation.settings

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gisregmobile.data.local.preferences.PreferencesManager
import com.example.gisregmobile.data.repository.BurialRepository
import com.example.gisregmobile.data.repository.SectionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject

/**
 * ViewModel для экрана настроек
 */
@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val preferencesManager: PreferencesManager,
    private val sectionRepository: SectionRepository,
    private val burialRepository: BurialRepository,
    @ApplicationContext private val context: Context
) : ViewModel() {

    // Настройки сервера
    private val _serverUrl = MutableStateFlow("")
    val serverUrl = _serverUrl.asStateFlow()

    private val _serverPort = MutableStateFlow("")
    val serverPort = _serverPort.asStateFlow()

    private val _apiKey = MutableStateFlow("")
    val apiKey = _apiKey.asStateFlow()

    // Настройки фото
    private val _photoQuality = MutableStateFlow(80)
    val photoQuality = _photoQuality.asStateFlow()

    private val _photoSize = MutableStateFlow(2048)
    val photoSize = _photoSize.asStateFlow()

    // Состояние проверки соединения
    private val _connectionStatus = MutableStateFlow<ConnectionStatus?>(null)
    val connectionStatus = _connectionStatus.asStateFlow()

    // Результат экспорта/импорта
    private val _operationResult = MutableStateFlow<OperationResult?>(null)
    val operationResult = _operationResult.asStateFlow()

    // Путь к БД
    val dbPath: String = context.getDatabasePath("burials.db").absolutePath

    init {
        loadSettings()
    }

    /**
     * Загрузка сохранённых настроек
     */
    private fun loadSettings() {
        viewModelScope.launch {
            _serverUrl.value = preferencesManager.getServerUrl()
            _serverPort.value = preferencesManager.getServerPort()
            _apiKey.value = preferencesManager.getApiKey()
            _photoQuality.value = preferencesManager.getPhotoQuality()
            _photoSize.value = preferencesManager.getPhotoSize()
        }
    }

    // === Сеттеры настроек ===

    fun setServerUrl(url: String) {
        _serverUrl.value = url
        viewModelScope.launch {
            preferencesManager.setServerUrl(url)
        }
    }

    fun setServerPort(port: String) {
        _serverPort.value = port
        viewModelScope.launch {
            preferencesManager.setServerPort(port)
        }
    }

    fun setApiKey(key: String) {
        _apiKey.value = key
        viewModelScope.launch {
            preferencesManager.setApiKey(key)
        }
    }

    fun setPhotoQuality(quality: Int) {
        _photoQuality.value = quality
        viewModelScope.launch {
            preferencesManager.setPhotoQuality(quality)
        }
    }

    fun setPhotoSize(size: Int) {
        _photoSize.value = size
        viewModelScope.launch {
            preferencesManager.setPhotoSize(size)
        }
    }

    /**
     * Проверка соединения с сервером
     */
    fun testConnection() {
        viewModelScope.launch {
            _connectionStatus.value = ConnectionStatus.Testing
            try {
                // В реальном приложении отправляем запрос на сервер
                // val response = apiService.testConnection()

                // Имитация проверки
                Thread.sleep(1500)

                val url = _serverUrl.value
                if (url.isNotBlank() && url.startsWith("http")) {
                    _connectionStatus.value = ConnectionStatus.Success
                } else {
                    _connectionStatus.value = ConnectionStatus.Error("Неверный формат URL")
                }
            } catch (e: Exception) {
                _connectionStatus.value = ConnectionStatus.Error(e.message ?: "Ошибка соединения")
            }
        }
    }

    /**
     * Экспорт базы данных
     */
    fun exportDatabase(uri: Uri) {
        viewModelScope.launch {
            try {
                val dbFile = File(dbPath)
                if (!dbFile.exists()) {
                    _operationResult.value = OperationResult.Error("База данных не найдена")
                    return@launch
                }

                context.contentResolver.openOutputStream(uri)?.use { output ->
                    dbFile.inputStream().use { input ->
                        input.copyTo(output)
                    }
                }

                _operationResult.value = OperationResult.Success("База данных экспортирована")
            } catch (e: Exception) {
                _operationResult.value = OperationResult.Error(e.message ?: "Ошибка экспорта")
            }
        }
    }

    /**
     * Импорт базы данных
     */
    fun importDatabase(uri: Uri) {
        viewModelScope.launch {
            try {
                val dbFile = File(dbPath)

                context.contentResolver.openInputStream(uri)?.use { input ->
                    dbFile.outputStream().use { output ->
                        input.copyTo(output)
                    }
                }

                _operationResult.value = OperationResult.Success("База данных импортирована. Перезапустите приложение.")
            } catch (e: Exception) {
                _operationResult.value = OperationResult.Error(e.message ?: "Ошибка импорта")
            }
        }
    }

    /**
     * Очистка всех данных
     */
    fun clearAllData() {
        viewModelScope.launch {
            try {
                // Удаляем все секции и захоронения
                sectionRepository.deleteAllSections()
                burialRepository.deleteAllBurials()

                // Удаляем все фото
                val photosDir = File(context.filesDir, "photos")
                if (photosDir.exists()) {
                    photosDir.listFiles()?.forEach { it.delete() }
                }

                _operationResult.value = OperationResult.Success("Все данные удалены")
            } catch (e: Exception) {
                _operationResult.value = OperationResult.Error(e.message ?: "Ошибка очистки")
            }
        }
    }

    /**
     * Сброс результата операции
     */
    fun resetOperationResult() {
        _operationResult.value = null
    }

    /**
     * Сброс статуса соединения
     */
    fun resetConnectionStatus() {
        _connectionStatus.value = null
    }

    // === Вспомогательные классы ===

    sealed class ConnectionStatus {
        object Testing : ConnectionStatus()
        object Success : ConnectionStatus()
        data class Error(val message: String) : ConnectionStatus()
    }

    sealed class OperationResult {
        data class Success(val message: String) : OperationResult()
        data class Error(val message: String) : OperationResult()
    }
}