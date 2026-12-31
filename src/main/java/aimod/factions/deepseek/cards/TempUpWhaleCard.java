package aimod.factions.deepseek.cards;

import aimod.AIMod;
import aimod.common.cards.BaseCard;
import aimod.factions.deepseek.character.DeepSeekCharacter;
import aimod.factions.deepseek.powers.TemperaturePower;
import com.megacrit.cardcrawl.actions.common.GainBlockAction;
import com.megacrit.cardcrawl.actions.common.MakeTempCardInHandAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;

/**
 * 初始技能牌：调高温度（鲸鱼娘唤醒）。
 * 获得 5(8) 格挡，温度 +0.5；若处于高温鲸鱼娘态，将 1 张【灵感草稿】加入手牌。
 */
public class TempUpWhaleCard extends BaseCard {

    public static final String ID = AIMod.makeID("TempUpWhale");
    private static final String IMG = AIMod.factionImagePath("deepseek", "cards/skill/temp_up_whale.png");

    public TempUpWhaleCard() {
        super(ID, IMG, 1, CardType.SKILL, DeepSeekCharacter.Enums.CARD_COLOR, CardRarity.BASIC, CardTarget.SELF);
        this.baseBlock = 5;
        this.cardsToPreview = new InspirationDraftCard();
    }

    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
        addToBot(new GainBlockAction(p, p, this.block));
        TemperaturePower.adjustTemperature(p, 5);
        if (TemperaturePower.isWhaleMode(p)) {
            addToBot(new MakeTempCardInHandAction(new InspirationDraftCard(), 1));
        }
    }

    @Override
    public void upgrade() {
        if (!this.upgraded) {
            upgradeName();
            upgradeBlock(3);
        }
    }

    @Override
    public AbstractCard makeCopy() {
        return new TempUpWhaleCard();
    }
}
