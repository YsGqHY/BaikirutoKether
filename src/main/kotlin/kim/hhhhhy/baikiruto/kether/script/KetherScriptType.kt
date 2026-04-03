package kim.hhhhhy.baikiruto.kether.script

import kim.hhhhhy.baikiruto.kether.script.cache.KetherScriptCache
import org.bukkit.command.CommandSender
import org.tabooproject.baikiruto.core.BaikirutoScriptType
import org.tabooproject.baikiruto.core.ScriptCacheStats

object KetherScriptType : BaikirutoScriptType {

    override val id: String = "kether"

    override fun invoke(
        content: String,
        scriptId: String,
        sender: CommandSender?,
        variables: Map<String, Any?>
    ): Any? {
        return KetherScriptEngine.invoke(content, scriptId, sender, variables)
    }

    override fun preheat(content: String, scriptId: String) {
        KetherScriptEngine.preheat(content, scriptId)
    }

    override fun invalidate(id: String) {
        KetherScriptCache.invalidate(id)
    }

    override fun invalidateByPrefix(prefix: String) {
        KetherScriptCache.invalidateByPrefix(prefix)
    }

    override fun cacheStats(): ScriptCacheStats {
        return KetherScriptCache.stats()
    }
}
