package aimod.common.relics;

import aimod.AIMod;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.DamageAction;
import com.megacrit.cardcrawl.actions.common.RelicAboveCreatureAction;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;

/**
 * 罕见遗物 U05：可灵 · 物理推演镜（Kling）。
 * 每场战斗抵消敌人首次超过 15 点的单段攻击伤害，并将一半伤害反弹回去。
 */
public class KlingPhysicsRelic extends BaseRelic {

    public static final String ID = AIMod.makeID("KlingPhysics");
    private static final String IMG = AIMod.commonImagePath("relics/kling_physics.png");
    private static final String OUTLINE = AIMod.commonImagePath("relics/outline/kling_physics.png");

    private boolean triggeredThisCombat = false;

    public KlingPhysicsRelic() {
        super(ID, IMG, OUTLINE, RelicTier.UNCOMMON, LandingSound.MAGICAL);
    }

    @Override
    public void atBattleStart() {
        triggeredThisCombat = false;
        grayscale = false;
    }

    @Override
    public int onAttackedToChangeDamage(DamageInfo info, int damageAmount) {
        if (!triggeredThisCombat
                && info != null
                && info.type == DamageInfo.DamageType.NORMAL
                && info.owner != null
                && info.owner != AbstractDungeon.player
                && damageAmount > 15) {
            triggeredThisCombat = true;
            grayscale = true;
            flash();
            addToTop(new RelicAboveCreatureAction(AbstractDungeon.player, this));
            int reflect = Math.max(1, damageAmount / 2);
            addToBot(new DamageAction(
                    info.owner,
                    new DamageInfo(AbstractDungeon.player, reflect, DamageInfo.DamageType.THORNS),
                    AbstractGameAction.AttackEffect.SLASH_HEAVY
            ));
            return 0;
        }
        return damageAmount;
    }

    @Override
    public void onVictory() {
        grayscale = false;
    }
}
