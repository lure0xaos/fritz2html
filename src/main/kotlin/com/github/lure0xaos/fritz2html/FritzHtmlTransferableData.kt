package com.github.lure0xaos.fritz2html

import com.intellij.codeInsight.editorActions.TextBlockTransferableData
import java.awt.datatransfer.DataFlavor

class FritzHtmlTransferableData(val htmlText: String) : TextBlockTransferableData {
    override fun getFlavor(): DataFlavor = DataFlavor.stringFlavor
    override fun getOffsetCount(): Int = 0
    override fun setOffsets(offsets: IntArray, index: Int): Int = index
    override fun getOffsets(offsets: IntArray, index: Int): Int = index
}