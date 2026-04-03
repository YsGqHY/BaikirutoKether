package kim.hhhhhy.baikiruto.kether.bootstrap

import kim.hhhhhy.baikiruto.kether.script.KetherScriptType
import kim.hhhhhy.baikiruto.kether.script.cache.KetherScriptCache
import org.tabooproject.baikiruto.core.Baikiruto
import taboolib.common.LifeCycle
import taboolib.common.platform.Awake

object KetherScriptBootstrap {

    @Awake(LifeCycle.ENABLE)
    private fun registerScriptType() {
        Baikiruto.api().registerScriptType(KetherScriptType)
    }

    @Awake(LifeCycle.DISABLE)
    private fun unregisterScriptType() {
        try {
            val api = runCatching { Baikiruto.api() }.getOrNull()
            if (api?.getScriptType(KetherScriptType.id) === KetherScriptType) {
                api.unregisterScriptType(KetherScriptType.id)
            }
        } finally {
            KetherScriptCache.clear()
        }
    }
}
