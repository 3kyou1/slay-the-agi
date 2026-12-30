package aimod.common.relics;

import aimod.AIMod;
import com.megacrit.cardcrawl.actions.common.RelicAboveCreatureAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;

import java.util.ArrayList;
import java.util.List;

/**
 * 普通遗物 C12：Ollama 本地便携罐。
 * 每场战斗第 1 回合，随机使手牌中 1 张 2 费及以上卡牌本回合变为 0 费。
 */
public class OllamaLocalRelic extends BaseRelic {

    public static final String ID = AIMod.makeID("OllamaLocal");
    private static final String IMG = AIMod.commonImagePath("relics/ollama_local.png");
    private static final String OUTLINE = AIMod.commonImagePath("relics/outline/ollama_local.png");

    private boolean firstTurn = true;

    public OllamaLocalRelic() {
        super(ID, IMG, OUTLINE, RelicTier.COMMON, LandingSound.CLINK);
    }

    @Override
    public void atBattleStart() {
        firstTurn = true;
        grayscale = false;
    }

    @Override
    public void atTurnStartPostDraw() {
        if (!firstTurn) {
            return;
        }
        firstTurn = false;
        grayscale = true;
        List<AbstractCard> highCost = new ArrayList<>();
        for (AbstractCard c : AbstractDungeon.player.hand.group) {
            if (c.costForTurn >= 2) {
                highCost.add(c);
            }
        }
        if (!highCost.isEmpty()) {
            AbstractCard chosen = highCost.get(AbstractDungeon.cardRandomRng.random(highCost.size() - 1));
            chosen.setCostForTurn(0);
            chosen.superFlash();
            flash();
            addToBot(new RelicAboveCreatureAction(AbstractDungeon.player, this));
        }
    }

    @Override
    public void onVictory() {
        grayscale = false;
    }
}
