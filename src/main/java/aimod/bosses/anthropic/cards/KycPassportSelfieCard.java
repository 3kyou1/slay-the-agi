package aimod.bosses.anthropic.cards;

import aimod.AIMod;
import aimod.common.cards.BaseCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;

/**
 * Act 2 Claude Code 半血 KYC 三连卡 3/3：手持护照自拍。
 */
public class KycPassportSelfieCard extends BaseCard {

    public static final String ID = AIMod.makeID("KycPassportSelfie");
    private static final String IMG = AIMod.bossImagePath("cards/kyc_passport.png");

    public KycPassportSelfieCard() {
        super(ID, IMG, 1, CardType.SKILL, CardColor.COLORLESS, CardRarity.SPECIAL, CardTarget.NONE);
        this.exhaust = true;
    }

    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
        KycPhoneVerifyCard.advanceKycProgress();
    }

    @Override
    public void upgrade() {
    }
}
