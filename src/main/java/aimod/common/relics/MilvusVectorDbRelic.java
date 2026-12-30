package aimod.common.relics;

import aimod.AIMod;
import com.megacrit.cardcrawl.actions.common.RelicAboveCreatureAction;
import com.megacrit.cardcrawl.actions.defect.SeekAction;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;

/**
 * 罕见遗物 U08：Milvus 向量数据库。
 * 每场战斗第 1 回合开始时，直接从抽牌堆精准检索挑选 1 张牌加入手牌。
 */
public class MilvusVectorDbRelic extends BaseRelic {

    public static final String ID = AIMod.makeID("MilvusVectorDb");
    private static final String IMG = AIMod.commonImagePath("relics/milvus_vectordb.png");
    private static final String OUTLINE = AIMod.commonImagePath("relics/outline/milvus_vectordb.png");

    private boolean triggered = false;

    public MilvusVectorDbRelic() {
        super(ID, IMG, OUTLINE, RelicTier.UNCOMMON, LandingSound.MAGICAL);
    }

    @Override
    public void atBattleStart() {
        triggered = false;
        grayscale = false;
    }

    @Override
    public void atTurnStartPostDraw() {
        if (!triggered) {
            triggered = true;
            grayscale = true;
            flash();
            addToBot(new RelicAboveCreatureAction(AbstractDungeon.player, this));
            addToBot(new SeekAction(1));
        }
    }

    @Override
    public void onVictory() {
        grayscale = false;
    }
}
