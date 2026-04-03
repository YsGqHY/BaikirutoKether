package kim.hhhhhy.baikiruto.kether.script.context

import org.bukkit.command.CommandSender
import org.bukkit.entity.Player
import taboolib.common.platform.function.adaptCommandSender
import taboolib.module.kether.Script
import taboolib.module.kether.ScriptContext

object KetherContextBridge {

    fun createContext(
        scriptId: String,
        sender: CommandSender?,
        variables: Map<String, Any?>,
        script: Script
    ): ScriptContext {
        val resolvedVariables = LinkedHashMap<String, Any?>()
        resolvedVariables["sender"] = sender
        if (sender is Player && "player" !in variables) {
            resolvedVariables["player"] = sender
        }
        resolvedVariables.putAll(variables)

        return ScriptContext.create(script) {
            id = scriptId
            if (sender != null) {
                this.sender = adaptCommandSender(sender)
            }
            resolvedVariables.forEach { (key, value) ->
                this[key] = value
            }
        }
    }
}
