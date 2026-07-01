package com.example.gisregmobile.presentation.burials

import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.commit
import com.example.gisreg.R
import com.example.gisreg.databinding.ActivitySearchBurialBinding
import com.example.gisregmobile.data.local.database.entity.BurialEntity
import com.example.gisregmobile.data.local.StructureEntity
import com.example.gisregmobile.presentation.card.MainActivity
import dagger.hilt.android.AndroidEntryPoint

/**
 * Activity для поиска захоронений и просмотра фото
 * Горизонтальная ориентация, разделена на два фрагмента
 */
@AndroidEntryPoint
class SearchBurialActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySearchBurialBinding
    private val viewModel: SearchBurialViewModel by viewModels()

    // Ссылки на фрагменты
    private var searchBurialFragment: SearchBurialFragment? = null
    private var photoFragment: PhotoFragment? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySearchBurialBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Устанавливаем фрагменты в контейнеры
        if (savedInstanceState == null) {
            searchBurialFragment = SearchBurialFragment()
            photoFragment = PhotoFragment()

            supportFragmentManager.commit {
                replace(R.id.burialFragmentContainer, searchBurialFragment!!)
                replace(R.id.photoFragmentContainer, photoFragment!!)
            }
        }
    }

    /**
     * Обновление фото во PhotoFragment при выборе захоронения
     */
    fun onBurialSelected(burial: BurialEntity, structures: List<StructureEntity>) {
        photoFragment?.displayPhotos(burial, structures)
    }

    /**
     * Показ диалога редактирования/отмены при долгом нажатии
     */
    fun showEditDialog(burial: BurialEntity) {
        AlertDialog.Builder(this)
            .setTitle("Действие")
            .setPositiveButton("Редактировать") { _, _ ->
                // Переход к редактированию карточки
                val intent = Intent(this, MainActivity::class.java).apply {
                    putExtra("BURIAL_ID", burial.id)
                    putExtra("SECTION_ID", viewModel.sectionId)
                    putExtra("SECTION_NAME", viewModel.sectionName)
                    putExtra("IS_EDIT", true)
                }
                startActivity(intent)
            }
            .setNegativeButton("Отмена") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }
}