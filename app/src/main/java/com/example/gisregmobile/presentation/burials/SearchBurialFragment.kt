package com.example.gisregmobile.presentation.burials

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.gisreg.databinding.FragmentSearchBurialBinding
import com.example.gisregmobile.presentation.burials.BurialsAdapter
import kotlinx.coroutines.launch

/**
 * Фрагмент списка захоронений (правая половина экрана)
 * Отображает карточки захоронений с поиском
 */
class SearchBurialFragment : Fragment() {

    private var _binding: FragmentSearchBurialBinding? = null
    private val binding get() = _binding!!

    // Используем активити-ViewModel для общего состояния
    private val viewModel: SearchBurialViewModel by viewModels({ requireActivity() })

    private lateinit var adapter: BurialsAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSearchBurialBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        setupListeners()
        observeData()
    }

    /**
     * Настройка RecyclerView
     */
    private fun setupRecyclerView() {
        adapter = BurialAdapter(
            onItemClick = { burial ->
                // Короткое нажатие - выбор захоронения, отображение фото
                viewModel.selectBurial(burial)
                // Уведомляем Activity, чтобы обновить PhotoFragment
                (activity as? SearchBurialActivity)?.onBurialSelected(
                    burial,
                    viewModel.selectedStructures.value
                )
            },
            onLongClick = { burial ->
                // Долгое нажатие - показ диалога "Редактировать"/"Отмена"
                (activity as? SearchBurialActivity)?.showEditDialog(burial)
            }
        )
        binding.rvBurials.adapter = adapter
    }

    /**
     * Настройка слушателей
     */
    private fun setupListeners() {
        // Кнопка "Назад" - возврат к секциям
        binding.btnBack.setOnClickListener {
            activity?.finish()
        }

        // Поиск захоронений
        binding.etSearch.addTextChangedListener { text ->
            viewModel.setSearchQuery(text?.toString() ?: "")
        }

        // Кнопка "Добавить" - переход к созданию карточки
        binding.btnAdd.setOnClickListener {
            val intent = Intent(requireContext(), MainActivity::class.java).apply {
                putExtra("SECTION_ID", viewModel.sectionId)
                putExtra("SECTION_NAME", viewModel.sectionName)
                putExtra("IS_EDIT", false)
            }
            startActivity(intent)
        }
    }

    /**
     * Наблюдение за данными
     */
    private fun observeData() {
        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.burials.collect { burials ->
                    adapter.submitList(burials)
                    binding.tvEmpty.visibility =
                        if (burials.isEmpty()) View.VISIBLE else View.GONE
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}