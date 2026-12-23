package zed.rainxch.core.data.utils

import kotlinx.coroutines.runBlocking
import org.jetbrains.compose.resources.getString
import zed.rainxch.core.domain.helpers.ShareManager
import zed.rainxch.githubstore.core.presentation.res.Res
import zed.rainxch.githubstore.core.presentation.res.share_import_dialog_title
import zed.rainxch.githubstore.core.presentation.res.share_save_dialog_title
import java.awt.Toolkit
import java.awt.datatransfer.StringSelection
import java.io.File
import javax.swing.JFileChooser
import javax.swing.SwingUtilities
import javax.swing.filechooser.FileNameExtensionFilter

class DesktopShareManager : ShareManager {
    override fun shareText(text: String) {
        val clipboard = Toolkit.getDefaultToolkit().systemClipboard
        val selection = StringSelection(text)
        clipboard.setContents(selection, null)
    }

    override fun shareFile(
        fileName: String,
        content: String,
        mimeType: String,
    ) {
        SwingUtilities.invokeLater {
            val title = runBlocking { getString(Res.string.share_save_dialog_title) }
            val chooser =
                JFileChooser().apply {
                    dialogTitle = title
                    selectedFile = File(fileName)
                    fileFilter = FileNameExtensionFilter("JSON files", "json")
                }

            val result = chooser.showSaveDialog(null)
            if (result == JFileChooser.APPROVE_OPTION) {
                var file = chooser.selectedFile
                if (!file.name.endsWith(".json")) {
                    file = File(file.absolutePath + ".json")
                }
                file.writeText(content)
            }
        }
    }

    override fun pickFile(
        mimeType: String,
        onResult: (String?) -> Unit,
    ) {
        SwingUtilities.invokeLater {
            val title = runBlocking { getString(Res.string.share_import_dialog_title) }
            val chooser =
                JFileChooser().apply {
                    dialogTitle = title
                    fileFilter = FileNameExtensionFilter("JSON files", "json")
                }

            val result = chooser.showOpenDialog(null)
            if (result == JFileChooser.APPROVE_OPTION) {
                try {
                    val content = chooser.selectedFile.readText()
                    onResult(content)
                } catch (e: Exception) {
                    onResult(null)
                }
            } else {
                onResult(null)
            }
        }
    }
}
