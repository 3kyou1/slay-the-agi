package aimod.factions.hunyuan.cards;

import aimod.AIMod;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.DamageRandomEnemyAction;
import com.megacrit.cardcrawl.actions.common.DrawCardAction;
import com.megacrit.cardcrawl.actions.common.GainBlockAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;

/**
 * 衍生陆军技能：微信小程序（0 费，消耗）。
 * 获得 4(6) 格挡，对随机敌人造成 4(6) 点伤害，抽 1 张牌。消耗。
 */
public class MiniProgramCard extends BaseHunyuanCard {

    public static final String ID = AIMod.makeID("MiniProgram");
    private static final String IMG = AIMod.factionImagePath("hunyuan", "cards/skill/mini_program.png");

    public MiniProgramCard() {
        super(ID, IMG, 0, CardType.SKILL, CardColor.COLORLESS, CardRarity.SPECIAL, CardTarget.SELF, Division.ARMY);
        this.baseBlock = 4;
        this.baseDamage = 4;
        this.exhaust = true;
    }

    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
        addToBot(new GainBlockAction(p, p, this.block));
        addToBot(new DamageRandomEnemyAction(
                new DamageInfo(p, this.baseDamage, DamageInfo.DamageType.THORNS),
                AbstractGameAction.AttackEffect.BLUNT_LIGHT
        ));
        addToBot(new DrawCardAction(p, 1));
    }

    @Override
    public void upgrade() {
        if (!this.upgraded) {
            upgradeName();
            upgradeBlock(2);
            upgradeDamage(2);
        }
    }

    @Override
    public AbstractCard makeCopy() {
        return new MiniProgramCard();
    }
}
