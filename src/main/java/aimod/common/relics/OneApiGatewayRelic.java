package aimod.common.relics;

import aimod.AIMod;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;

/**
 * 商店遗物 S02：One-API 聚合网关。
 * 商店全场 8 折（由 CommonRelicHooksPatch 生效），且每场战斗胜利额外 +15 金币。
 */
public class OneApiGatewayRelic extends BaseRelic {

    public static final String ID = AIMod.makeID("OneApiGateway");
    private static final String IMG = AIMod.commonImagePath("relics/one_api_gateway.png");
    private static final String OUTLINE = AIMod.commonImagePath("relics/outline/one_api_gateway.png");

    public OneApiGatewayRelic() {
        super(ID, IMG, OUTLINE, RelicTier.SHOP, LandingSound.CLINK);
    }

    @Override
    public void onVictory() {
        flash();
        AbstractDungeon.player.gainGold(15);
    }
}
