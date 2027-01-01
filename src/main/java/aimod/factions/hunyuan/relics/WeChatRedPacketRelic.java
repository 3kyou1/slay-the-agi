package aimod.factions.hunyuan.relics;

import aimod.AIMod;
import aimod.common.relics.BaseRelic;
import com.megacrit.cardcrawl.actions.common.GainBlockAction;
import com.megacrit.cardcrawl.actions.common.RelicAboveCreatureAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;

/**
 * 混元专属罕见遗物：微信开工利是。
 * 每当你消耗（优化/转岗）1 张牌时，获得 4 点格挡并获得 5 金币（每场战斗最多通过此遗物获得 30 金币）。
 */
public class WeChatRedPacketRelic extends BaseRelic {

    public static final String ID = AIMod.makeID("WeChatRedPacket");
    private static final String IMG = AIMod.factionImagePath("hunyuan", "relics/wechat_red_packet.png");
    private static final String OUTLINE = AIMod.factionImagePath("hunyuan", "relics/outline/wechat_red_packet.png");

    private int goldGainedThisCombat = 0;

    public WeChatRedPacketRelic() {
        super(ID, IMG, OUTLINE, RelicTier.UNCOMMON, LandingSound.CLINK);
    }

    @Override
    public void atBattleStart() {
        goldGainedThisCombat = 0;
    }

    @Override
    public void onExhaust(AbstractCard card) {
        flash();
        addToBot(new RelicAboveCreatureAction(AbstractDungeon.player, this));
        addToBot(new GainBlockAction(AbstractDungeon.player, AbstractDungeon.player, 4));
        if (goldGainedThisCombat < 30) {
            int gain = Math.min(5, 30 - goldGainedThisCombat);
            goldGainedThisCombat += gain;
            AbstractDungeon.player.gainGold(gain);
        }
    }
}
