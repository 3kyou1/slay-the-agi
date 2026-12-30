package aimod.common.relics;

import aimod.AIMod;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.DamageAction;
import com.megacrit.cardcrawl.actions.common.GainBlockAction;
import com.megacrit.cardcrawl.actions.common.RelicAboveCreatureAction;
import com.megacrit.cardcrawl.actions.common.RemoveAllBlockAction;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.monsters.AbstractMonster;

/**
 * 稀有遗物 R01：宇树人形机甲 G1。
 * 开战获得 12 格挡；每连续 2 回合未掉血，发动回旋踢粉碎随机敌人全部格挡并造成 10 点伤害。
 */
public class UnitreeG1Relic extends BaseRelic {

    public static final String ID = AIMod.makeID("UnitreeG1");
    private static final String IMG = AIMod.commonImagePath("relics/unitree_g1.png");
    private static final String OUTLINE = AIMod.commonImagePath("relics/outline/unitree_g1.png");

    private boolean damagedLastTurn = false;
    private boolean firstTurn = true;

    public UnitreeG1Relic() {
        super(ID, IMG, OUTLINE, RelicTier.RARE, LandingSound.HEAVY);
    }

    @Override
    public void atBattleStart() {
        counter = 0;
        damagedLastTurn = false;
        firstTurn = true;
        flash();
        addToBot(new RelicAboveCreatureAction(AbstractDungeon.player, this));
        addToBot(new GainBlockAction(AbstractDungeon.player, AbstractDungeon.player, 12));
    }

    @Override
    public void wasHPLost(int damageAmount) {
        if (damageAmount > 0) {
            damagedLastTurn = true;
            counter = 0;
        }
    }

    @Override
    public void atTurnStart() {
        if (firstTurn) {
            firstTurn = false;
            return;
        }
        if (!damagedLastTurn) {
            counter += 1;
            if (counter >= 2) {
                counter = 0;
                AbstractMonster target = AbstractDungeon.getMonsters().getRandomMonster(null, true, AbstractDungeon.cardRandomRng);
                if (target != null) {
                    flash();
                    addToBot(new RelicAboveCreatureAction(target, this));
                    addToBot(new RemoveAllBlockAction(target, AbstractDungeon.player));
                    addToBot(new DamageAction(
                            target,
                            new DamageInfo(AbstractDungeon.player, 10, DamageInfo.DamageType.THORNS),
                            AbstractGameAction.AttackEffect.BLUNT_HEAVY
                    ));
                }
            }
        }
        damagedLastTurn = false;
    }

    @Override
    public void onVictory() {
        counter = -1;
    }
}
