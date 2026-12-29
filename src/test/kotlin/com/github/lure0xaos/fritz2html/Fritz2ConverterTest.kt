package com.github.lure0xaos.fritz2html

import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertFalse

class Fritz2ConverterTest {

    @Test
    fun convertsCustomTagsAndEscapesStringContent() {
        val html = """<my-widget data-title='He said "hi" and cost $5'>Click me</my-widget>"""

        val output = Fritz2Converter.convertToDsl(html)

        assertContains(output, """custom("my-widget")""")
        assertContains(output, """attr("data-title", "He said \"hi\" and cost \$5")""")
        assertContains(output, "+\"Click me\"")
    }

    @Test
    fun preservesSignificantTextWhitespace() {
        val html = "<p> hello </p>"

        val output = Fritz2Converter.convertToDsl(html)

        assertContains(output, "+\" hello \"")
    }

    @Test
    fun stripsClipboardFragmentMarkersCaseInsensitively() {
        val html = "<!--startfragment--><div>Hi</div><!--endfragment-->"

        val output = Fritz2Converter.convertToDsl(html)

        assertContains(output, "div {")
        assertContains(output, "+\"Hi\"")
    }

    @Test
    fun fallsBackToCustomForMissingSmallTag() {
        val output = Fritz2Converter.convertToDsl("<small>tiny</small>")

        assertContains(output, """custom("small")""")
        assertContains(output, "+\"tiny\"")
    }

    @Test
    fun customTagsKeepArgumentsInsideSingleCall() {
        val output = Fritz2Converter.convertToDsl("""<symbol id="check2"></symbol>""")

        assertContains(output, """custom("symbol", id = "check2")""")
    }

    @Test
    fun usesCustomSvgElementsAndNumericDimensionAttributes() {
        val output = Fritz2Converter.convertToDsl(
            """<svg width="24" height="24"><rect width="10" height="20" vector-effect="non-scaling-stroke"/></svg>"""
        )

        assertContains(output, "svg {")
        assertContains(output, """custom("rect")""")
        assertContains(output, """attr("width", "10")""")
        assertContains(output, """attr("height", "20")""")
        assertContains(output, """attr("vector-effect", "non-scaling-stroke")""")
    }

    @Test
    fun doesNotRequireDomHtmlImportForGeneratedDsl() {
        assertFalse(
            neededImports.any { it.contains("dev.fritz2.dom.html") },
            "Generated imports should not reference dev.fritz2.dom.html"
        )
    }
}
