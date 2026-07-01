package com.example.gisregmobile.presentation.card.fragments

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.core.content.FileProvider
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.gisreg.databinding.FragmentPhotoAddBinding
import com.example.gisregmobile.presentation.card.MainViewModel
import com.example.gisregmobile.presentation.card.StructurePhotoAdapter
import kotlinx.coroutines.launch
import java.io.File

/**
 * Фрагмент добавления фотографий (вкладка "Фото")
 * Первый экран при создании карточки захоронения
 *
 * Логика работы:
 * - Кнопка со стрелочкой вверх → основное фото
 * - Кнопка со стрелочкой в верхний левый угол → фото справа
 * - Кнопка со стрелочкой в верхний правый угол → фото слева
 * - Горизонтальный RecyclerView для сооружений (фото + фото таблички)
 * - Кнопка "+" добавляет новое сооружение
 * - Кнопка "Копировать" копирует фото из предыдущего сооружения
 * - Кнопка фото в предыдущую карточку (под кнопкой Отмена)
 */
class PhotoAddFragment : Fragment() {

    private var _binding: FragmentPhotoAddBinding? = null
    private val binding get() = _binding!!

    private val viewModel: MainViewModel by viewModels({ requireActivity() })

    private lateinit var structureAdapter: StructurePhotoAdapter

    // Тип текущего фото (для определения, какое фото сохраняем)
    private var currentPhotoType: PhotoType = PhotoType.MAIN

    // Индекс сооружения для фото
    private var currentStructureIndex: Int = -1

    // Временный URI для фото с камеры
    private var currentPhotoUri: Uri? = null

    /**
     * Регистрация обработчика результата камеры
     */
    private val cameraLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK && currentPhotoUri != null) {
            // Сохраняем фото из URI в локальный файл
            val savedPath = viewModel.savePhotoFromUri(
                currentPhotoUri!!,
                currentPhotoType.name
            )

            // Обновляем ViewModel в зависимости от типа фото
            when (currentPhotoType) {
                PhotoType.MAIN -> viewModel.setMainPhoto(savedPath)
                PhotoType.RIGHT -> viewModel.setRightPhoto(savedPath)
                PhotoType.LEFT -> viewModel.setLeftPhoto(savedPath)
                PhotoType.STRUCTURE -> {
                    if (currentStructureIndex >= 0) {
                        viewModel.setStructurePhoto(currentStructureIndex, savedPath)
                    }
                }
                PhotoType.PLATE -> {
                    if (currentStructureIndex >= 0) {
                        viewModel.setPlatePhoto(currentStructureIndex, savedPath)
                    }
                }
            }
        }
    }

    /**
     * Регистрация обработчика выбора из галереи
     */
    private val galleryLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            val savedPath = viewModel.savePhotoFromUri(it, currentPhotoType.name)
            when (currentPhotoType) {
                PhotoType.MAIN -> viewModel.setMainPhoto(savedPath)
                PhotoType.RIGHT -> viewModel.setRightPhoto(savedPath)
                PhotoType.LEFT -> viewModel.setLeftPhoto(savedPath)
                PhotoType.STRUCTURE -> {
                    if (currentStructureIndex >= 0) {
                        viewModel.setStructurePhoto(currentStructureIndex, savedPath)
                    }
                }
                PhotoType.PLATE -> {
                    if (currentStructureIndex >= 0) {
                        viewModel.setPlatePhoto(currentStructureIndex, savedPath)
                    }
                }
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPhotoAddBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        setupButtons()
        setupInfoBar()
        observeViewModel()
    }

    /**
     * Настройка горизонтального RecyclerView для сооружений
     */
    private fun setupRecyclerView() {
        structureAdapter = StructurePhotoAdapter(
            onStructurePhotoClick = { index ->
                // Нажатие на фото сооружения
                currentPhotoType = PhotoType.STRUCTURE
                currentStructureIndex = index
                showPhotoSourceDialog()
            },
            onPlatePhotoClick = { index ->
                // Нажатие на фото таблички
                currentPhotoType = PhotoType.PLATE
                currentStructureIndex = index
                showPhotoSourceDialog()
            },
            onCopyPrevClick = { index ->
                viewModel.copyPreviousPhoto(index)
            }
        )
        binding.rvStructures.adapter = structureAdapter
    }

    /**
     * Настройка кнопок добавления фото
     */
    private fun setupButtons() {
        // Основное фото (стрелочка вверх)
        binding.btnMainPhoto.setOnClickListener {
            currentPhotoType = PhotoType.MAIN
            currentStructureIndex = -1
            showPhotoSourceDialog()
        }

        // Фото справа (стрелочка в верхний левый угол)
        binding.btnRightPhoto.setOnClickListener {
            currentPhotoType = PhotoType.RIGHT
            currentStructureIndex = -1
            showPhotoSourceDialog()
        }

        // Фото слева (стрелочка в верхний правый угол)
        binding.btnLeftPhoto.setOnClickListener {
            currentPhotoType = PhotoType.LEFT
            currentStructureIndex = -1
            showPhotoSourceDialog()
        }

        // Добавить сооружение
        binding.btnAddStructure.setOnClickListener {
            viewModel.addStructure()
        }

        // Копировать предыдущее фото
        binding.btnCopyPrevPhoto.setOnClickListener {
            val currentIndex = structureAdapter.itemCount - 1
            if (currentIndex >= 0) {
                viewModel.copyPreviousPhoto(currentIndex)
            } else {
                Toast.makeText(requireContext(), "Нет предыдущего сооружения", Toast.LENGTH_SHORT).show()
            }
        }

        // Кнопка "Отмена"
        binding.btnCancel.setOnClickListener {
            requireActivity().finish()
        }

        // Кнопка "Сохранить"
        binding.btnSave.setOnClickListener {
            viewModel.saveBurial()
        }

        // Фото в предыдущую карточку
        binding.btnPrevCardPhoto.setOnClickListener {
            currentPhotoType = PhotoType.PREV_CARD
            currentStructureIndex = -1
            showPhotoSourceDialog()
        }
    }

    /**
     * Настройка информационной панели
     */
    private fun setupInfoBar() {
        binding.etInfoSize.setOnFocusChangeListener { _, hasFocus ->
            if (!hasFocus) {
                viewModel.setSize(binding.etInfoSize.text.toString())
            }
        }
    }

    /**
     * Наблюдение за изменениями ViewModel
     */
    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                // Обновление фото на кнопках
                launch {
                    viewModel.mainPhotoPath.collect { path ->
                        if (path != null) {
                            // Показываем миниатюру вместо кнопки
                            // (В реальном приложении используем ImageView)
                        }
                    }
                }

                // Обновление списка сооружений
                launch {
                    viewModel.structures.collect { structures ->
                        structureAdapter.submitList(structures)
                    }
                }

                // Обновление информационной панели
                launch {
                    viewModel.rowNumber.collect { row ->
                        binding.tvInfoRow.text = "Р: $row"
                    }
                }

                launch {
                    viewModel.placeNumber.collect { place ->
                        binding.tvInfoPlace.text = "М: $place"
                    }
                }

                launch {
                    viewModel.hasFence.collect { hasFence ->
                        binding.tvInfoFence.text = "Огр: ${if (hasFence) "Да" else "Нет"}"
                    }
                }

                launch {
                    viewModel.isCared.collect { isCared ->
                        binding.tvInfoCared.text = "Ухож: ${if (isCared) "Да" else "Нет"}"
                    }
                }

                launch {
                    viewModel.burialType.collect { type ->
                        binding.tvInfoType.text = when (type) {
                            "military" -> "Воинское"
                            "honorable" -> "Почетное"
                            else -> "Обычное"
                        }
                    }
                }

                // Результат сохранения
                launch {
                    viewModel.saveResult.collect { result ->
                        result?.let {
                            if (it.isSuccess) {
                                Toast.makeText(
                                    requireContext(),
                                    "Карточка сохранена",
                                    Toast.LENGTH_SHORT
                                ).show()
                                requireActivity().finish()
                            } else {
                                Toast.makeText(
                                    requireContext(),
                                    it.exceptionOrNull()?.message ?: "Ошибка сохранения",
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                            viewModel.resetSaveResult()
                        }
                    }
                }
            }
        }
    }

    /**
     * Показ диалога выбора источника фото: Камера / Галерея
     */
    private fun showPhotoSourceDialog() {
        val options = arrayOf("Камера", "Галерея")
        AlertDialog.Builder(requireContext())
            .setTitle("Выберите источник фото")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> openCamera()
                    1 -> openGallery()
                }
            }
            .show()
    }

    /**
     * Открытие камеры для съёмки фото
     */
    private fun openCamera() {
        val photoFile = createImageFile()
        currentPhotoUri = FileProvider.getUriForFile(
            requireContext(),
            "${requireContext().packageName}.fileprovider",
            photoFile
        )

        val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE).apply {
            putExtra(MediaStore.EXTRA_OUTPUT, currentPhotoUri)
        }
        cameraLauncher.launch(intent)
    }

    /**
     * Открытие галереи для выбора фото
     */
    private fun openGallery() {
        val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
        galleryLauncher.launch("image/*")
    }

    /**
     * Создание временного файла для фото с камеры
     */
    private fun createImageFile(): File {
        val storageDir = requireContext().getExternalFilesDir(Environment.DIRECTORY_PICTURES)
        return File.createTempFile(
            "IMG_${System.currentTimeMillis()}_",
            ".jpg",
            storageDir
        )
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    /**
     * Тип фото для определения обработчика
     */
    enum class PhotoType {
        MAIN,           // Основное фото (стрелочка вверх)
        RIGHT,          // Фото справа (стрелочка в верхний левый угол)
        LEFT,           // Фото слева (стрелочка в верхний правый угол)
        STRUCTURE,      // Фото сооружения
        PLATE,          // Фото таблички сооружения
        PREV_CARD       // Фото в предыдущую карточку
    }
}