package aimod.common.relics;

import aimod.AIMod;
import com.megacrit.cardcrawl.actions.common.DrawCardAction;
import com.megacrit.cardcrawl.actions.common.RelicAboveCreatureAction;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;

/**
 * Boss 遗物 B03：NVIDIA B200 卡王。
 * 每回合 +1 能量，每场战斗首回合额外抽 1 张牌；代价：战斗胜利掉落金币 -35%（由 CommonRelicHooksPatch 生效）。
 */
public class NvidiaB200Relic extends BaseRelic {

    public static final String ID = AIMod.makeID("NvidiaB200");
    private static final String IMG = AIMod.commonImagePath("relics/nvidia_b200.png");
    private static final String OUTLINE = AIMod.commonImagePath("relics/outline/nvidia_b200.png");

    public NvidiaB200Relic() {
        super(ID, IMG, OUTLINE, RelicTier.BOSS, LandingSound.HEAVY);
    }

    @Override
    public void onEquip() {
        AbstractDungeon.player.energy.energyMaster += 1;
    }

    @Override
    public void onUnequip() {
        AbstractDungeon.player.energy.energyMaster -= 1;
    }

    @Override
    public void atBattleStart() {
        flash();
        addToBot(new RelicAboveCreatureAction(AbstractDungeon.player, this));
        addToBot(new DrawCardAction(AbstractDungeon.player, 1));
    }
}
