package foo.starred.ktscript.api.hook.impl.instance

import foo.starred.ktscript.KTScriptInitializer
import foo.starred.ktscript.api.hook.context.KTScriptHookContext
import foo.starred.ktscript.api.hook.data.hook.KTScriptHookAt
import foo.starred.ktscript.api.hook.data.registration.KTScriptHookRegistration
import foo.starred.ktscript.api.hook.data.target.KTScriptHookTarget
import foo.starred.ktscript.api.hook.impl.transformer.KTScriptHookTransformer
import foo.starred.ktscript.api.hook.impl.dispatcher.KTScriptHookDispatcher
import net.bytebuddy.agent.ByteBuddyAgent
import java.lang.instrument.Instrumentation
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.atomic.AtomicInteger
import kotlin.collections.iterator

object KTScriptHookInstance {
    private val counter = AtomicInteger(0)
    private val instrumented = ConcurrentHashMap.newKeySet<String>()

    val targets = CopyOnWriteArrayList<KTScriptHookTarget>()
    val hooks = ConcurrentHashMap<Int, CopyOnWriteArrayList<KTScriptHookRegistration>>()

    val instrumentation: Instrumentation by lazy {
        ByteBuddyAgent.install()
    }

    init {
        try {
            instrumentation.addTransformer(KTScriptHookTransformer(), true)
        } catch (exception: Throwable) {
            KTScriptInitializer.LOGGER.error("Failed to register KTScriptHookTransformer", exception)
        }
    }

    @JvmStatic
    fun register(klass: Class<*>, method: String, descriptor: String? = null, at: KTScriptHookAt = HEAD, handler: KTScriptHookContext<Any?>.(KTScriptHookContext<Any?>) -> Unit): KTScriptHookRegistration {
        var target = targets.firstOrNull { candidate -> candidate.klass == klass.name && candidate.method == method && candidate.descriptor == descriptor }
        if (target == null) {
            target = KTScriptHookTarget(counter.getAndIncrement(), klass.name, method, descriptor)
            targets.add(target)
        }

        val registration = KTScriptHookRegistration(at, handler)
        val list = hooks.computeIfAbsent(target.id) { CopyOnWriteArrayList() }
        list.add(registration)
        KTScriptHookDispatcher.enable(target.id, list)

        if (!instrumented.add(target.key)) {
            return registration
        }

        try {
            instrumentation.retransformClasses(klass)
        } catch (exception: Throwable) {
            KTScriptInitializer.LOGGER.error("Failed to retransform ${target.key}", exception)
        }

        return registration
    }

    @JvmStatic
    fun unregister(registration: KTScriptHookRegistration) {
        for ((id, list) in hooks) {
            if (!list.remove(registration)) continue
            if (list.isNotEmpty()) continue

            KTScriptHookDispatcher.disable(id)
        }
    }
}
