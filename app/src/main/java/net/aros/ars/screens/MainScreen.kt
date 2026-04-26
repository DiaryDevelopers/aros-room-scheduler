package net.aros.ars.screens

import android.content.ContentResolver
import androidx.activity.result.ActivityResultLauncher
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import net.aros.ars.viewmodels.FileStage
import net.aros.ars.viewmodels.FileViewModel

const val ROUTE_MAIN = "main"

@Composable
fun MainScreen(fileModel: FileViewModel,
               pickFile: ActivityResultLauncher<Array<String>>,
               saveFile: ActivityResultLauncher<String>,
               contentResolver: ContentResolver) {
    val state by fileModel.state

    Column(Modifier.padding(16.dp)) {

        Button(
            onClick = {
                pickFile.launch(arrayOf(
                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                    "application/vnd.ms-excel"
                ))
            },
            modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
            enabled = state.fileStage != FileStage.SAVING
        ) {
            Text("Выбрать файл")
        }

        state.fileName?.let {
            Text("Файл: $it")
        }

        Spacer(Modifier.height(16.dp))

        if (state.fileStage == FileStage.READY || state.fileStage == FileStage.SAVING) {
            Button(
                onClick = {
                    saveFile.launch("result.xlsx")
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = state.fileStage != FileStage.SAVING
            ) {
                Text("Сохранить результат")
            }
            if (state.fileStage == FileStage.SAVING) CircularProgressIndicator()
        } else {
            Button(
                onClick = {
                    val uri = state.fileUri ?: return@Button
                    val input = contentResolver.openInputStream(uri) ?: return@Button
                    fileModel.processFile(input)
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = state.fileStage == FileStage.LOADED
            ) {
                Text("Обработать")
            }
        }

        if (state.fileStage == FileStage.PROCESSING) {
            CircularProgressIndicator()
        }
    }
}