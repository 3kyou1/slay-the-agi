package aimod.factions.deepseek.cards;

import aimod.AIMod;
import aimod.common.cards.BaseCard;
import aimod.factions.deepseek.character.DeepSeekCharacter;
import com.evacipated.cardcrawl.mod.stslib.actions.common.SelectCardsInHandAction;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.DamageAction;
import com.megacrit.cardcrawl.actions.common.DrawCardAction;
import com.megacrit.cardcrawl.actions.common.ExhaustSpecificCardAction;
import com.megacrit.cardcrawl.actions.common.GainEnergyAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;

/**
 * 普通攻击：知识蒸馏打击。
 * 造成 9(12) 点伤害。选择消耗手牌中 1 张牌；若其耗能为 0，抽 1 张牌并获得 1 点能量。
 */
public class DistillStrikeCard extends BaseCard {

    public static final String ID = AIMod.makeID("DistillStrike");
    private static final String IMG = AIMod.factionImagePath("deepseek", "cards/attack/distill_strike.png");

    public DistillStrikeCard() {
        super(ID, IMG, 1, CardType.ATTACK, DeepSeekCharacter.Enums.CARD_COLOR, CardRarity.COMMON, CardTarget.ENEMY);
        this.baseDamage = 9;
        this.tags.add(CardTags.STRIKE);
    }

    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
        addToBot(new DamageAction(m, new DamageInfo(p, this.damage, this.damageTypeForTurn),
                AbstractGameAction.AttackEffect.BLUNT_LIGHT));
        String prompt = (cardStrings.EXTENDED_DESCRIPTION != null && cardStrings.EXTENDED_DESCRIPTION.length > 0)
                ? cardStrings.EXTENDED_DESCRIPTION[0]
                : "选择 1 张手牌进行蒸馏消耗";
        addToBot(new SelectCardsInHandAction(1, prompt, cards -> {
            for (AbstractCard c : cards) {
                boolean isZeroCost = c.costForTurn == 0 || c.freeToPlayOnce;
                addToTop(new ExhaustSpecificCardAction(c, p.hand));
                if (isZeroCost) {
                    addToBot(new DrawCardAction(p, 1));
                    addToBot(new GainEnergyAction(1));
                }
            }
        }));
    }

    @Override
    public void upgrade() {
        if (!this.upgraded) {
            upgradeName();
            upgradeDamage(3);
        }
    }

    @Override
    public AbstractCard makeCopy() {
        return new DistillStrikeCard();
    }
}
