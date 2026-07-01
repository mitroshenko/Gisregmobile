package com.example.gisregmobile.presentation.search

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.gisregmobile.ActivitySearchBinding
import com.example.gisregmobile.presentation.burials.BurialsAdapter
import com.example.gisregmobile.presentation.info.InfoActivity
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import ru.ldralighieri.corbind.appcompat.queryTextChanges

/**
 * Activity для поиска захоронений
 */
@AndroidEntryPoint
class SearchActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySearchBinding
    private val viewModel: SearchViewModel by viewModels()
    private lateinit var adapter: BurialsAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySearchBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        setupSearchView()
        setupToolbar()
        observeData()
    }

    private fun setupRecyclerView() {
        adapter = BurialsAdapter(
            onItemClick = { burial ->
                val intent = Intent(this, InfoActivity::class.java).apply {
                    putExtra("BURIAL_ID", burial.id)
                }
                startActivity(intent)
            },
            onItemLongClick = { /* Не используется */ }
        )

        binding.rvResults.apply {
            layoutManager = LinearLayoutManager(this@SearchActivity)
            adapter = this@SearchActivity.adapter
        }
    }

    private fun setupSearchView() {
        lifecycleScope.launch {
            binding.searchView.queryTextChanges()
                .debounce(300)
                .onEach { query ->
                    viewModel.search(query.toString())
                }
                .launchIn(lifecycleScope)
        }
    }

    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener {
            finish()
        }
    }

    private fun observeData() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.searchResults.collect { results ->
                    adapter.submitList(results)

                    if (results.isEmpty()) {
                        binding.tvEmpty.visibility = View.VISIBLE
                        binding.rvResults.visibility = View.GONE
                    } else {
                        binding.tvEmpty.visibility = View.GONE
                        binding.rvResults.visibility = View.VISIBLE
                    }
                }
            }
        }
    }
}