package aimod.factions.hunyuan.cards;

import aimod.AIMod;
import aimod.factions.hunyuan.character.HunyuanCharacter;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.DamageAllEnemiesAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;

/**
 * 普通海军攻击：混元 Video 动效（HunyuanVideo-1.5 开源视频旗舰）。
 * 对所有敌人造成 6(9) 点伤害；【被排挤时】立即对所有敌人造成 6(9) 点伤害！
 */
public class HunyuanVideoCard extends BaseHunyuanCard {

    public static final String ID = AIMod.makeID("HunyuanVideo");
    private static final String IMG = AIMod.factionImagePath("hunyuan", "cards/attack/hunyuan_video.png");

    public HunyuanVideoCard() {
        super(ID, IMG, 1, CardType.ATTACK, HunyuanCharacter.Enums.CARD_COLOR, CardRarity.COMMON, CardTarget.ALL_ENEMY, Division.NAVY);
        this.baseDamage = 6;
        this.isMultiDamage = true;
    }

    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
        addToBot(new DamageAllEnemiesAction(p, this.multiDamage, this.damageTypeForTurn,
                AbstractGameAction.AttackEffect.SLASH_HORIZONTAL));
    }

    @Override
    public void onOusted(AbstractPlayer p) {
        addToBot(new DamageAllEnemiesAction(p,
                DamageInfo.createDamageMatrix(this.baseDamage, true),
                DamageInfo.DamageType.THORNS,
                AbstractGameAction.AttackEffect.FIRE));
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
        return new HunyuanVideoCard();
    }
}
