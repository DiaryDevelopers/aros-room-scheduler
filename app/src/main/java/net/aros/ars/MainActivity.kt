package net.aros.ars

import android.os.Bundle
import android.provider.OpenableColumns
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import net.aros.ars.screens.MainScreen
import net.aros.ars.screens.ROUTE_MAIN
import net.aros.ars.viewmodels.FileViewModel

class MainActivity : ComponentActivity() {

    private val fileModel: FileViewModel by viewModels()

    private val pickMainFile =
        registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            uri ?: return@registerForActivityResult

            val name = contentResolver.query(uri, null, null, null, null)?.use {
                val idx = it.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                it.moveToFirst()
                it.getString(idx)
            } ?: "file.xlsx"

            fileModel.onMainFilePicked(uri, name)
        }

    private val saveFile =
        registerForActivityResult(ActivityResultContracts.CreateDocument("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")) { uri ->
            uri ?: return@registerForActivityResult

            contentResolver.openOutputStream(uri)?.let {
                fileModel.saveResult(it)
            }
        }

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            val navController = rememberNavController()

            Scaffold { innerPadding ->
                NavHost(
                    navController = navController,
                    startDestination = ROUTE_MAIN,
                    modifier = Modifier.padding(innerPadding)
                ) {
                    composable(ROUTE_MAIN) {
                        MainScreen(fileModel, pickMainFile, saveFile, contentResolver)
                    }
                }
            }
        }
    }
}