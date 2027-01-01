package aimod.factions.hunyuan.cards;

import aimod.AIMod;
import aimod.factions.hunyuan.character.HunyuanCharacter;
import aimod.factions.hunyuan.powers.Hunyuan3dConstructPower;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.DamageAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.powers.AbstractPower;

/**
 * 罕见海军攻击：3D 商业引擎变现。
 * 造成 12(16) 点伤害，每拥有 1 层【混元 3D 构筑】额外造成 6(8) 点伤害并获得 5 金币（最多 25 金币）。
 */
public class Commercial3dEngineCard extends BaseHunyuanCard {

    public static final String ID = AIMod.makeID("Commercial3dEngine");
    private static final String IMG = AIMod.factionImagePath("hunyuan", "cards/attack/commercial_3d_engine.png");

    public Commercial3dEngineCard() {
        super(ID, IMG, 2, CardType.ATTACK, HunyuanCharacter.Enums.CARD_COLOR, CardRarity.UNCOMMON, CardTarget.ENEMY, Division.NAVY);
        this.baseDamage = 12;
        this.baseMagicNumber = 6;
        this.magicNumber = this.baseMagicNumber;
    }

    private int getConstructStacks() {
        if (AbstractDungeon.player == null) {
            return 0;
        }
        AbstractPower p = AbstractDungeon.player.getPower(Hunyuan3dConstructPower.POWER_ID);
        return (p != null && p.amount > 0) ? p.amount : 0;
    }

    @Override
    public void applyPowers() {
        int realBase = this.baseDamage;
        this.baseDamage += getConstructStacks() * this.magicNumber;
        super.applyPowers();
        this.baseDamage = realBase;
        this.isDamageModified = (this.damage != this.baseDamage);
    }

    @Override
    public void calculateCardDamage(AbstractMonster mo) {
        int realBase = this.baseDamage;
        this.baseDamage += getConstructStacks() * this.magicNumber;
        super.calculateCardDamage(mo);
        this.baseDamage = realBase;
        this.isDamageModified = (this.damage != this.baseDamage);
    }

    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
        addToBot(new DamageAction(m, new DamageInfo(p, this.damage, this.damageTypeForTurn),
                AbstractGameAction.AttackEffect.SMASH));
        int stacks = getConstructStacks();
        if (stacks > 0) {
            p.gainGold(Math.min(25, stacks * 5));
        }
    }

    @Override
    public void upgrade() {
        if (!this.upgraded) {
            upgradeName();
            upgradeDamage(4);
            upgradeMagicNumber(2);
        }
    }

    @Override
    public AbstractCard makeCopy() {
        return new Commercial3dEngineCard();
    }
}
