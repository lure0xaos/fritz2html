package com.github.lure0xaos.fritz2html

import com.intellij.DynamicBundle
import org.jetbrains.annotations.PropertyKey
import java.util.function.Supplier

private const val BUNDLE_PATH = "messages.Fritz2Bundle"

object Fritz2Bundle : DynamicBundle(Fritz2Bundle::class.java, BUNDLE_PATH) {

    @JvmStatic
    fun message(@PropertyKey(resourceBundle = BUNDLE_PATH) key: String, vararg params: Any): String =
        messagePointer(key, *params).get()

    @JvmStatic
    fun messagePointer(@PropertyKey(resourceBundle = BUNDLE_PATH) key: String, vararg params: Any): Supplier<String> =
        getLazyMessage(key, *params)

    const val DIALOG_MESSAGE: String = "dialog.message"
    const val DIALOG_TITLE: String = "dialog.title"
    const val DIALOG_BUTTON_CONVERT: String = "dialog.button.convert"
    const val DIALOG_BUTTON_PASTE_RAW: String = "dialog.button.paste.raw"
}