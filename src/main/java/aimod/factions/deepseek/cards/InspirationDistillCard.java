package aimod.factions.deepseek.cards;

import aimod.AIMod;
import aimod.common.cards.BaseCard;
import aimod.factions.deepseek.character.DeepSeekCharacter;
import aimod.factions.deepseek.powers.InspirationPower;
import aimod.factions.deepseek.powers.TemperaturePower;
import aimod.factions.deepseek.powers.ThinkChainPower;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.actions.common.GainBlockAction;
import com.megacrit.cardcrawl.actions.common.RemoveSpecificPowerAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.powers.AbstractPower;

/**
 * 罕见技能：灵感蒸馏炉（双态联动核心枢纽！）。
 * 消耗你全部【灵感】，每消耗 1 层获得 2 层【<think>】与 2(3) 点格挡，并将温度直降至 0.0。
 */
public class InspirationDistillCard extends BaseCard {

    public static final String ID = AIMod.makeID("InspirationDistill");
    private static final String IMG = AIMod.factionImagePath("deepseek", "cards/skill/inspiration_distill.png");

    public InspirationDistillCard() {
        super(ID, IMG, 1, CardType.SKILL, DeepSeekCharacter.Enums.CARD_COLOR, CardRarity.UNCOMMON, CardTarget.SELF);
        this.baseBlock = 2;
        this.baseMagicNumber = 2;
        this.magicNumber = this.baseMagicNumber;
    }

    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
        AbstractPower insp = p.getPower(InspirationPower.POWER_ID);
        int stacks = (insp != null && insp.amount > 0) ? insp.amount : 0;
        if (stacks > 0) {
            addToBot(new RemoveSpecificPowerAction(p, p, InspirationPower.POWER_ID));
            int thinkGain = stacks * this.magicNumber;
            int blockGain = stacks * this.block;
            addToBot(new ApplyPowerAction(p, p, new ThinkChainPower(p, thinkGain), thinkGain));
            addToBot(new GainBlockAction(p, p, blockGain));
        }
        TemperaturePower.setTemperature(p, TemperaturePower.MIN_TEMP);
    }

    @Override
    public void upgrade() {
        if (!this.upgraded) {
            upgradeName();
            upgradeBlock(1);
        }
    }

    @Override
    public AbstractCard makeCopy() {
        return new InspirationDistillCard();
    }
}
