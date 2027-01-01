package aimod.factions.hunyuan.relics;

import aimod.AIMod;
import aimod.common.relics.BaseRelic;
import aimod.factions.hunyuan.cards.BaseHunyuanCard;
import aimod.factions.hunyuan.powers.Hunyuan3dConstructPower;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.actions.common.GainEnergyAction;
import com.megacrit.cardcrawl.actions.common.RelicAboveCreatureAction;
import com.megacrit.cardcrawl.actions.utility.UseCardAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;

/**
 * 混元专属稀有遗物：TokenHub 重构底座。
 * 每累计打出或被排挤 4 张【海军牌】，获得 1 层【混元 3D 构筑】并获得 1 点能量。
 */
public class TokenHubCoreRelic extends BaseRelic {

    public static final String ID = AIMod.makeID("TokenHubCore");
    private static final String IMG = AIMod.factionImagePath("hunyuan", "relics/tokenhub_core.png");
    private static final String OUTLINE = AIMod.factionImagePath("hunyuan", "relics/outline/tokenhub_core.png");

    public TokenHubCoreRelic() {
        super(ID, IMG, OUTLINE, RelicTier.RARE, LandingSound.HEAVY);
        this.counter = 0;
    }

    @Override
    public void onUseCard(AbstractCard targetCard, UseCardAction useCardAction) {
        if (targetCard instanceof BaseHunyuanCard
                && ((BaseHunyuanCard) targetCard).division == BaseHunyuanCard.Division.NAVY) {
            onNavyEvent();
        }
    }

    public void onNavyEvent() {
        counter += 1;
        if (counter >= 4) {
            counter = 0;
            flash();
            addToBot(new RelicAboveCreatureAction(AbstractDungeon.player, this));
            addToBot(new ApplyPowerAction(
                    AbstractDungeon.player,
                    AbstractDungeon.player,
                    new Hunyuan3dConstructPower(AbstractDungeon.player, 1),
                    1
            ));
            addToBot(new GainEnergyAction(1));
        }
    }
}
