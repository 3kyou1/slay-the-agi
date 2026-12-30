package aimod.bosses.anthropic.cards;

import aimod.AIMod;
import aimod.bosses.anthropic.powers.KycLockdownPower;
import aimod.common.cards.BaseCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.powers.AbstractPower;

/**
 * Act 2 Claude Code 半血 KYC 三连卡 1/3：海外手机号接码。
 */
public class KycPhoneVerifyCard extends BaseCard {

    public static final String ID = AIMod.makeID("KycPhoneVerify");
    private static final String IMG = AIMod.bossImagePath("cards/kyc_phone.png");

    public KycPhoneVerifyCard() {
        super(ID, IMG, 1, CardType.SKILL, CardColor.COLORLESS, CardRarity.SPECIAL, CardTarget.NONE);
        this.exhaust = true;
    }

    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
        advanceKycProgress();
    }

    public static void advanceKycProgress() {
        for (AbstractMonster mon : AbstractDungeon.getMonsters().monsters) {
            if (!mon.isDeadOrEscaped()) {
                AbstractPower kyc = mon.getPower(KycLockdownPower.POWER_ID);
                if (kyc instanceof KycLockdownPower) {
                    ((KycLockdownPower) kyc).onKycStepCompleted();
                }
            }
        }
    }

    @Override
    public void upgrade() {
    }
}
