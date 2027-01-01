package aimod.factions.hunyuan.cards;

import aimod.AIMod;
import aimod.factions.hunyuan.character.HunyuanCharacter;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.actions.common.GainBlockAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.powers.ArtifactPower;

/**
 * 罕见陆军技能：官方公关辟谣（经典“正常结构调整”稳盘护盾）。
 * 获得 10(14) 格挡并获得 1 层人工制品；【被排挤时】立即获得 10(14) 格挡！
 */
public class PrClarificationCard extends BaseHunyuanCard {

    public static final String ID = AIMod.makeID("PrClarification");
    private static final String IMG = AIMod.factionImagePath("hunyuan", "cards/skill/pr_clarification.png");

    public PrClarificationCard() {
        super(ID, IMG, 1, CardType.SKILL, HunyuanCharacter.Enums.CARD_COLOR, CardRarity.UNCOMMON, CardTarget.SELF, Division.ARMY);
        this.baseBlock = 10;
    }

    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
        addToBot(new GainBlockAction(p, p, this.block));
        addToBot(new ApplyPowerAction(p, p, new ArtifactPower(p, 1), 1));
    }

    @Override
    public void onOusted(AbstractPlayer p) {
        addToBot(new GainBlockAction(p, p, this.baseBlock));
    }

    @Override
    public void upgrade() {
        if (!this.upgraded) {
            upgradeName();
            upgradeBlock(4);
        }
    }

    @Override
    public AbstractCard makeCopy() {
        return new PrClarificationCard();
    }
}
