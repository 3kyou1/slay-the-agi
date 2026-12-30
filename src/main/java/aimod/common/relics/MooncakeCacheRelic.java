package aimod.common.relics;

import aimod.AIMod;
import com.megacrit.cardcrawl.actions.common.GainEnergyAction;
import com.megacrit.cardcrawl.actions.common.RelicAboveCreatureAction;
import com.megacrit.cardcrawl.actions.utility.UseCardAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;

/**
 * 罕见遗物 U01：Mooncake 缓存池（KV-Cache Prefill/Decode 分离）。
 * 每回合首次打出耗能 >= 1 的非基础牌时，立刻返还 1 点能量（TTFT 归零）。
 */
public class MooncakeCacheRelic extends BaseRelic {

    public static final String ID = AIMod.makeID("MooncakeCache");
    private static final String IMG = AIMod.commonImagePath("relics/mooncake_cache.png");
    private static final String OUTLINE = AIMod.commonImagePath("relics/outline/mooncake_cache.png");

    private boolean triggeredThisTurn = false;

    public MooncakeCacheRelic() {
        super(ID, IMG, OUTLINE, RelicTier.UNCOMMON, LandingSound.MAGICAL);
    }

    @Override
    public void atTurnStart() {
        triggeredThisTurn = false;
        grayscale = false;
    }

    @Override
    public void onUseCard(AbstractCard targetCard, UseCardAction useCardAction) {
        if (!triggeredThisTurn
                && targetCard.rarity != AbstractCard.CardRarity.BASIC
                && targetCard.costForTurn >= 1) {
            triggeredThisTurn = true;
            grayscale = true;
            flash();
            addToBot(new RelicAboveCreatureAction(AbstractDungeon.player, this));
            addToBot(new GainEnergyAction(1));
        }
    }

    @Override
    public void onVictory() {
        grayscale = false;
    }
}
