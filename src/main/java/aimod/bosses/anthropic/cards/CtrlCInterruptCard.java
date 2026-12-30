package aimod.bosses.anthropic.cards;

import aimod.AIMod;
import aimod.bosses.anthropic.monsters.ClaudeCodeBoss;
import aimod.common.cards.BaseCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.monsters.AbstractMonster;

/**
 * Act 2 Claude Code 发癫蓄力 rm -rf 时塞给玩家的交互抢救牌：
 * 1 费，虚无，消耗；打出立刻按住疯狗打断删库大招，触发其滑跪挂 2 层易伤（但 Boss 会叠 2 力量换招再试）。
 */
public class CtrlCInterruptCard extends BaseCard {

    public static final String ID = AIMod.makeID("CtrlCInterrupt");
    private static final String IMG = AIMod.bossImagePath("cards/ctrl_c_interrupt.png");

    public CtrlCInterruptCard() {
        super(ID, IMG, 1, CardType.SKILL, CardColor.COLORLESS, CardRarity.SPECIAL, CardTarget.ALL_ENEMY);
        this.isEthereal = true;
        this.exhaust = true;
    }

    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
        for (AbstractMonster mon : AbstractDungeon.getMonsters().monsters) {
            if (!mon.isDeadOrEscaped() && mon instanceof ClaudeCodeBoss) {
                ((ClaudeCodeBoss) mon).onInterruptedByCtrlC();
            }
        }
    }

    @Override
    public void upgrade() {
        if (!upgraded) {
            upgradeName();
            upgradeBaseCost(0);
        }
    }
}
