package aimod.common.relics;

import aimod.AIMod;
import aimod.common.powers.VlmBoundingBoxPower;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.actions.common.RelicAboveCreatureAction;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.monsters.AbstractMonster;

/**
 * 普通遗物 C09：Qwen-VL Bounding Box。
 * 开战为血量最高的敌人贴上弱点红框：下一次攻击伤害 +50% 且无视格挡。
 */
public class QwenVlBboxRelic extends BaseRelic {

    public static final String ID = AIMod.makeID("QwenVlBbox");
    private static final String IMG = AIMod.commonImagePath("relics/qwen_vl_bbox.png");
    private static final String OUTLINE = AIMod.commonImagePath("relics/outline/qwen_vl_bbox.png");

    public QwenVlBboxRelic() {
        super(ID, IMG, OUTLINE, RelicTier.COMMON, LandingSound.MAGICAL);
    }

    @Override
    public void atBattleStart() {
        AbstractMonster target = null;
        for (AbstractMonster m : AbstractDungeon.getMonsters().monsters) {
            if (!m.isDeadOrEscaped() && (target == null || m.currentHealth > target.currentHealth)) {
                target = m;
            }
        }
        if (target != null) {
            flash();
            addToBot(new RelicAboveCreatureAction(target, this));
            addToBot(new ApplyPowerAction(target, AbstractDungeon.player, new VlmBoundingBoxPower(target)));
        }
    }
}
