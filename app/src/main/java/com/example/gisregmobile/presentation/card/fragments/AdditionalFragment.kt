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
import com.gisreg.mobile.databinding.FragmentAdditionalBinding
import com.example.gisregmobile.presentation.card.MainViewModel
import com.gisreg.mobile.presentation.card.adapters.StructureDetailAdapter
import kotlinx.coroutines.launch

/**
 * Фрагмент данных о сооружениях/могилах (вкладка "Могилы")
 *
 * Вертикальный RecyclerView с карточками сооружений.
 * Каждая карточка содержит:
 * - Фото сооружения и таблички
 * - ФИО (фамилия, имя, отчество)
 * - Даты рождения и смерти
 */
class AdditionalFragment : Fragment() {

    private var _binding: FragmentAdditionalBinding? = null
    private val binding get() = _binding!!

    private val viewModel: MainViewModel by viewModels({ requireActivity() })

    private lateinit var adapter: StructureDetailAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAdditionalBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        setupButtons()
        observeViewModel()
    }

    /**
     * Настройка RecyclerView
     */
    private fun setupRecyclerView() {
        adapter = StructureDetailAdapter(
            onStructurePhotoClick = { index ->
                // Открываем камеру/галерею для фото сооружения
                (parentFragment as? PhotoAddFragment)?.let {
                    // Делегируем обработку PhotoAddFragment
                } ?: run {
                    // Прямой вызов через activity
                    (activity as? MainActivity)?.openStructurePhoto(index)
                }
            },
            onPlatePhotoClick = { index ->
                (activity as? MainActivity)?.openPlatePhoto(index)
            },
            onCopyPrevClick = { index ->
                viewModel.copyPreviousPhoto(index)
            },
            onPersonDataChanged = { index, surname, firstName, patronymic ->
                viewModel.updateStructurePersonData(index, surname, firstName, patronymic)
            },
            onDatesChanged = { index, birthDate, deathDate ->
                viewModel.updateStructureDates(index, birthDate, deathDate)
            }
        )
        binding.rvStructures.adapter = adapter
    }

    /**
     * Настройка кнопок
     */
    private fun setupButtons() {
        // Добавить сооружение
        binding.btnAddStructure.setOnClickListener {
            viewModel.addStructure()
        }

        // Сохранить
        binding.btnSave.setOnClickListener {
            viewModel.saveBurial()
        }
    }

    /**
     * Наблюдение за ViewModel
     */
    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                // Обновление списка сооружений
                launch {
                    viewModel.structures.collect { structures ->
                        adapter.submitList(structures)
                        binding.tvStructureCount.text = "Сооружений: ${structures.size}"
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