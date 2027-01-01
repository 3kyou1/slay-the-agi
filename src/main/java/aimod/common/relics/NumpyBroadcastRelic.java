package aimod.common.relics;

import aimod.AIMod;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.DamageAllEnemiesAction;
import com.megacrit.cardcrawl.actions.utility.UseCardAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;

/**
 * 普通遗物 C08：NumPy 矩阵广播。
 * 每当你打出群体攻击牌时，对所有敌人额外造成 3 点矩阵广播伤害。
 */
public class NumpyBroadcastRelic extends BaseRelic {

    public static final String ID = AIMod.makeID("NumpyBroadcast");
    private static final String IMG = AIMod.commonImagePath("relics/numpy_broadcast.png");
    private static final String OUTLINE = AIMod.commonImagePath("relics/outline/numpy_broadcast.png");

    public NumpyBroadcastRelic() {
        super(ID, IMG, OUTLINE, RelicTier.COMMON, LandingSound.FLAT);
    }

    @Override
    public void onUseCard(AbstractCard targetCard, UseCardAction useCardAction) {
        if (targetCard.type == AbstractCard.CardType.ATTACK
                && (targetCard.target == AbstractCard.CardTarget.ALL_ENEMY
                    || targetCard.target == AbstractCard.CardTarget.ALL)) {
            flash();
            addToBot(new DamageAllEnemiesAction(
                    AbstractDungeon.player,
                    DamageInfo.createDamageMatrix(3, true),
                    DamageInfo.DamageType.THORNS,
                    AbstractGameAction.AttackEffect.SLASH_HORIZONTAL
            ));
        }
    }
}
