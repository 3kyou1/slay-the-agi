package aimod.factions.hunyuan.cards;

import aimod.AIMod;
import aimod.factions.hunyuan.character.HunyuanCharacter;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.DamageAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;

public class ArmyStrikeCard extends BaseHunyuanCard {

    public static final String ID = AIMod.makeID("ArmyStrike");
    private static final String IMG = AIMod.factionImagePath("hunyuan", "cards/attack/army_strike.png");

    public ArmyStrikeCard() {
        super(ID, IMG, 1, CardType.ATTACK, HunyuanCharacter.Enums.CARD_COLOR, CardRarity.BASIC, CardTarget.ENEMY, Division.ARMY);
        this.baseDamage = 6;
        this.tags.add(CardTags.STRIKE);
        this.tags.add(CardTags.STARTER_STRIKE);
    }

    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
        addToBot(new DamageAction(m, new DamageInfo(p, this.damage, this.damageTypeForTurn),
                AbstractGameAction.AttackEffect.BLUNT_LIGHT));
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
        return new ArmyStrikeCard();
    }
}
