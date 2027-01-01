package aimod.factions.hunyuan.cards;

import aimod.AIMod;
import aimod.factions.deepseek.cards.MlaCompressionCard;
import aimod.factions.deepseek.cards.MoeRoutingCard;
import aimod.factions.deepseek.cards.PtxAssemblyCard;
import aimod.factions.deepseek.cards.R1AhaMomentCard;
import aimod.factions.hunyuan.character.HunyuanCharacter;
import com.megacrit.cardcrawl.actions.common.GainBlockAction;
import com.megacrit.cardcrawl.actions.common.MakeTempCardInHandAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.monsters.AbstractMonster;

/**
 * 普通陆军技能：以流量换时间（元宝全面接入 DeepSeek 真实商战梗）。
 * 获得 5(8) 格挡，随机从 DeepSeek 招牌卡池借调 1 张 0 费外援牌（消耗）加入手牌！
 */
public class TrafficForTimeCard extends BaseHunyuanCard {

    public static final String ID = AIMod.makeID("TrafficForTime");
    private static final String IMG = AIMod.factionImagePath("hunyuan", "cards/skill/traffic_for_time.png");

    public TrafficForTimeCard() {
        super(ID, IMG, 1, CardType.SKILL, HunyuanCharacter.Enums.CARD_COLOR, CardRarity.COMMON, CardTarget.SELF, Division.ARMY);
        this.baseBlock = 5;
        this.exhaust = true;
    }

    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
        addToBot(new GainBlockAction(p, p, this.block));
        AbstractCard[] deepSeekGuests = new AbstractCard[] {
                new PtxAssemblyCard(),
                new MlaCompressionCard(),
                new MoeRoutingCard(),
                new R1AhaMomentCard()
        };
        AbstractCard guest = deepSeekGuests[AbstractDungeon.cardRandomRng.random(deepSeekGuests.length - 1)].makeCopy();
        guest.setCostForTurn(0);
        guest.exhaust = true;
        addToBot(new MakeTempCardInHandAction(guest, 1));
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
        return new TrafficForTimeCard();
    }
}
