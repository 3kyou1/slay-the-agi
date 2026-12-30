package aimod.common.patches;

import aimod.common.relics.AscendCloudMatrixRelic;
import aimod.common.relics.CosyVoiceCloneRelic;
import aimod.common.relics.HuggingFacePlushRelic;
import aimod.common.relics.JensenLeatherJacketRelic;
import aimod.common.relics.LlamaFactoryRelic;
import aimod.common.relics.NvidiaB200Relic;
import aimod.common.relics.OneApiGatewayRelic;
import aimod.common.relics.UnslothFinetuneRelic;
import aimod.common.relics.WhisperAsrRelic;
import com.evacipated.cardcrawl.modthespire.lib.ByRef;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpireReturn;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.CardGroup;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.powers.AbstractPower;
import com.megacrit.cardcrawl.relics.AbstractRelic;
import com.megacrit.cardcrawl.rooms.AbstractRoom;
import com.megacrit.cardcrawl.rooms.MonsterRoom;
import com.megacrit.cardcrawl.rooms.ShopRoom;
import com.megacrit.cardcrawl.shop.ShopScreen;
import com.megacrit.cardcrawl.shop.StoreRelic;
import com.megacrit.cardcrawl.vfx.campfire.CampfireSmithEffect;

import java.lang.reflect.Field;

/**
 * 集中管理共用纯血 AI 遗物所需的全部轻量级 ModTheSpire 钩子，避免补丁文件碎片化。
 */
public class CommonRelicHooksPatch {

    /**
     * 1. NVIDIA B200：战斗胜利掉落金币 -35%。
     */
    @SpirePatch(clz = AbstractPlayer.class, method = "gainGold")
    public static class NvidiaB200GoldTaxPatch {
        @SpirePrefixPatch
        public static void prefix(AbstractPlayer __instance, @ByRef int[] amount) {
            if (amount[0] > 0
                    && __instance.hasRelic(NvidiaB200Relic.ID)
                    && AbstractDungeon.getCurrRoom() instanceof MonsterRoom
                    && AbstractDungeon.getCurrRoom().phase == AbstractRoom.RoomPhase.COMPLETE) {
                amount[0] = Math.max(0, (int) Math.floor(amount[0] * 0.65f));
            }
        }
    }

    /**
     * 2. 老黄的黑皮衣：统计在商店消费的累计金币。
     */
    @SpirePatch(clz = AbstractPlayer.class, method = "loseGold")
    public static class JensenSpendGoldPatch {
        @SpirePostfixPatch
        public static void postfix(AbstractPlayer __instance, int goldAmount) {
            if (goldAmount > 0 && AbstractDungeon.getCurrRoom() instanceof ShopRoom) {
                AbstractRelic relic = __instance.getRelic(JensenLeatherJacketRelic.ID);
                if (relic instanceof JensenLeatherJacketRelic) {
                    ((JensenLeatherJacketRelic) relic).onShopGoldSpent(goldAmount);
                }
            }
        }
    }

    /**
     * 3. 华为昇腾 CloudMatrix 384：禁止在商店购买遗物（自主可控，不靠外卡）。
     */
    @SpirePatch(clz = StoreRelic.class, method = "purchaseRelic")
    public static class AscendBlockShopRelicPatch {
        @SpirePrefixPatch
        public static SpireReturn<Void> prefix(StoreRelic __instance) {
            if (AscendCloudMatrixRelic.hasChipSanctionImmunity()) {
                AbstractRelic r = AbstractDungeon.player.getRelic(AscendCloudMatrixRelic.ID);
                if (r != null) {
                    r.flash();
                }
                return SpireReturn.Return(null);
            }
            return SpireReturn.Continue();
        }
    }

    /**
     * 4. One-API 聚合网关：商店全场 8 折。
     */
    @SpirePatch(clz = ShopScreen.class, method = "init")
    public static class OneApiShopDiscountPatch {
        @SpirePostfixPatch
        public static void postfix(ShopScreen __instance) {
            if (AbstractDungeon.player != null && AbstractDungeon.player.hasRelic(OneApiGatewayRelic.ID)) {
                __instance.applyDiscount(0.8f, true);
                AbstractRelic r = AbstractDungeon.player.getRelic(OneApiGatewayRelic.ID);
                if (r != null) {
                    r.flash();
                }
            }
        }
    }

    /**
     * 5. HuggingFace 抱抱脸玩偶：从主牌库移除卡牌时回 6 血并随机升级 1 牌。
     */
    @SpirePatch(clz = CardGroup.class, method = "removeCard", paramtypez = {AbstractCard.class})
    public static class HuggingFaceDeckRemovePatch {
        @SpirePostfixPatch
        public static void postfix(CardGroup __instance, AbstractCard c) {
            if (AbstractDungeon.player != null
                    && __instance == AbstractDungeon.player.masterDeck
                    && AbstractDungeon.player.hasRelic(HuggingFacePlushRelic.ID)) {
                AbstractRelic r = AbstractDungeon.player.getRelic(HuggingFacePlushRelic.ID);
                if (r instanceof HuggingFacePlushRelic) {
                    ((HuggingFacePlushRelic) r).onMasterDeckCardRemoved();
                }
            }
        }
    }

    /**
     * 6. Unsloth 零损微调器 & LLaMA-Factory 微调台：营火敲牌升级完成时触发。
     */
    @SpirePatch(clz = CampfireSmithEffect.class, method = "update")
    public static class CampfireSmithRelicsPatch {
        @SpirePostfixPatch
        public static void postfix(CampfireSmithEffect __instance) {
            if (!__instance.isDone || AbstractDungeon.player == null) {
                return;
            }
            AbstractRelic unsloth = AbstractDungeon.player.getRelic(UnslothFinetuneRelic.ID);
            if (unsloth instanceof UnslothFinetuneRelic) {
                ((UnslothFinetuneRelic) unsloth).onCampfireSmithFinished();
            }
            AbstractRelic llamaFactory = AbstractDungeon.player.getRelic(LlamaFactoryRelic.ID);
            if (llamaFactory instanceof LlamaFactoryRelic) {
                ((LlamaFactoryRelic) llamaFactory).onCampfireSmithFinished();
            }
        }
    }

    /**
     * 7. CosyVoice 零样本克隆 & Whisper 实时转录：监听敌我 Power 施加事件。
     */
    @SpirePatch(clz = ApplyPowerAction.class, method = "update")
    public static class PowerEventRelicsPatch {
        private static Field powerToApplyField;

        @SpirePrefixPatch
        public static void prefix(ApplyPowerAction __instance) {
            if (AbstractDungeon.player == null || __instance.target == null) {
                return;
            }
            try {
                if (powerToApplyField == null) {
                    powerToApplyField = ApplyPowerAction.class.getDeclaredField("powerToApply");
                    powerToApplyField.setAccessible(true);
                }
                AbstractPower power = (AbstractPower) powerToApplyField.get(__instance);
                if (power == null) {
                    return;
                }
                AbstractCreature target = __instance.target;
                AbstractCreature source = __instance.source;

                // Whisper: 敌方首次对玩家施加负面状态
                if (target == AbstractDungeon.player
                        && source != null
                        && source != AbstractDungeon.player
                        && power.type == AbstractPower.PowerType.DEBUFF) {
                    AbstractRelic whisper = AbstractDungeon.player.getRelic(WhisperAsrRelic.ID);
                    if (whisper instanceof WhisperAsrRelic) {
                        ((WhisperAsrRelic) whisper).onDebuffReceivedFromEnemy();
                    }
                }

                // CosyVoice: 敌方首次给自己上正面 Buff
                if (target != AbstractDungeon.player
                        && target.isPlayer == false
                        && power.type == AbstractPower.PowerType.BUFF) {
                    AbstractRelic cosy = AbstractDungeon.player.getRelic(CosyVoiceCloneRelic.ID);
                    if (cosy instanceof CosyVoiceCloneRelic) {
                        ((CosyVoiceCloneRelic) cosy).onEnemyGainedBuff(power);
                    }
                }
            } catch (Exception ignored) {
                // 避免反射异常中断战斗队列
            }
        }
    }
}
