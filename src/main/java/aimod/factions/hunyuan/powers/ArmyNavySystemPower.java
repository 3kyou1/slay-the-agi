package aimod.factions.hunyuan.powers;

import aimod.AIMod;
import aimod.common.powers.BasePower;
import aimod.factions.hunyuan.cards.BaseHunyuanCard;
import aimod.factions.hunyuan.relics.ArmyNavyRivalryRelic;
import aimod.factions.hunyuan.relics.PonyMaMemoRelic;
import aimod.factions.hunyuan.relics.TokenHubCoreRelic;
import com.megacrit.cardcrawl.actions.common.DiscardSpecificCardAction;
import com.megacrit.cardcrawl.actions.common.GainBlockAction;
import com.megacrit.cardcrawl.actions.utility.UseCardAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.powers.AbstractPower;
import com.megacrit.cardcrawl.relics.AbstractRelic;

import java.util.ArrayList;

/**
 * 腾讯混元核心职业引擎：陆海对打（互相踢出群聊）。
 * - 打出【陆军牌】时，随机将手牌中 1 张【海军牌】排挤出局（弃置）并触发其「被排挤时」特效；
 * - 打出【海军牌】时，随机将手牌中 1 张【陆军牌】排挤出局（弃置）并触发其「被排挤时」特效；
 * - 若已开启【姚顺雨：拆墙整编】，则不再弃置手牌，但依然触发对方手牌的「被排挤时」特效！
 */
public class ArmyNavySystemPower extends BasePower {

    public static final String POWER_ID = AIMod.makeID("ArmyNavySystem");

    /** 本场战斗累计发生的排挤次数（供 Hy4 百万上下文旗舰结算） */
    public static int oustedCountThisCombat = 0;

    public ArmyNavySystemPower(AbstractCreature owner) {
        super(POWER_ID, PowerType.BUFF, false, owner, -1);
        oustedCountThisCombat = 0;
    }

    @Override
    public void onUseCard(AbstractCard card, UseCardAction action) {
        if (!(owner instanceof AbstractPlayer) || !(card instanceof BaseHunyuanCard)) {
            return;
        }
        BaseHunyuanCard played = (BaseHunyuanCard) card;
        if (played.division == BaseHunyuanCard.Division.UNIFIED) {
            return;
        }
        BaseHunyuanCard.Division opposite = (played.division == BaseHunyuanCard.Division.ARMY)
                ? BaseHunyuanCard.Division.NAVY
                : BaseHunyuanCard.Division.ARMY;

        triggerOust((AbstractPlayer) owner, opposite, card);
    }

    /**
     * 执行一次对指定兵种的排挤（供核心被动与【脉脉查论文】等牌共用）。
     */
    public static boolean triggerOust(AbstractPlayer p, BaseHunyuanCard.Division targetDivision, AbstractCard excludeCard) {
        if (p == null) {
            return false;
        }
        ArrayList<BaseHunyuanCard> candidates = new ArrayList<>();
        for (AbstractCard c : p.hand.group) {
            if (c != excludeCard && c instanceof BaseHunyuanCard) {
                if (((BaseHunyuanCard) c).division == targetDivision) {
                    candidates.add((BaseHunyuanCard) c);
                }
            }
        }
        if (candidates.isEmpty()) {
            return false;
        }

        BaseHunyuanCard chosen = candidates.get(AbstractDungeon.cardRandomRng.random(candidates.size() - 1));
        AbstractPower sys = p.getPower(POWER_ID);
        if (sys != null) {
            sys.flash();
        }
        oustedCountThisCombat += 1;

        AbstractPower breakWalls = p.getPower(BreakWallsPower.POWER_ID);
        if (breakWalls != null) {
            // 姚顺雨拆墙整编：不再弃牌，改为跨部门协作并加盾
            breakWalls.flash();
            chosen.superFlash();
            AbstractDungeon.actionManager.addToBottom(new GainBlockAction(p, p, breakWalls.amount));
        } else {
            AbstractDungeon.actionManager.addToBottom(new DiscardSpecificCardAction(chosen, p.hand));
        }

        int times = 1;
        AbstractPower maimai = p.getPower(MaimaiAuditPower.POWER_ID);
        if (maimai != null && maimai.amount > 0) {
            times += maimai.amount;
            maimai.flash();
        }
        for (int i = 0; i < times; i++) {
            chosen.onOusted(p);
        }

        // 通知遗物钩子
        AbstractRelic rivalry = p.getRelic(ArmyNavyRivalryRelic.ID);
        if (rivalry instanceof ArmyNavyRivalryRelic) {
            ((ArmyNavyRivalryRelic) rivalry).onCardOusted();
        }
        AbstractRelic memo = p.getRelic(PonyMaMemoRelic.ID);
        if (memo instanceof PonyMaMemoRelic) {
            ((PonyMaMemoRelic) memo).onCardOusted();
        }
        if (chosen.division == BaseHunyuanCard.Division.NAVY) {
            AbstractRelic tokenHub = p.getRelic(TokenHubCoreRelic.ID);
            if (tokenHub instanceof TokenHubCoreRelic) {
                ((TokenHubCoreRelic) tokenHub).onNavyEvent();
            }
        }
        return true;
    }

    @Override
    public void updateDescription() {
        this.description = DESCRIPTIONS[0];
    }
}
