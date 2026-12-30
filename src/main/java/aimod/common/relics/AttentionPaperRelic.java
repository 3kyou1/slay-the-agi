package aimod.common.relics;

import aimod.AIMod;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.DamageRandomEnemyAction;
import com.megacrit.cardcrawl.actions.common.GainBlockAction;
import com.megacrit.cardcrawl.actions.utility.UseCardAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;

/**
 * 稀有遗物 R06：《Attention Is All You Need》原稿。
 * 每当你打出一张与上一张牌同类型的牌时，获得 2 格挡并对随机敌人造成 3 点伤害。
 */
public class AttentionPaperRelic extends BaseRelic {

    public static final String ID = AIMod.makeID("AttentionPaper");
    private static final String IMG = AIMod.commonImagePath("relics/attention_paper.png");
    private static final String OUTLINE = AIMod.commonImagePath("relics/outline/attention_paper.png");

    private AbstractCard.CardType lastCardType = null;

    public AttentionPaperRelic() {
        super(ID, IMG, OUTLINE, RelicTier.RARE, LandingSound.FLAT);
    }

    @Override
    public void atBattleStart() {
        lastCardType = null;
    }

    @Override
    public void onUseCard(AbstractCard targetCard, UseCardAction useCardAction) {
        if (lastCardType != null && targetCard.type == lastCardType) {
            flash();
            addToBot(new GainBlockAction(AbstractDungeon.player, AbstractDungeon.player, 2));
            addToBot(new DamageRandomEnemyAction(
                    new DamageInfo(AbstractDungeon.player, 3, DamageInfo.DamageType.THORNS),
                    AbstractGameAction.AttackEffect.LIGHTNING
            ));
        }
        lastCardType = targetCard.type;
    }
}
