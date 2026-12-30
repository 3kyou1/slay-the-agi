package aimod.common.cards;

import aimod.AIMod;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.DamageAllEnemiesAction;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;

/**
 * 通义万相 Diffusion 噪点遗物生成的专属 0 费衍生牌：
 * 保留在手牌中每过 1 回合去噪 +1 步，满 3 步蜕变为 25 点群体伤害神牌。
 */
public class LatentNoiseCard extends BaseCard {

    public static final String ID = AIMod.makeID("LatentNoise");
    private static final String IMG = AIMod.commonImagePath("cards/latent_noise.png");

    private int denoiseSteps = 0;

    public LatentNoiseCard() {
        super(ID, IMG, 0, CardType.ATTACK, CardColor.COLORLESS, CardRarity.SPECIAL, CardTarget.ALL_ENEMY);
        this.baseDamage = 4;
        this.isMultiDamage = true;
        this.selfRetain = true;
        this.exhaust = true;
        this.baseMagicNumber = this.magicNumber = 0;
    }

    @Override
    public void onRetained() {
        if (denoiseSteps < 3) {
            denoiseSteps += 1;
            this.baseMagicNumber = this.magicNumber = denoiseSteps;
            if (denoiseSteps == 1) {
                this.baseDamage = 10;
            } else if (denoiseSteps == 2) {
                this.baseDamage = 17;
            } else {
                this.baseDamage = 25;
            }
            superFlash();
            initializeDescription();
        }
    }

    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
        addToBot(new DamageAllEnemiesAction(
                p,
                this.multiDamage,
                DamageInfo.DamageType.NORMAL,
                AbstractGameAction.AttackEffect.FIRE
        ));
    }

    @Override
    public void upgrade() {
        if (!upgraded) {
            upgradeName();
            upgradeDamage(5);
        }
    }
}
