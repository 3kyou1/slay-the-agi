package aimod.factions.hunyuan.cards;

import aimod.AIMod;
import aimod.factions.hunyuan.character.HunyuanCharacter;
import com.evacipated.cardcrawl.mod.stslib.actions.common.SelectCardsInHandAction;
import com.megacrit.cardcrawl.actions.common.ExhaustSpecificCardAction;
import com.megacrit.cardcrawl.actions.common.GainEnergyAction;
import com.megacrit.cardcrawl.actions.common.MakeTempCardInHandAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.monsters.AbstractMonster;

/**
 * 普通统合技能：陆军上船转海军（降本增效转岗核心牌）。
 * 选择消耗手牌中 1 张牌；若为【陆军牌】，随机将 1 张 0 费【海军精锐牌】加入手牌并获得 1 点能量！
 */
public class ArmyToNavyCard extends BaseHunyuanCard {

    public static final String ID = AIMod.makeID("ArmyToNavy");
    private static final String IMG = AIMod.factionImagePath("hunyuan", "cards/skill/army_to_navy.png");

    public ArmyToNavyCard() {
        super(ID, IMG, 1, CardType.SKILL, HunyuanCharacter.Enums.CARD_COLOR, CardRarity.COMMON, CardTarget.SELF, Division.UNIFIED);
    }

    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
        String prompt = (cardStrings.EXTENDED_DESCRIPTION != null && cardStrings.EXTENDED_DESCRIPTION.length > 0)
                ? cardStrings.EXTENDED_DESCRIPTION[0]
                : "选择 1 张手牌转岗消耗";
        addToBot(new SelectCardsInHandAction(1, prompt, cards -> {
            for (AbstractCard c : cards) {
                boolean isArmy = (c instanceof BaseHunyuanCard)
                        && ((BaseHunyuanCard) c).division == Division.ARMY;
                addToTop(new ExhaustSpecificCardAction(c, p.hand));
                if (isArmy) {
                    AbstractCard[] navyPool = new AbstractCard[] {
                            new QingyunRecruitCard(),
                            new Hunyuan3dPrintCard(),
                            new Hy41FlashCard(),
                            new HunyuanVideoCard(),
                            new TokenHubRebirthCard()
                    };
                    AbstractCard reward = navyPool[AbstractDungeon.cardRandomRng.random(navyPool.length - 1)].makeCopy();
                    reward.setCostForTurn(0);
                    addToBot(new MakeTempCardInHandAction(reward, 1));
                    addToBot(new GainEnergyAction(1));
                }
            }
        }));
    }

    @Override
    public void upgrade() {
        if (!this.upgraded) {
            upgradeName();
            upgradeBaseCost(0);
        }
    }

    @Override
    public AbstractCard makeCopy() {
        return new ArmyToNavyCard();
    }
}
