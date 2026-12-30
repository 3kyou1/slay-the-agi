package aimod.common.relics;

import aimod.AIMod;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.DamageRandomEnemyAction;
import com.megacrit.cardcrawl.actions.common.GainBlockAction;
import com.megacrit.cardcrawl.actions.common.RelicAboveCreatureAction;
import com.megacrit.cardcrawl.actions.utility.UseCardAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;

/**
 * 商店遗物 S05：Ray 分布式调度器。
 * 每回合每打出 3 张攻击牌，额外对随机敌人造成 10 点伤害并获得 6 点格挡。
 */
public class RayDistributedRelic extends BaseRelic {

    public static final String ID = AIMod.makeID("RayDistributed");
    private static final String IMG = AIMod.commonImagePath("relics/ray_distributed.png");
    private static final String OUTLINE = AIMod.commonImagePath("relics/outline/ray_distributed.png");

    public RayDistributedRelic() {
        super(ID, IMG, OUTLINE, RelicTier.SHOP, LandingSound.CLINK);
    }

    @Override
    public void atTurnStart() {
        counter = 0;
    }

    @Override
    public void onUseCard(AbstractCard targetCard, UseCardAction useCardAction) {
        if (targetCard.type == AbstractCard.CardType.ATTACK) {
            counter += 1;
            if (counter >= 3) {
                counter = 0;
                flash();
                addToBot(new RelicAboveCreatureAction(AbstractDungeon.player, this));
                addToBot(new DamageRandomEnemyAction(
                        new DamageInfo(AbstractDungeon.player, 10, DamageInfo.DamageType.THORNS),
                        AbstractGameAction.AttackEffect.LIGHTNING
                ));
                addToBot(new GainBlockAction(AbstractDungeon.player, AbstractDungeon.player, 6));
            }
        }
    }

    @Override
    public void onVictory() {
        counter = -1;
    }
}
