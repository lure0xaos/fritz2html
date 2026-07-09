package com.github.lure0xaos.fritz2html

import com.intellij.codeInsight.editorActions.CopyPastePostProcessor
import com.intellij.codeInsight.editorActions.TextBlockTransferableData
import com.intellij.openapi.command.WriteCommandAction
import com.intellij.openapi.editor.Editor
import com.intellij.openapi.editor.RangeMarker
import com.intellij.openapi.project.Project
import com.intellij.openapi.ui.Messages
import com.intellij.openapi.util.Ref
import com.intellij.openapi.util.TextRange
import com.intellij.psi.PsiDocumentManager
import com.intellij.psi.PsiFile
import com.intellij.psi.codeStyle.CodeStyleManager
import org.jetbrains.kotlin.psi.KtFile
import org.jsoup.Jsoup
import java.awt.datatransfer.DataFlavor
import java.awt.datatransfer.Transferable

class HtmlToFritzPasteProcessor : CopyPastePostProcessor<TextBlockTransferableData>() {

    override fun collectTransferableData(
        file: PsiFile,
        editor: Editor,
        startOffsets: IntArray,
        endOffsets: IntArray
    ): List<TextBlockTransferableData> = emptyList()

    override fun extractTransferableData(content: Transferable): List<FritzHtmlTransferableData> =
        (content.takeIf { it.isDataFlavorSupported(DataFlavor.stringFlavor) }
            ?.getTransferData(DataFlavor.stringFlavor) as? String)
            ?.takeIf { it.isNotBlank() && isHtmlText(it) }
            ?.let(::FritzHtmlTransferableData)
            ?.let(::listOf)
            ?: emptyList()


    override fun processTransferableData(
        project: Project,
        editor: Editor,
        bounds: RangeMarker,
        caretOffset: Int,
        indented: Ref<in Boolean>,
        values: List<TextBlockTransferableData>
    ) {
        val doc = editor.document
        val mgr = PsiDocumentManager.getInstance(project)
        val file = mgr.getPsiFile(doc) ?: return

        if (!file.name.endsWith(KT_EXT) || !isHtmlText(doc.getText(bounds.asTextRange(doc)).trim()) || !shouldConvert(
                project
            )
        ) return

        val dsl = values.filterIsInstance<FritzHtmlTransferableData>()
            .firstOrNull()
            ?.htmlText
            ?.let(Fritz2Converter::convertToDsl)
            ?: return

        WriteCommandAction.runWriteCommandAction(
            project,
            Fritz2Bundle.message("dialog.button.paste.convert"),
            null,
            {
                replaceSelection(doc, bounds, dsl)
                mgr.commitDocument(doc)
                if (insertMissingImports(file, doc)) {
                    mgr.commitDocument(doc)
                }
                CodeStyleManager.getInstance(project).reformatText(file, 0, doc.textLength)
            }
        )
    }

    private fun shouldConvert(project: Project): Boolean =
        Messages.YES == Messages.showYesNoDialog(
            project,
            Fritz2Bundle.message(Fritz2Bundle.DIALOG_MESSAGE),
            Fritz2Bundle.message(Fritz2Bundle.DIALOG_TITLE),
            Fritz2Bundle.message(Fritz2Bundle.DIALOG_BUTTON_CONVERT),
            Fritz2Bundle.message(Fritz2Bundle.DIALOG_BUTTON_PASTE_RAW),
            Messages.getQuestionIcon()
        )

    private fun replaceSelection(doc: com.intellij.openapi.editor.Document, bounds: RangeMarker, replacement: String) {
        val start = bounds.startOffset
        if (start >= 0 && bounds.endOffset <= doc.textLength && start <= bounds.endOffset) {
            doc.replaceString(start, bounds.endOffset, replacement)
        }
    }

    private fun insertMissingImports(file: PsiFile, doc: com.intellij.openapi.editor.Document): Boolean {
        val kt = file as? KtFile ?: return false
        val existing = kt.importDirectives
            .mapNotNull { it.importedFqName?.asString()?.takeIf(String::isNotEmpty)?.lowercase() }
            .toSet()
        val missing = neededImports
            .map { it.removePrefix(IMPORT_PREFIX).trim() }
            .filter(String::isNotEmpty)
            .filterNot { it.lowercase() in existing }
        if (missing.isEmpty()) return false

        val offset = kt.importList?.textRange?.startOffset
            ?: kt.packageDirective?.textRange?.endOffset
            ?: 0
        val block = buildImportBlock(missing)
        doc.insertString(offset, if (offset > 0) "\n$block\n\n" else "$block\n\n")
        return true
    }

    private fun buildImportBlock(imports: List<String>): String = imports.joinToString("\n") { "$IMPORT_PREFIX$it" }

    private fun RangeMarker.asTextRange(doc: com.intellij.openapi.editor.Document) =
        TextRange(startOffset, endOffset).coerceIn(doc)

    private fun TextRange.coerceIn(doc: com.intellij.openapi.editor.Document) =
        takeIf { startOffset >= 0 && endOffset <= doc.textLength && startOffset <= endOffset }
            ?: TextRange(0, 0)

    private fun isHtmlText(text: String): Boolean =
        text.indexOf('<').takeIf { it >= 0 }?.let { firstTagIndex ->
            text.substring(firstTagIndex).trim().let { trimmed ->
                when {
                    trimmed.isBlank() -> false
                    ">" !in trimmed -> false
                    FRAG_START_LC in trimmed.lowercase() -> true
                    else -> Jsoup.parseBodyFragment(trimmed).body().children().isNotEmpty()
                }
            }
        } ?: false

    companion object {
        private const val KT_EXT = ".kt"
        private const val IMPORT_PREFIX = "import "
        private const val FRAG_START_LC = "<!--startfragment-->"

        val neededImports: Array<String> = arrayOf(
            "import dev.fritz2.core.*",
            "import kotlinx.coroutines.flow.*",
        )
    }
}
