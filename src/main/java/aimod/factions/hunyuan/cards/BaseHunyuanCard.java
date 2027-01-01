package aimod.factions.hunyuan.cards;

import aimod.common.cards.BaseCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;

/**
 * 腾讯混元（Hy）阵营统一卡牌基类。
 * 支持双兵种标签（ARMY 陆军 / NAVY 海军 / UNIFIED 统合）与「被排挤时（onOusted）」反击钩子。
 */
public abstract class BaseHunyuanCard extends BaseCard {

    public enum Division {
        ARMY,
        NAVY,
        UNIFIED
    }

    public final Division division;

    public BaseHunyuanCard(
            String id,
            String img,
            int cost,
            CardType type,
            CardColor color,
            CardRarity rarity,
            CardTarget target,
            Division division
    ) {
        super(id, img, cost, type, color, rarity, target);
        this.division = division;
    }

    /**
     * 当本牌被另一兵种「排挤出局」（或在【姚顺雨：拆墙整编】下被跨部门拉通触发）时调用。
     */
    public void onOusted(AbstractPlayer p) {
        // 默认无特殊反击效果，由带有「被排挤时」词条的卡牌覆写
    }
}
