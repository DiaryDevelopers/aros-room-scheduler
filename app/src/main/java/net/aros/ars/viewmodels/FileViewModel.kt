package net.aros.ars.viewmodels

import android.net.Uri
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import net.aros.ars.processing.SRow
import net.aros.ars.processing.compactSchedule
import net.aros.ars.processing.detectAndMarkTeacherConflicts
import net.aros.ars.processing.loadFile
import net.aros.ars.processing.saveFile
import java.io.InputStream
import java.io.OutputStream

enum class FileStage {
    EMPTY,
    LOADED,
    PROCESSING,
    READY,
    SAVING
}

data class ScheduleState(
    val fileName: String? = null,
    val fileUri: Uri? = null,
    val fileStage: FileStage = FileStage.EMPTY,
    val result: MutableList<SRow>? = null
)

class FileViewModel : ViewModel() {

    private val _state = mutableStateOf(ScheduleState())
    val state: State<ScheduleState> = _state

    fun onMainFilePicked(uri: Uri, name: String) {
        _state.value = _state.value.copy(
            fileName = name,
            fileUri = uri,
            fileStage = FileStage.LOADED,
            result = null
        )
    }

    fun processFile(input: InputStream) {
        _state.value = _state.value.copy(fileStage = FileStage.PROCESSING)

        viewModelScope.launch(Dispatchers.IO) {
            input.use {
                val result = loadFile(it).let(::compactSchedule).let(::detectAndMarkTeacherConflicts)

                withContext(Dispatchers.Main) {
                    _state.value = _state.value.copy(
                        result = result.toMutableList(),
                        fileStage = FileStage.READY
                    )
                }
            }
        }
    }

    fun saveResult(output: OutputStream) {
        val data = _state.value.result ?: return

        _state.value = _state.value.copy(fileStage = FileStage.SAVING)

        viewModelScope.launch(Dispatchers.IO) {
            output.use {
                saveFile(data, it)

                withContext(Dispatchers.Main) {
                    _state.value = _state.value.copy(fileStage = FileStage.READY)
                }
            }
        }
    }
}