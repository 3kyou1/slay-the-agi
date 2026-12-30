package aimod.common.relics;

import aimod.AIMod;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.actions.common.GainBlockAction;
import com.megacrit.cardcrawl.actions.common.RelicAboveCreatureAction;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.powers.AbstractPower;
import com.megacrit.cardcrawl.powers.ArtifactPower;
import com.megacrit.cardcrawl.powers.MetallicizePower;
import com.megacrit.cardcrawl.powers.PlatedArmorPower;
import com.megacrit.cardcrawl.powers.StrengthPower;
import com.megacrit.cardcrawl.powers.ThornsPower;

/**
 * 罕见遗物 U06：CosyVoice 零样本克隆。
 * 每场 1 次，敌人首次给自己上正面 Buff 时，零样本克隆 1 层同款 Buff 给自己（特殊机制 Buff 兜底转为 +2 力量与 6 格挡）。
 */
public class CosyVoiceCloneRelic extends BaseRelic {

    public static final String ID = AIMod.makeID("CosyVoiceClone");
    private static final String IMG = AIMod.commonImagePath("relics/cosyvoice_clone.png");
    private static final String OUTLINE = AIMod.commonImagePath("relics/outline/cosyvoice_clone.png");

    private boolean triggeredThisCombat = false;

    public CosyVoiceCloneRelic() {
        super(ID, IMG, OUTLINE, RelicTier.UNCOMMON, LandingSound.MAGICAL);
    }

    @Override
    public void atBattleStart() {
        triggeredThisCombat = false;
        grayscale = false;
    }

    public void onEnemyGainedBuff(AbstractPower enemyPower) {
        if (triggeredThisCombat || enemyPower == null) {
            return;
        }
        triggeredThisCombat = true;
        grayscale = true;
        flash();
        addToBot(new RelicAboveCreatureAction(AbstractDungeon.player, this));

        String pid = enemyPower.ID;
        if (StrengthPower.POWER_ID.equals(pid)) {
            addToBot(new ApplyPowerAction(AbstractDungeon.player, AbstractDungeon.player,
                    new StrengthPower(AbstractDungeon.player, 1), 1));
        } else if (PlatedArmorPower.POWER_ID.equals(pid)) {
            addToBot(new ApplyPowerAction(AbstractDungeon.player, AbstractDungeon.player,
                    new PlatedArmorPower(AbstractDungeon.player, 2), 2));
        } else if (MetallicizePower.POWER_ID.equals(pid)) {
            addToBot(new ApplyPowerAction(AbstractDungeon.player, AbstractDungeon.player,
                    new MetallicizePower(AbstractDungeon.player, 2), 2));
        } else if (ThornsPower.POWER_ID.equals(pid)) {
            addToBot(new ApplyPowerAction(AbstractDungeon.player, AbstractDungeon.player,
                    new ThornsPower(AbstractDungeon.player, 2), 2));
        } else if (ArtifactPower.POWER_ID.equals(pid)) {
            addToBot(new ApplyPowerAction(AbstractDungeon.player, AbstractDungeon.player,
                    new ArtifactPower(AbstractDungeon.player, 1), 1));
        } else {
            addToBot(new ApplyPowerAction(AbstractDungeon.player, AbstractDungeon.player,
                    new StrengthPower(AbstractDungeon.player, 1), 1));
            addToBot(new GainBlockAction(AbstractDungeon.player, AbstractDungeon.player, 6));
        }
    }

    @Override
    public void onVictory() {
        grayscale = false;
    }
}
