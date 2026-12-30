package aimod.common.powers;

import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.localization.PowerStrings;
import com.megacrit.cardcrawl.powers.AbstractPower;

/**
 * 所有 AI Mod 能力（Buff / Debuff）的统一基类。
 */
public abstract class BasePower extends AbstractPower {

    protected final PowerStrings powerStrings;
    protected final String[] DESCRIPTIONS;

    public BasePower(String id, PowerType powerType, boolean isTurnBased, AbstractCreature owner, int amount) {
        this.ID = id;
        this.powerStrings = CardCrawlGame.languagePack.getPowerStrings(id);
        this.name = powerStrings.NAME;
        this.DESCRIPTIONS = powerStrings.DESCRIPTIONS;
        this.type = powerType;
        this.isTurnBased = isTurnBased;
        this.owner = owner;
        this.amount = amount;
        // 占位图标：后续添加专属能力图标后替换 loadRegion
        this.loadRegion("focus");
        updateDescription();
    }
}
