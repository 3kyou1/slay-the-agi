package aimod.factions.deepseek.cards;

import aimod.AIMod;
import aimod.common.cards.BaseCard;
import aimod.factions.deepseek.character.DeepSeekCharacter;
import aimod.factions.deepseek.powers.TemperaturePower;
import com.megacrit.cardcrawl.actions.common.DrawCardAction;
import com.megacrit.cardcrawl.actions.common.GainEnergyAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;

/**
 * 普通技能：人格一键切换（0 费温度极速翻转）。
 * 若当前温度 >= 0.8，将温度直降至 0.0 并获得 1 点能量；否则将温度拉满至 1.5 并抽 2 张牌。消耗（升级后取消消耗）。
 */
public class DualModeSwitchCard extends BaseCard {

    public static final String ID = AIMod.makeID("DualModeSwitch");
    private static final String IMG = AIMod.factionImagePath("deepseek", "cards/skill/dual_mode_switch.png");

    public DualModeSwitchCard() {
        super(ID, IMG, 0, CardType.SKILL, DeepSeekCharacter.Enums.CARD_COLOR, CardRarity.COMMON, CardTarget.SELF);
        this.exhaust = true;
    }

    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
        if (TemperaturePower.getCurrentTemp(p) >= 8) {
            TemperaturePower.setTemperature(p, TemperaturePower.MIN_TEMP);
            addToBot(new GainEnergyAction(1));
        } else {
            TemperaturePower.setTemperature(p, TemperaturePower.MAX_TEMP);
            addToBot(new DrawCardAction(p, 2));
        }
    }

    @Override
    public void upgrade() {
        if (!this.upgraded) {
            upgradeName();
            this.exhaust = false;
            upgradeDescription();
        }
    }

    @Override
    public AbstractCard makeCopy() {
        return new DualModeSwitchCard();
    }
}
