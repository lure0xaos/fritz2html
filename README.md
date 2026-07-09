# HTML to Fritz2 DSL Converter 🚀

[![CI/CD Pipeline](https://github.com)](https://github.com)
[![JetBrains Plugins](https://shields.io)](https://jetbrains.com)
[![License](https://shields.io)](LICENSE)

A smart IntelliJ IDEA plugin that automatically intercepts pasted HTML code inside Kotlin files and instantly converts it into clean, idiomatic **Fritz2 DSL** markup.

---

## ✨ Features

- **Automated Paste Interception:** Just press `Ctrl+V` (or `Cmd+V`) in any Kotlin file (`.kt`) — the plugin will detect the HTML and prompt you to convert it.
- **Idiomatic Fritz2 Generation:**
    - Passes `baseClass` and `id` directly into the tag constructors (e.g., `div("flex p-4", "hero")`).
    - Maps standard HTML attributes (like `type`, `placeholder`, `href`) to correct type-safe Fritz2 functions.
- **Smart Auto-Imports:** Automatically injects `import dev.fritz2.core.*`, and `import kotlinx.coroutines.flow.*` if they are missing.
- **K2 Compiler Ready:** Built on top of the latest IntelliJ Platform SDK with full support for **K2 Mode / Analysis API**.
- **Conflict Free:** Respects your environment. Configured with `order="last"`, meaning it won't interrupt other HTML-to-any-DSL processors if they claim the pasted block first.

---

## 📸 Demo (How it Works)

### Input (Copied HTML)
```html
<div id="hero-section" class="flex p-4">
    <button type="button" data-bs-toggle="modal">Launch</button>
</div>
```

### Output (Pasted Kotlin Code)
```kotlin
import dev.fritz2.core.*
import kotlinx.coroutines.flow.*

div("flex p-4", "hero-section") {
    button {
        type("button")
        attr("data-bs-toggle", "modal")
        +"Launch"
    }
}
```

---

## 🛠️ Installation

### Option 1: Via JetBrains Marketplace (Recommended)
1. Open IntelliJ IDEA.
2. Go to `Settings` (or `Preferences` on macOS) -> `Plugins`.
3. Select the `Marketplace` tab and search for **HTML to Fritz2 DSL Converter**.
4. Click **Install** and restart the IDE if prompted.

### Option 2: From Disk
1. Download the latest `html-to-Fritz2-dsl-converter-X.Y.Z.zip` from the [Releases](https://github.com) page.
2. In IntelliJ IDEA, go to `Settings` -> `Plugins`.
3. Click the gear icon ⚙️ and select **Install Plugin from Disk...**.
4. Choose the downloaded ZIP archive.

---

## 🤝 Contributing

Contributions are highly welcome! If you find an unmapped standard attribute or a tag edge-case, please open an issue or submit a pull request.

### local Development
To run and test the plugin locally:
```bash
# Clone the repository
git clone https://github.com
cd Fritz2html

# Launch a sandbox IDEA instance with the plugin active
./gradlew runIde
```

---

## 📄 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

---

## 🙋‍♂️ Support & Feedback
If you encounter any unexpected behaviors or internal errors, please use the built-in **Send Error Report** button inside the IDE crash dialog to report bugs directly via email, or create a GitHub Issue.
