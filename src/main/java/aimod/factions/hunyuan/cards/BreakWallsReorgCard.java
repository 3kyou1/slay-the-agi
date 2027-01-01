package aimod.factions.hunyuan.cards;

import aimod.AIMod;
import aimod.factions.hunyuan.character.HunyuanCharacter;
import aimod.factions.hunyuan.powers.BreakWallsPower;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;

/**
 * 稀有统合能力：姚顺雨 · 拆墙整编（合并基础模型部！）。
 * 陆海排挤升级为跨部门协作：不再弃掉你的手牌，依然触发对方手牌的「被排挤时」特效，且每次触发额外获得 3 点格挡！
 */
public class BreakWallsReorgCard extends BaseHunyuanCard {

    public static final String ID = AIMod.makeID("BreakWallsReorg");
    private static final String IMG = AIMod.factionImagePath("hunyuan", "cards/power/break_walls_reorg.png");

    public BreakWallsReorgCard() {
        super(ID, IMG, 2, CardType.POWER, HunyuanCharacter.Enums.CARD_COLOR, CardRarity.RARE, CardTarget.SELF, Division.UNIFIED);
        this.baseMagicNumber = 3;
        this.magicNumber = this.baseMagicNumber;
    }

    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
        addToBot(new ApplyPowerAction(p, p, new BreakWallsPower(p, this.magicNumber), this.magicNumber));
    }

    @Override
    public void upgrade() {
        if (!this.upgraded) {
            upgradeName();
            upgradeBaseCost(1);
        }
    }

    @Override
    public AbstractCard makeCopy() {
        return new BreakWallsReorgCard();
    }
}
