package aimod.common.relics;

import aimod.AIMod;
import com.megacrit.cardcrawl.actions.common.DrawCardAction;
import com.megacrit.cardcrawl.actions.common.RelicAboveCreatureAction;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;

/**
 * 普通遗物 C03：uv（Rust 极速冷启动）。
 * 每场战斗第 1 回合额外抽 2 张牌。
 */
public class UvFastStartRelic extends BaseRelic {

    public static final String ID = AIMod.makeID("UvFastStart");
    private static final String IMG = AIMod.commonImagePath("relics/uv_fast_start.png");
    private static final String OUTLINE = AIMod.commonImagePath("relics/outline/uv_fast_start.png");

    public UvFastStartRelic() {
        super(ID, IMG, OUTLINE, RelicTier.COMMON, LandingSound.FLAT);
    }

    @Override
    public void atBattleStart() {
        flash();
        addToBot(new RelicAboveCreatureAction(AbstractDungeon.player, this));
        addToBot(new DrawCardAction(AbstractDungeon.player, 2));
    }
}
