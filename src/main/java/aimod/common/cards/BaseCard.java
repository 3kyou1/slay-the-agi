package aimod.common.cards;

import basemod.abstracts.CustomCard;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.localization.CardStrings;

/**
 * 所有 AI Mod 卡牌的统一基类。
 * 自动读取本地化 CardStrings，并提供便捷的升级与描述刷新方法。
 */
public abstract class BaseCard extends CustomCard {

    protected final CardStrings cardStrings;

    public BaseCard(
            String id,
            String img,
            int cost,
            CardType type,
            CardColor color,
            CardRarity rarity,
            CardTarget target
    ) {
        super(id, CardCrawlGame.languagePack.getCardStrings(id).NAME, img, cost,
                CardCrawlGame.languagePack.getCardStrings(id).DESCRIPTION, type, color, rarity, target);
        this.cardStrings = CardCrawlGame.languagePack.getCardStrings(id);
    }

    protected void upgradeDescription() {
        if (cardStrings.UPGRADE_DESCRIPTION != null) {
            this.rawDescription = cardStrings.UPGRADE_DESCRIPTION;
            this.initializeDescription();
        }
    }
}
