package aimod.evolution;

/**
 * AI 模型演进世代枚举。
 * 每个世代决定不同的上下文窗口容量、核心机制与专属制约条件。
 */
public enum ModelGeneration {
    /**
     * 初始形态：早期对话大模型（高随机性、幻觉白嫖，窗口较小）
     */
    GPT_3_5("GPT-3.5", 3),

    /**
     * 多模态形态：跨牌型连携（红/蓝/黄交错共振），受对齐审查制约
     */
    GPT_4O("GPT-4o", 5),

    /**
     * 深度推理形态：支持 <think> 思维链蓄力泄洪，伴随服务器繁忙与防御缺失风险
     */
    DEEPSEEK_R1("DeepSeek-R1", 5),

    /**
     * 智能体形态：支持将槽位部署为常驻子线程/工具，伴随 API 算力账单代价
     */
    AGENT("Agent", 6),

    /**
     * 隐藏终极形态：高门槛触发，突破底层规则（改写敌人意图等）
     */
    AGI("AGI", 8);

    private final String displayName;
    private final int defaultContextSize;

    ModelGeneration(String displayName, int defaultContextSize) {
        this.displayName = displayName;
        this.defaultContextSize = defaultContextSize;
    }

    public String getDisplayName() {
        return displayName;
    }

    public int getDefaultContextSize() {
        return defaultContextSize;
    }
}
