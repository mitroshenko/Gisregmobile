package com.example.gisregmobile.presentation.card.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.gisreg.databinding.FragmentBasicBinding
import com.example.gisregmobile.presentation.card.MainViewModel
import kotlinx.coroutines.launch

/**
 * Фрагмент основных данных захоронения (вкладка "Основное")
 *
 * Содержит:
 * - Тип захоронения (обычное, воинское, почетное)
 * - Ухоженное (Да/Нет)
 * - Ограда (Да/Нет)
 * - Ряд и Место
 * - Кнопки Н/Р (новый ряд) и Н/Р/Р (новый ряд, обратный отсчёт)
 * - Размер
 */
class BasicFragment : Fragment() {

    private var _binding: FragmentBasicBinding? = null
    private val binding get() = _binding!!

    private val viewModel: MainViewModel by viewModels({ requireActivity() })

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentBasicBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupBurialTypeButtons()
        setupToggles()
        setupRowPlaceFields()
        setupButtons()
        observeViewModel()
    }

    /**
     * Настройка кнопок типа захоронения
     */
    private fun setupBurialTypeButtons() {
        binding.btnOrdinary.setOnClickListener {
            viewModel.setBurialType("ordinary")
            updateBurialTypeButtons("ordinary")
        }

        binding.btnMilitary.setOnClickListener {
            viewModel.setBurialType("military")
            updateBurialTypeButtons("military")
        }

        binding.btnHonorable.setOnClickListener {
            viewModel.setBurialType("honorable")
            updateBurialTypeButtons("honorable")
        }
    }

    /**
     * Визуальное обновление выбранных кнопок типа захоронения
     */
    private fun updateBurialTypeButtons(selectedType: String) {
        // Сброс всех кнопок
        binding.btnOrdinary.isSelected = false
        binding.btnMilitary.isSelected = false
        binding.btnHonorable.isSelected = false

        // Выделение выбранной кнопки
        when (selectedType) {
            "ordinary" -> binding.btnOrdinary.isSelected = true
            "military" -> binding.btnMilitary.isSelected = true
            "honorable" -> binding.btnHonorable.isSelected = true
        }
    }

    /**
     * Настройка переключателей
     */
    private fun setupToggles() {
        binding.switchCared.setOnCheckedChangeListener { _, isChecked ->
            viewModel.toggleCared()
        }

        binding.switchFence.setOnCheckedChangeListener { _, isChecked ->
            viewModel.toggleFence()
        }
    }

    /**
     * Настройка полей ряд/место и кнопок Н/Р, Н/Р/Р
     */
    private fun setupRowPlaceFields() {
        // При потере фокуса отправляем значения в ViewModel
        binding.etRow.setOnFocusChangeListener { _, hasFocus ->
            if (!hasFocus) {
                val value = binding.etRow.text.toString().toIntOrNull() ?: 1
                viewModel.setRowNumber(value)
            }
        }

        binding.etPlace.setOnFocusChangeListener { _, hasFocus ->
            if (!hasFocus) {
                val value = binding.etPlace.text.toString().toIntOrNull() ?: 1
                viewModel.setPlaceNumber(value)
            }
        }

        // Кнопка Н/Р: новый ряд
        binding.btnNewRow.setOnClickListener {
            viewModel.newRow()
        }

        // Кнопка Н/Р/Р: новый ряд, обратный отсчёт
        binding.btnNewRowReverse.setOnClickListener {
            viewModel.newRowReverse()
        }
    }

    /**
     * Настройка кнопок Сохранить / Отмена
     */
    private fun setupButtons() {
        binding.btnSave.setOnClickListener {
            // Сохраняем текущие значения полей перед сохранением
            val row = binding.etRow.text.toString().toIntOrNull() ?: 1
            val place = binding.etPlace.text.toString().toIntOrNull() ?: 1
            val size = binding.etSize.text.toString()

            viewModel.setRowNumber(row)
            viewModel.setPlaceNumber(place)
            viewModel.setSize(size)

            viewModel.saveBurial()
        }

        binding.btnCancel.setOnClickListener {
            requireActivity().finish()
        }
    }

    /**
     * Наблюдение за ViewModel
     */
    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                // Тип захоронения
                launch {
                    viewModel.burialType.collect { type ->
                        updateBurialTypeButtons(type)
                    }
                }

                // Ухоженное
                launch {
                    viewModel.isCared.collect { isCared ->
                        binding.switchCared.setOnCheckedChangeListener(null)
                        binding.switchCared.isChecked = isCared
                        binding.switchCared.setOnCheckedChangeListener { _, _ ->
                            viewModel.toggleCared()
                        }
                    }
                }

                // Ограда
                launch {
                    viewModel.hasFence.collect { hasFence ->
                        binding.switchFence.setOnCheckedChangeListener(null)
                        binding.switchFence.isChecked = hasFence
                        binding.switchFence.setOnCheckedChangeListener { _, _ ->
                            viewModel.toggleFence()
                        }
                    }
                }

                // Ряд
                launch {
                    viewModel.rowNumber.collect { row ->
                        if (binding.etRow.text.toString().toIntOrNull() != row) {
                            binding.etRow.setText(row.toString())
                        }
                    }
                }

                // Место
                launch {
                    viewModel.placeNumber.collect { place ->
                        if (binding.etPlace.text.toString().toIntOrNull() != place) {
                            binding.etPlace.setText(place.toString())
                        }
                    }
                }

                // Размер
                launch {
                    viewModel.size.collect { size ->
                        if (binding.etSize.text.toString() != size) {
                            binding.etSize.setText(size)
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

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}