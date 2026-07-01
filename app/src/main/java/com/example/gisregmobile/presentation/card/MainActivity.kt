package com.example.gisregmobile.presentation.card

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.example.gisreg.R
import com.example.gisreg.databinding.ActivityMainBinding
import com.example.gisregmobile.presentation.card.fragments.PhotoAddFragment
import dagger.hilt.android.AndroidEntryPoint

/**
 * Activity для создания/редактирования карточки захоронения
 *
 * Содержит 3 фрагмента с навигацией через BottomNavigationView:
 * - Фото (PhotoAddFragment)
 * - Основное (BasicFragment)
 * - Могилы (AdditionalFragment)
 */
@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Настройка навигации
        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.navHostFragment) as NavHostFragment
        val navController = navHostFragment.navController

        // Привязка BottomNavigationView к NavController
        binding.bottomNav.setupWithNavController(navController)

        // Обработка Intent (SECTION_ID, SECTION_NAME, IS_EDIT, BURIAL_ID)
        // Эти данные автоматически передаются через SavedStateHandle в ViewModel
    }

    /**
     * Открытие камеры/галереи для фото сооружения
     * Вызывается из AdditionalFragment через Activity
     */
    fun openStructurePhoto(index: Int) {
        // Находим PhotoAddFragment и вызываем метод
        val photoFragment = supportFragmentManager
            .findFragmentById(R.id.navHostFragment)
            ?.childFragmentManager
            ?.fragments
            ?.filterIsInstance<PhotoAddFragment>()
            ?.firstOrNull()

        photoFragment?.openStructurePhotoFromAdditional(index)
    }

    /**
     * Открытие камеры/галереи для фото таблички
     */
    fun openPlatePhoto(index: Int) {
        val photoFragment = supportFragmentManager
            .findFragmentById(R.id.navHostFragment)
            ?.childFragmentManager
            ?.fragments
            ?.filterIsInstance<PhotoAddFragment>()
            ?.firstOrNull()

        photoFragment?.openPlatePhotoFromAdditional(index)
    }
}