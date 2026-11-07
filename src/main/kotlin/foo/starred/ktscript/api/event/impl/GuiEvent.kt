@file:Suppress("Unused")

package foo.starred.ktscript.api.event.impl

import foo.starred.kbus.data.event.traits.KBusCancellableTrait
import foo.starred.kontext.api.format.extension.string.stripped
import foo.starred.ktscript.api.event.core.KTScriptEvent
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.screens.Screen
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen
import net.minecraft.client.input.KeyEvent
import net.minecraft.client.input.MouseButtonEvent
import net.minecraft.network.chat.Component
import net.minecraft.world.inventory.ContainerInput
import net.minecraft.world.inventory.Slot
import net.minecraft.world.item.ItemStack

sealed class GuiEvent {
    sealed class Render {
        sealed class Any {
            data class Pre(
                val graphics: GuiGraphicsExtractor
            ) : KTScriptEvent()

            data class Main(
                val graphics: GuiGraphicsExtractor
            ) : KTScriptEvent()

            data class Post(
                val graphics: GuiGraphicsExtractor
            ) : KTScriptEvent()
        }

        sealed class Screen {
            data class Pre(
                val graphics: GuiGraphicsExtractor
            ) : KTScriptEvent(), KBusCancellableTrait

            data class Post(
                val graphics: GuiGraphicsExtractor
            ) : KTScriptEvent()
        }
    }

    sealed class Open {
        data class Container(
            val screen: AbstractContainerScreen<*>
        ) : KTScriptEvent() {
            val stripped = screen.title.stripped()
        }

        data class Any(
            val screen: Screen
        ) : KTScriptEvent() {
            val stripped = screen.title.stripped()
        }
    }

    sealed class Close {
        data class Container(
            val screen: AbstractContainerScreen<*>
        ) : KTScriptEvent() {
            val stripped = screen.title.stripped()
        }

        data class Any(
            val screen: Screen
        ) : KTScriptEvent() {
            val stripped = screen.title.stripped()
        }
    }

    sealed class Slots {
        sealed class Render {
            sealed class Any {
                data class Pre(
                    val graphics: GuiGraphicsExtractor,
                    val slot: Slot
                ) : KTScriptEvent(), KBusCancellableTrait

                data class Post(
                    val graphics: GuiGraphicsExtractor,
                    val slot: Slot
                ) : KTScriptEvent()
            }

            sealed class Menu {
                data class Start(
                    val graphics: GuiGraphicsExtractor
                ) : KTScriptEvent(), KBusCancellableTrait

                data class End(
                    val graphics: GuiGraphicsExtractor
                ) : KTScriptEvent()
            }

            sealed class Hotbar {
                data class Pre(
                    val graphics: GuiGraphicsExtractor,
                    val item: ItemStack,
                    val x: Int,
                    val y: Int
                ) : KTScriptEvent(), KBusCancellableTrait

                data class Post(
                    val graphics: GuiGraphicsExtractor,
                    val item: ItemStack,
                    val x: Int,
                    val y: Int
                ) : KTScriptEvent()
            }
        }

        sealed class Input {
            data class Click(
                val slot: Slot?,
                val slotId: Int,
                val mouseButton: Int,
                val clickType: ContainerInput
            ) : KTScriptEvent(), KBusCancellableTrait

            data class Hover(
                val slot: Slot
            ) : KTScriptEvent()

            data class Unhover(
                val slot: Slot
            ) : KTScriptEvent()
        }
    }

    sealed class Items {
        sealed class Render {
            data class Pre(
                val graphics: GuiGraphicsExtractor,
                val item: ItemStack,
                val x: Int,
                val y: Int
            ) : KTScriptEvent()

            data class Post(
                val graphics: GuiGraphicsExtractor,
                val item: ItemStack,
                val x: Int,
                val y: Int
            ) : KTScriptEvent()
        }
    }

    sealed class Tooltip {
        data class Render(
            val item: ItemStack,
            val tooltip: MutableList<Component>
        ) : KTScriptEvent()
    }

    sealed class Input {
        sealed class Key {
            data class Press(
                val keyEvent: KeyEvent
            ) : KTScriptEvent(), KBusCancellableTrait

            data class Release(
                val keyEvent: KeyEvent
            ) : KTScriptEvent()
        }

        sealed class Mouse {
            data class Press(
                val keyEvent: MouseButtonEvent
            ) : KTScriptEvent(), KBusCancellableTrait

            data class Release(
                val keyEvent: MouseButtonEvent
            ) : KTScriptEvent()

            data class Scroll(
                val amount: Double
            ) : KTScriptEvent(), KBusCancellableTrait
        }
    }
}
