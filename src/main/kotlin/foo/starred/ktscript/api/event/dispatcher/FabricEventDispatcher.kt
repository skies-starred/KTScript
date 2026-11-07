package foo.starred.ktscript.api.event.dispatcher

import foo.starred.ktscript.api.event.impl.*
import foo.starred.ktscript.core.annotation.impl.LoadableKTScriptModule
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientEntityEvents
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents
import net.fabricmc.fabric.api.client.screen.v1.ScreenKeyboardEvents
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents

@LoadableKTScriptModule
object FabricEventDispatcher {
    init {
        ScreenEvents.BEFORE_INIT.register { _, screen, _, _ ->
            ScreenMouseEvents.allowMouseClick(screen).register { _, event ->
                !GuiEvent.Input.Mouse.Press(event).post()
            }

            ScreenMouseEvents.allowMouseRelease(screen).register { _, event ->
                !GuiEvent.Input.Mouse.Release(event).post()
            }

            ScreenMouseEvents.allowMouseScroll(screen).register { _, _, _, _, amount ->
                !GuiEvent.Input.Mouse.Scroll(amount).post()
            }

            ScreenKeyboardEvents.allowKeyPress(screen).register { _, event ->
                !GuiEvent.Input.Key.Press(event).post()
            }

            ScreenKeyboardEvents.allowKeyRelease(screen).register { _, event ->
                !GuiEvent.Input.Key.Release(event).post()
            }
        }

        LevelRenderEvents.END_MAIN.register { context ->
            WorldRenderEvent.Last(context).post()
        }

        ItemTooltipCallback.EVENT.register { stack, _, _, components ->
            GuiEvent.Tooltip.Render(stack, components).post()
        }

        ClientEntityEvents.ENTITY_LOAD.register { entity, _ ->
            EntityEvent.Load(entity).post()
        }

        ClientEntityEvents.ENTITY_UNLOAD.register { entity, _ ->
            EntityEvent.Unload(entity).post()
        }

        ClientTickEvents.START_CLIENT_TICK.register { _ ->
            TickEvent.Client.Start.post()
        }

        ClientTickEvents.END_CLIENT_TICK.register { _ ->
            TickEvent.Client.End.post()
        }

        ClientReceiveMessageEvents.ALLOW_GAME.register { component, bool ->
            if (bool) return@register true
            !MessageEvent.Chat.Intercept(component).post()
        }
    }
}
