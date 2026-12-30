package aimod.common.patches;

import aimod.AIMod;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;

import java.util.ArrayList;

/**
 * 纯血 AI 遗物池补丁：
 * 过滤原版通用遗物池，使游戏仅刷新本 Mod 的 AI 遗物（前缀 aimod:）。
 * 当某一稀有度池中已实现的 AI 遗物尚未达到安全阈值时，可自动保护或通过配置开关控制。
 */
@SpirePatch(clz = AbstractDungeon.class, method = "initializeRelicList")
public class PureAIRelicPoolPatch {

    /**
     * 总开关：true = 100% 纯血 AI 遗物池（移除全部原版通用遗物）。
     */
    public static boolean ENABLE_PURE_AI_RELIC_POOL = true;

    @SpirePostfixPatch
    public static void filterToPureAIRelics() {
        if (!ENABLE_PURE_AI_RELIC_POOL) {
            return;
        }
        filterPool(AbstractDungeon.commonRelicPool);
        filterPool(AbstractDungeon.uncommonRelicPool);
        filterPool(AbstractDungeon.rareRelicPool);
        filterPool(AbstractDungeon.shopRelicPool);
        filterPool(AbstractDungeon.bossRelicPool);
    }

    private static void filterPool(ArrayList<String> pool) {
        if (pool == null) {
            return;
        }
        String prefix = AIMod.MOD_ID + ":";
        pool.removeIf(id -> id == null || !id.startsWith(prefix));
    }
}
