package aimod.common.relics;

import aimod.AIMod;
import com.megacrit.cardcrawl.actions.common.DrawCardAction;
import com.megacrit.cardcrawl.actions.common.GainBlockAction;
import com.megacrit.cardcrawl.actions.common.RelicAboveCreatureAction;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.relics.AbstractRelic;

/**
 * 稀有遗物 R08：MCP 万能总线（AI 界的 USB-C）。
 * 战斗开始时，为你身上所有其他正在计数的遗物预充能 +1，并按你拥有的遗物总数提供等量护盾（上限 16）且抽 1 牌。
 */
public class McpBusRelic extends BaseRelic {

    public static final String ID = AIMod.makeID("McpBus");
    private static final String IMG = AIMod.commonImagePath("relics/mcp_bus.png");
    private static final String OUTLINE = AIMod.commonImagePath("relics/outline/mcp_bus.png");

    public McpBusRelic() {
        super(ID, IMG, OUTLINE, RelicTier.RARE, LandingSound.CLINK);
    }

    @Override
    public void atBattleStart() {
        flash();
        addToBot(new RelicAboveCreatureAction(AbstractDungeon.player, this));
        for (AbstractRelic r : AbstractDungeon.player.relics) {
            if (r != this && r.counter >= 0) {
                r.counter += 1;
                r.flash();
            }
        }
        int blockGain = Math.min(16, AbstractDungeon.player.relics.size() * 2);
        if (blockGain > 0) {
            addToBot(new GainBlockAction(AbstractDungeon.player, AbstractDungeon.player, blockGain));
        }
        addToBot(new DrawCardAction(AbstractDungeon.player, 1));
    }
}
