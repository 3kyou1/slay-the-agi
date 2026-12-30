package aimod.context;

import aimod.evolution.ModelGeneration;
import com.megacrit.cardcrawl.cards.AbstractCard;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;

/**
 * 战斗内「上下文窗口（Context Window）」核心状态管理器（骨架）。
 * 负责记录近期打出的卡牌记忆、处理窗口溢出（遗忘）以及触发各世代专属机制。
 */
public class ContextWindowManager {

    private static final ContextWindowManager INSTANCE = new ContextWindowManager();

    private ModelGeneration currentGeneration = ModelGeneration.GPT_3_5;
    private int maxSlots = ModelGeneration.GPT_3_5.getDefaultContextSize();
    private final Deque<AbstractCard> slots = new ArrayDeque<>();

    private ContextWindowManager() {
    }

    public static ContextWindowManager getInstance() {
        return INSTANCE;
    }

    /**
     * 战斗开始时重置上下文窗口。
     */
    public void resetForCombat(ModelGeneration generation) {
        this.currentGeneration = generation;
        this.maxSlots = generation.getDefaultContextSize();
        this.slots.clear();
    }

    /**
     * 将一张刚打出的牌推入上下文窗口。
     *
     * @return 若窗口已满，返回被挤出（遗忘）的最旧卡牌；否则返回 null。
     */
    public AbstractCard pushCard(AbstractCard card) {
        AbstractCard evicted = null;
        if (slots.size() >= maxSlots) {
            evicted = slots.pollFirst();
        }
        slots.offerLast(card);
        return evicted;
    }

    public List<AbstractCard> getWindowCards() {
        return Collections.unmodifiableList(new ArrayList<>(slots));
    }

    public ModelGeneration getCurrentGeneration() {
        return currentGeneration;
    }

    public int getMaxSlots() {
        return maxSlots;
    }

    public void setMaxSlots(int maxSlots) {
        this.maxSlots = Math.max(1, maxSlots);
        while (slots.size() > this.maxSlots) {
            slots.pollFirst();
        }
    }
}
