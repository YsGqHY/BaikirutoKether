package kim.hhhhhy.baikiruto.kether.script.cache

import org.tabooproject.baikiruto.core.ScriptCacheStats
import taboolib.module.kether.Script
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicLong

data class CachedScript(
    val normalizedSource: String,
    val wrappedSource: String,
    val quest: Script
)

object KetherScriptCache {

    private val cachedScripts = ConcurrentHashMap<String, CachedScript>()
    private val invokeHits = AtomicLong(0)
    private val invokeMisses = AtomicLong(0)
    private val totalCompilations = AtomicLong(0)
    private val totalCompilationNanos = AtomicLong(0)

    fun get(scriptId: String): CachedScript? {
        return cachedScripts[scriptId]
    }

    fun put(scriptId: String, source: String, wrappedSource: String, compiled: Script): CachedScript {
        return CachedScript(
            normalizedSource = source,
            wrappedSource = wrappedSource,
            quest = compiled
        ).also { cachedScript ->
            cachedScripts[scriptId] = cachedScript
        }
    }

    fun recordHit() {
        invokeHits.incrementAndGet()
    }

    fun recordMiss() {
        invokeMisses.incrementAndGet()
    }

    fun recordCompilation(compilationNanos: Long) {
        totalCompilations.incrementAndGet()
        totalCompilationNanos.addAndGet(compilationNanos)
    }

    fun invalidate(id: String) {
        cachedScripts.remove(id)
    }

    fun invalidateByPrefix(prefix: String) {
        cachedScripts.keys
            .filter { scriptId -> scriptId.startsWith(prefix) }
            .forEach(cachedScripts::remove)
    }

    fun clear() {
        cachedScripts.clear()
        invokeHits.set(0)
        invokeMisses.set(0)
        totalCompilations.set(0)
        totalCompilationNanos.set(0)
    }

    fun stats(): ScriptCacheStats {
        return ScriptCacheStats(
            cacheSize = cachedScripts.size,
            invokeHits = invokeHits.get(),
            invokeMisses = invokeMisses.get(),
            totalCompilations = totalCompilations.get(),
            totalCompilationNanos = totalCompilationNanos.get()
        )
    }
}
