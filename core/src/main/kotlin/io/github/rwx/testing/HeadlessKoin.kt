package io.github.rwx.testing

import io.github.rwx.AppLogger
import io.github.rwx.PlatformBridge
import io.github.rwx.PlatformStorage
import org.koin.core.context.GlobalContext
import org.koin.core.context.startKoin
import org.koin.dsl.module

/**
 * Starts the minimal Koin graph needed by the legacy engine in headless tests.
 *
 * <p>The desktop and Android launchers start Koin with a full platform module.
 * Headless tests only need [PlatformStorage] for transfer recovery and mod scanning.
 */
private fun <T> defaultProxy(type: Class<T>): T =
    java.lang.reflect.Proxy.newProxyInstance(
        type.classLoader,
        arrayOf(type)
    ) { _, method, _ ->
        when (method.returnType) {
            Boolean::class.javaPrimitiveType -> false
            Int::class.javaPrimitiveType -> 0
            Long::class.javaPrimitiveType -> 0L
            Float::class.javaPrimitiveType -> 0f
            Double::class.javaPrimitiveType -> 0.0
            else -> null
        }
    } as T

fun startHeadlessKoin(storage: PlatformStorage) {
    if (GlobalContext.getOrNull() != null) {
        return
    }
    startKoin {
        modules(
            module {
                single<PlatformStorage> { storage }
                single<PlatformBridge> { defaultProxy(PlatformBridge::class.java) }
                single<AppLogger> { defaultProxy(AppLogger::class.java) }
            }
        )
    }
}
