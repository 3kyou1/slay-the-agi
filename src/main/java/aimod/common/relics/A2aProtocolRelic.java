package aimod.common.relics;

import aimod.AIMod;
import com.megacrit.cardcrawl.actions.common.RelicAboveCreatureAction;
import com.megacrit.cardcrawl.actions.unique.DiscoveryAction;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;

/**
 * 稀有遗物 R07：A2A 跨厂协议呼叫器。
 * 每场战斗开始时，从 3 张随机跨阵营/外援牌中发现 1 张，以 0 费加入手牌（后续八大阵营卡池实装后自动从异阵营抽取）。
 */
public class A2aProtocolRelic extends BaseRelic {

    public static final String ID = AIMod.makeID("A2aProtocol");
    private static final String IMG = AIMod.commonImagePath("relics/a2a_protocol.png");
    private static final String OUTLINE = AIMod.commonImagePath("relics/outline/a2a_protocol.png");

    public A2aProtocolRelic() {
        super(ID, IMG, OUTLINE, RelicTier.RARE, LandingSound.MAGICAL);
    }

    @Override
    public void atBattleStart() {
        flash();
        addToBot(new RelicAboveCreatureAction(AbstractDungeon.player, this));
        addToBot(new DiscoveryAction());
    }
}
