package aimod.factions.deepseek.cards;

import aimod.AIMod;
import aimod.common.cards.BaseCard;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;

/**
 * 标志性彩蛋状态牌：服务器繁忙，请稍后再试（1 费状态，消耗）。
 * DeepSeek 高爆发卡的代价，可通过【负载均衡】一键清场转护盾。
 */
public class ServerBusyCard extends BaseCard {

    public static final String ID = AIMod.makeID("ServerBusy");
    private static final String IMG = AIMod.factionImagePath("deepseek", "cards/skill/server_busy.png");

    public ServerBusyCard() {
        super(ID, IMG, 1, CardType.STATUS, CardColor.COLORLESS, CardRarity.SPECIAL, CardTarget.NONE);
        this.exhaust = true;
    }

    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
        // 花费 1 点能量重试一次，将其消耗出牌组
    }

    @Override
    public void upgrade() {
        // 状态牌不可升级
    }

    @Override
    public AbstractCard makeCopy() {
        return new ServerBusyCard();
    }
}
