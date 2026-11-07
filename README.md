# KTScript

KTScript is a high-performance `.kts` script loader and runtime environment for Minecraft.

### Commands

- `/kts reload`: Recompiles and reloads all scripts
- `/kts files`: Opens the `config/KTScript/scripts/` directory

### Included Libraries

- [Cascade](https://github.com/skies-starred/cascade): UI rendering library (custom fonts, rounded shapes, layout engine).
- [Parallax](https://github.com/skies-starred/parallax): 3D rendering library (lines, bounding boxes, primitives).
- [Kontext](https://github.com/skies-starred/library): Abstraction, HTTP, and utility library.
- [KBus](https://github.com/skies-starred/kbus): Fast, type-safe event bus with trait and cancellation support.
- [Kommand](https://github.com/skies-starred/kommand): Brigadier command DSL.

### Script Structure

Scripts are organized by folder inside `config/KTScript/scripts/`:

- **Libraries (`library.kts`)**: Declared with `@file:Library(id = "...")`. Top-level variables and functions are directly accessible to any module depending on them, and declared classes can be imported.
- **Modules (`main.kts`)**: Declared with `@file:Module(...)`.
- Any additional `.kts` files in the folder or nested directories share the same package and are compiled together with the module or library.

---

### Examples

#### Library Script (`veryCoolLibrary/library.kts`)

```kotlin
@file:Library(
    id = "veryCoolLibrary",
    name = "Library that everyone loves",
    description = "Example Library",
    version = "1.0.0",
    author = "skies-starred"
)

class CoreHelper {
    fun format(text: String): String {
        return "[KTScript] $text"
    }
}

val helper = CoreHelper()

fun ping() {
    println(helper.format("pong"))
}
```

#### Module Script (`example/main.kts`)

```kotlin
@file:Module(
    name = "KTScript Module",
    description = "Example module",
    version = "1.0.0",
    author = "skies-starred",
    reloadable = true
)

@file:Dependencies(
    mods = ["fabricloader"], // array of mod ids
    libraries = ["veryCoolLibrary"], // array of library ids
    minecraft = [">=26.1"] // array of minecraft versions
)

import ktscript.scripts.veryCoolLibrary.CoreHelper // manually import classes
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.screens.Screen
import net.minecraft.network.protocol.game.ClientboundOpenScreenPacket

val directHelper = CoreHelper()

var counter by state {
    0 // persisted across reloads
}

counter += 1 // incremented on each reload

veryCoolLibrary.ping()
println(veryCoolLibrary.helper.format("Counter value: $counter"))

once("init") {
    println("Initialised once across reloads")
}

// Mixins!
hook<Minecraft>("setScreen", KTScriptHookAt.HEAD) { (screen: Screen?) ->
    println("Screen changed to: $screen")
}

on<PacketEvent.Receive, ClientboundOpenScreenPacket> {
    println("Opened screen: ${title.string}")
}

// Called on before reload
unload {
    println("Cleaning up on reload")
}
```
