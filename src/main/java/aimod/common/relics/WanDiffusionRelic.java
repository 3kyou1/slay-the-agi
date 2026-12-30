package aimod.common.relics;

import aimod.AIMod;
import aimod.common.cards.LatentNoiseCard;
import com.megacrit.cardcrawl.actions.common.MakeTempCardInHandAction;
import com.megacrit.cardcrawl.actions.common.RelicAboveCreatureAction;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;

/**
 * 普通遗物 C11：通义万相 · Diffusion 噪点。
 * 开战往手牌塞入 1 张 0 费「潜空间噪点」牌，留手每过 1 回合去噪 1 步，满 3 步蜕变为 25 点群体伤害神牌。
 */
public class WanDiffusionRelic extends BaseRelic {

    public static final String ID = AIMod.makeID("WanDiffusion");
    private static final String IMG = AIMod.commonImagePath("relics/wan_diffusion.png");
    private static final String OUTLINE = AIMod.commonImagePath("relics/outline/wan_diffusion.png");

    public WanDiffusionRelic() {
        super(ID, IMG, OUTLINE, RelicTier.COMMON, LandingSound.MAGICAL);
    }

    @Override
    public void atBattleStart() {
        flash();
        addToBot(new RelicAboveCreatureAction(AbstractDungeon.player, this));
        addToBot(new MakeTempCardInHandAction(new LatentNoiseCard(), 1));
    }
}
