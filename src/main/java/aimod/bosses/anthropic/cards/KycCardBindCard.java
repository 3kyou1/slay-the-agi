package aimod.bosses.anthropic.cards;

import aimod.AIMod;
import aimod.common.cards.BaseCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;

/**
 * Act 2 Claude Code 半血 KYC 三连卡 2/3：外币信用卡绑卡（预扣 10 金币）。
 */
public class KycCardBindCard extends BaseCard {

    public static final String ID = AIMod.makeID("KycCardBind");
    private static final String IMG = AIMod.bossImagePath("cards/kyc_card.png");

    public KycCardBindCard() {
        super(ID, IMG, 1, CardType.SKILL, CardColor.COLORLESS, CardRarity.SPECIAL, CardTarget.NONE);
        this.exhaust = true;
    }

    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
        if (p.gold > 0) {
            p.loseGold(Math.min(10, p.gold));
        }
        KycPhoneVerifyCard.advanceKycProgress();
    }

    @Override
    public void upgrade() {
    }
}
