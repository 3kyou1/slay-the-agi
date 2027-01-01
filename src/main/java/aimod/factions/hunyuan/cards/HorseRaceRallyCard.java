package aimod.factions.hunyuan.cards;

import aimod.AIMod;
import aimod.factions.hunyuan.character.HunyuanCharacter;
import com.megacrit.cardcrawl.actions.common.DrawCardAction;
import com.megacrit.cardcrawl.actions.common.GainEnergyAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;

/**
 * 罕见统合技能：内部赛马激励。
 * 抽 2(3) 张牌；若当前手牌中同时存在【陆军牌】与【海军牌】，获得 1 点能量！
 */
public class HorseRaceRallyCard extends BaseHunyuanCard {

    public static final String ID = AIMod.makeID("HorseRaceRally");
    private static final String IMG = AIMod.factionImagePath("hunyuan", "cards/skill/horse_race_rally.png");

    public HorseRaceRallyCard() {
        super(ID, IMG, 1, CardType.SKILL, HunyuanCharacter.Enums.CARD_COLOR, CardRarity.UNCOMMON, CardTarget.SELF, Division.UNIFIED);
        this.baseMagicNumber = 2;
        this.magicNumber = this.baseMagicNumber;
    }

    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
        addToBot(new DrawCardAction(p, this.magicNumber));
        addToBot(new com.megacrit.cardcrawl.actions.AbstractGameAction() {
            @Override
            public void update() {
                boolean hasArmy = false;
                boolean hasNavy = false;
                for (AbstractCard c : p.hand.group) {
                    if (c instanceof BaseHunyuanCard) {
                        Division d = ((BaseHunyuanCard) c).division;
                        if (d == Division.ARMY) hasArmy = true;
                        if (d == Division.NAVY) hasNavy = true;
                    }
                }
                if (hasArmy && hasNavy) {
                    addToTop(new GainEnergyAction(1));
                }
                this.isDone = true;
            }
        });
    }

    @Override
    public void upgrade() {
        if (!this.upgraded) {
            upgradeName();
            upgradeMagicNumber(1);
        }
    }

    @Override
    public AbstractCard makeCopy() {
        return new HorseRaceRallyCard();
    }
}
