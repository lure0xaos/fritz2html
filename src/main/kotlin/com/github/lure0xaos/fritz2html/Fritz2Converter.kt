package com.github.lure0xaos.fritz2html

import org.jsoup.Jsoup
import org.jsoup.nodes.Element
import org.jsoup.nodes.Node
import org.jsoup.nodes.TextNode

object Fritz2Converter {
    private const val FRAG_START = "<!--StartFragment-->"
    private const val FRAG_END = "<!--EndFragment-->"
    private const val ID = "id"
    private const val CLASS = "class"
    private const val STYLE = "style"
    private const val SVG = "svg"
    private const val CUSTOM = "custom"
    private const val INLINE_STYLE = "inlineStyle"
    private const val ATTR = "attr"
    private const val NL = "\n"

    fun convertToDsl(html: String): String = buildString {
        html.clipFrag().tagOnly().let(Jsoup::parse)
            .body().childNodes()
            .forEach { it.appendDsl(this) }
    }.trimEnd()

    private fun Node.appendDsl(sb: StringBuilder, inSvgScope: Boolean = false) {
        when (this) {
            is Element -> appendEl(sb, inSvgScope)
            is TextNode -> appendText(sb)
        }
    }

    private fun Element.appendEl(sb: StringBuilder, inSvgScope: Boolean) {
        val tagLower = tagName().lowercase()
        val svgScope = inSvgScope || tagLower == SVG

        sb.append(tagCall(tagLower, svgScope)).append(" {\n")
        appendAttrs(sb, svgScope)
        childNodes().forEach { it.appendDsl(sb, svgScope) }
        sb.append("}\n")
    }

    private fun Element.appendAttrs(sb: StringBuilder, svgScope: Boolean) {
        attributes().forEach { (key, value) ->
            when (val normalized = key.lowercase()) {
                ID, CLASS -> Unit
                STYLE -> sb.appendLine("$INLINE_STYLE(${value.kotlinStringLiteral()})")
                else -> sb.append(attrLine(key, normalized, value, svgScope))
            }
        }
    }

    private fun Element.tagCall(tagLower: String, svgScope: Boolean): String {
        val cust = isCustomTag(tagLower, svgScope)
        val cls = className().takeIf(String::isNotEmpty)
        val id = id().takeIf(String::isNotEmpty)
        val args = when {
            cls == null && id == null -> null
            cls != null && id != null -> "${cls.kotlinStringLiteral()}, ${id.kotlinStringLiteral()}"
            id != null -> "$ID = ${id.kotlinStringLiteral()}"
            else -> "baseClass = ${cls!!.kotlinStringLiteral()}"
        }

        return buildString {
            if (cust) append(CUSTOM).append("(").append(tagName().kotlinStringLiteral())
            else append(tagName())
            when {
                cust && args == null -> append(")")
                cust -> append(", ").append(args).append(")")
                args != null -> append("(").append(args).append(")")
            }
        }
    }

    private fun TextNode.appendText(sb: StringBuilder) {
        wholeText.trim('\r', '\n').takeIf(String::isNotBlank)
            ?.let { sb.append('+').append(it.kotlinStringLiteral()).append(NL) }
    }

    private fun isCustomTag(tagLower: String, isSvgTag: Boolean): Boolean =
        tagLower in Fritz2Compatibility.customTags ||
            (isSvgTag && tagLower !in Fritz2Compatibility.svgTagsWithDirectFactories) ||
                '-' in tagLower

    private fun attrLine(orig: String, norm: String, value: String, svgScope: Boolean): String =
        when {
            svgScope -> "$ATTR(${orig.kotlinStringLiteral()}, ${value.kotlinStringLiteral()})\n"
            norm in Fritz2Compatibility.intAttributes -> value.toIntOrNull()
                ?.let { "$norm($it)\n" }
                ?: attrCall(orig, norm, value)

            else -> attrCall(orig, norm, value)
        }

    private fun String.clipFrag(): String =
        indexOf(FRAG_START, ignoreCase = true)
            .takeIf { it >= 0 }
            ?.let { startIndex ->
                val contentStart = startIndex + FRAG_START.length
                indexOf(FRAG_END, startIndex = contentStart, ignoreCase = true)
                    .takeIf { it >= 0 }
                    ?.let { substring(contentStart, it) }
                    ?: substring(contentStart)
            }
            ?: this

    private fun String.tagOnly(): String =
        indexOf('<').takeIf { it >= 0 }
            ?.let { substring(it).trim() }
            ?: trim()

    private fun attrCall(orig: String, norm: String, value: String): String =
        Fritz2Compatibility.attributeToFunctionMap[norm]
            ?.let { "$it(${value.kotlinStringLiteral()})\n" }
            ?: "$ATTR(${orig.kotlinStringLiteral()}, ${value.kotlinStringLiteral()})\n"

    private fun String.kotlinStringLiteral(): String =
        buildString(length + 8) {
            append("\"")
            this@kotlinStringLiteral.forEach { char ->
                when (char) {
                    '\\' -> append("\\\\")
                    '\"' -> append("\\\"")
                    '\n' -> append("\\n")
                    '\r' -> append("\\r")
                    '\t' -> append("\\t")
                    '$' -> append("\\$")
                    else -> append(char)
                }
            }
            append("\"")
        }
}
