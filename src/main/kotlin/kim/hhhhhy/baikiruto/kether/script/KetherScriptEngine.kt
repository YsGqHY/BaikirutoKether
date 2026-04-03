package kim.hhhhhy.baikiruto.kether.script

import kim.hhhhhy.baikiruto.kether.script.cache.CachedScript
import kim.hhhhhy.baikiruto.kether.script.cache.KetherScriptCache
import kim.hhhhhy.baikiruto.kether.script.context.KetherContextBridge
import org.bukkit.command.CommandSender
import taboolib.module.kether.parseKetherScript
import java.util.concurrent.CompletionException
import java.util.concurrent.ExecutionException

object KetherScriptEngine {

    fun invoke(
        content: String,
        scriptId: String,
        sender: CommandSender?,
        variables: Map<String, Any?>
    ): Any? {
        val cachedScript = resolveCompiledScript(content, scriptId, countInvocation = true)
        val context = KetherContextBridge.createContext(scriptId, sender, variables, cachedScript.quest)
        return try {
            context.runActions().join()
        } catch (ex: Throwable) {
            throw unwrapCompletionCause(ex)
        }
    }

    fun preheat(content: String, scriptId: String) {
        resolveCompiledScript(content, scriptId, countInvocation = false)
    }

    private fun resolveCompiledScript(
        content: String,
        scriptId: String,
        countInvocation: Boolean
    ): CachedScript {
        val normalizedSource = normalizeSource(content, scriptId)
        val cachedScript = KetherScriptCache.get(scriptId)
        if (cachedScript != null && cachedScript.normalizedSource == normalizedSource) {
            if (countInvocation) {
                KetherScriptCache.recordHit()
            }
            return cachedScript
        }
        if (countInvocation) {
            KetherScriptCache.recordMiss()
        }
        return compileAndCache(scriptId, normalizedSource)
    }

    private fun compileAndCache(scriptId: String, normalizedSource: String): CachedScript {
        val wrappedSource = wrapSource(normalizedSource)
        val startedAt = System.nanoTime()
        val script = wrappedSource.parseKetherScript()
        KetherScriptCache.recordCompilation(System.nanoTime() - startedAt)
        return KetherScriptCache.put(scriptId, normalizedSource, wrappedSource, script)
    }

    private fun normalizeSource(content: String, scriptId: String): String {
        val normalized = content
            .replace("\r\n", "\n")
            .replace('\r', '\n')
            .trim()
        require(normalized.isNotEmpty()) { "Kether script content cannot be blank. scriptId=$scriptId" }
        return normalized
    }

    private fun wrapSource(source: String): String {
        return if (source.startsWith("def ")) {
            source
        } else {
            "def main = { $source }"
        }
    }

    private fun unwrapCompletionCause(throwable: Throwable): Throwable {
        var current = throwable
        while ((current is CompletionException || current is ExecutionException) && current.cause != null) {
            current = current.cause!!
        }
        return current
    }
}
