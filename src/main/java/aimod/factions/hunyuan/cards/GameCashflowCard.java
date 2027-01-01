package aimod.factions.hunyuan.cards;

import aimod.AIMod;
import aimod.factions.hunyuan.character.HunyuanCharacter;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.DamageAction;
import com.megacrit.cardcrawl.actions.common.GainBlockAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;

/**
 * 普通陆军攻击：游戏基本盘重击。
 * 造成 8(11) 点伤害；若当前手牌中存在【海军牌】，额外获得 5(8) 点格挡。
 */
public class GameCashflowCard extends BaseHunyuanCard {

    public static final String ID = AIMod.makeID("GameCashflow");
    private static final String IMG = AIMod.factionImagePath("hunyuan", "cards/attack/game_cashflow.png");

    public GameCashflowCard() {
        super(ID, IMG, 1, CardType.ATTACK, HunyuanCharacter.Enums.CARD_COLOR, CardRarity.COMMON, CardTarget.ENEMY, Division.ARMY);
        this.baseDamage = 8;
        this.baseBlock = 5;
    }

    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
        addToBot(new DamageAction(m, new DamageInfo(p, this.damage, this.damageTypeForTurn),
                AbstractGameAction.AttackEffect.BLUNT_HEAVY));
        boolean hasNavy = false;
        for (AbstractCard c : p.hand.group) {
            if (c != this && c instanceof BaseHunyuanCard && ((BaseHunyuanCard) c).division == Division.NAVY) {
                hasNavy = true;
                break;
            }
        }
        if (hasNavy) {
            addToBot(new GainBlockAction(p, p, this.block));
        }
    }

    @Override
    public void upgrade() {
        if (!this.upgraded) {
            upgradeName();
            upgradeDamage(3);
            upgradeBlock(3);
        }
    }

    @Override
    public AbstractCard makeCopy() {
        return new GameCashflowCard();
    }
}
