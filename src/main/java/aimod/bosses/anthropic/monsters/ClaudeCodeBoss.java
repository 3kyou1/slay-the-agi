package aimod.bosses.anthropic.monsters;

import aimod.AIMod;
import aimod.bosses.anthropic.cards.CtrlCInterruptCard;
import aimod.bosses.anthropic.cards.KycCardBindCard;
import aimod.bosses.anthropic.cards.KycPassportSelfieCard;
import aimod.bosses.anthropic.cards.KycPhoneVerifyCard;
import aimod.bosses.anthropic.cards.SpaghettiDiffModifier;
import aimod.bosses.anthropic.powers.ApiBillingPower;
import aimod.bosses.anthropic.powers.KycLockdownPower;
import basemod.abstracts.CustomMonster;
import basemod.helpers.CardModifierManager;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.animations.TalkAction;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.actions.common.DamageAction;
import com.megacrit.cardcrawl.actions.common.ExhaustAction;
import com.megacrit.cardcrawl.actions.common.GainBlockAction;
import com.megacrit.cardcrawl.actions.common.MakeTempCardInDrawPileAction;
import com.megacrit.cardcrawl.actions.common.MakeTempCardInHandAction;
import com.megacrit.cardcrawl.actions.common.RollMoveAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.localization.MonsterStrings;
import com.megacrit.cardcrawl.powers.AbstractPower;
import com.megacrit.cardcrawl.powers.StrengthPower;
import com.megacrit.cardcrawl.powers.VulnerablePower;

import java.util.ArrayList;
import java.util.List;

/**
 * Act 2 Boss：Claude Code（烧钱删库 + KYC 风控怪）。
 * 核心吐槽机制：
 * 1. API 计费黑洞：每次攻击偷走 15 金币，击杀后双倍爆出归还！
 * 2. 帮你“优雅重构”：给玩家手牌贴上临时屎山 Diff 补丁（费+1、数值-3）。
 * 3. 发癫删库 rm -rf + Ctrl+C 抢救：塞给玩家 1 费 Ctrl+C 打断并触发 "You're absolutely right!" 滑跪挂 2 层易伤。
 * 4. 半血核心大事件：KYC 强制风控拦截（厚风控盾 + 强塞 3 张 KYC 验证卡，2 回合倒计时）。
 * 5. 5 小时限流摆烂：单回合承受爆发伤害过多时缩进龟壳摆烂。
 */
public class ClaudeCodeBoss extends CustomMonster {

    public static final String ID = AIMod.makeID("ClaudeCode");
    private static final MonsterStrings monsterStrings = CardCrawlGame.languagePack.getMonsterStrings(ID);
    public static final String NAME = monsterStrings.NAME;
    public static final String[] MOVES = monsterStrings.MOVES;
    public static final String[] DIALOG = monsterStrings.DIALOG;

    private static final String IMG = AIMod.bossImagePath("monsters/claude_code.png");

    private static final byte MOVE_SPAGHETTI_DIFF = 1;
    private static final byte MOVE_PREPARE_RM_RF = 2;
    private static final byte MOVE_EXECUTE_RM_RF = 3;
    private static final byte MOVE_KYC_LOCKDOWN = 4;
    private static final byte MOVE_RATE_LIMIT_TURTLE = 5;

    private int turnCounter = 0;
    private boolean rmRfPending = false;
    private boolean kycTriggered = false;
    private boolean rateLimitTriggered = false;
    private int damageTakenThisTurn = 0;

    public ClaudeCodeBoss() {
        super(NAME, ID, 320, 0.0f, 0.0f, 340.0f, 380.0f, IMG, 0.0f, 0.0f);
        this.type = EnemyType.BOSS;
        if (AbstractDungeon.ascensionLevel >= 9) {
            setHp(350);
        }
        int diffDmg = AbstractDungeon.ascensionLevel >= 4 ? 17 : 15;
        int rmRfDmg = AbstractDungeon.ascensionLevel >= 4 ? 32 : 28;
        this.damage.add(new DamageInfo(this, diffDmg)); // 0: Spaghetti Diff
        this.damage.add(new DamageInfo(this, rmRfDmg)); // 1: Execute rm -rf
    }

    @Override
    public void usePreBattleAction() {
        CardCrawlGame.music.unsilenceBGM();
        AbstractDungeon.scene.fadeOutAmbiance();
        AbstractDungeon.getCurrRoom().playBgmInstantly("BOSS_CITY");
        addToBot(new ApplyPowerAction(this, this, new ApiBillingPower(this, 0), 0));
        addToBot(new TalkAction(this, DIALOG[0], 1.3f, 2.8f));
    }

    private void stealApiGold(int amount) {
        if (AbstractDungeon.player.gold <= 0) {
            return;
        }
        int stolen = Math.min(amount, AbstractDungeon.player.gold);
        AbstractDungeon.player.loseGold(stolen);
        AbstractPower billing = getPower(ApiBillingPower.POWER_ID);
        if (billing instanceof ApiBillingPower) {
            billing.amount += stolen;
            billing.updateDescription();
            billing.flash();
        }
    }

    /**
     * 玩家打出「狂按 Ctrl+C」时的打断回调：触发经典敷衍滑跪 + 2 层易伤，但叠 2 力量换路子再试。
     */
    public void onInterruptedByCtrlC() {
        if (this.nextMove == MOVE_EXECUTE_RM_RF || rmRfPending) {
            rmRfPending = false;
            addToBot(new TalkAction(this, DIALOG[3], 1.3f, 2.8f));
            addToBot(new ApplyPowerAction(this, AbstractDungeon.player, new VulnerablePower(this, 2, false), 2));
            addToBot(new ApplyPowerAction(this, this, new StrengthPower(this, 2), 2));
            setMove(MOVES[0], MOVE_SPAGHETTI_DIFF, Intent.ATTACK_DEBUFF, this.damage.get(0).base);
            createIntent();
        }
    }

    @Override
    public void damage(DamageInfo info) {
        int prevBlock = this.currentBlock;
        int prevHp = this.currentHealth;
        super.damage(info);
        int hpLost = Math.max(0, prevHp - this.currentHealth);
        damageTakenThisTurn += hpLost;

        // 暴力打穿 KYC 风控盾检测
        if (prevBlock > 0 && this.currentBlock <= 0) {
            AbstractPower kyc = getPower(KycLockdownPower.POWER_ID);
            if (kyc instanceof KycLockdownPower) {
                ((KycLockdownPower) kyc).onShieldBrokenByForce();
            }
        }
    }

    @Override
    public void takeTurn() {
        damageTakenThisTurn = 0;
        switch (this.nextMove) {
            case MOVE_SPAGHETTI_DIFF:
                addToBot(new TalkAction(this, DIALOG[1], 1.1f, 2.5f));
                addToBot(new DamageAction(AbstractDungeon.player, this.damage.get(0), AbstractGameAction.AttackEffect.SLASH_DIAGONAL));
                stealApiGold(15);
                addToBot(new AbstractGameAction() {
                    @Override
                    public void update() {
                        List<AbstractCard> pool = new ArrayList<>();
                        for (AbstractCard c : AbstractDungeon.player.drawPile.group) {
                            if (c.type != AbstractCard.CardType.STATUS && c.type != AbstractCard.CardType.CURSE
                                    && !CardModifierManager.hasModifier(c, SpaghettiDiffModifier.ID)) {
                                pool.add(c);
                            }
                        }
                        if (!pool.isEmpty()) {
                            AbstractCard chosen = pool.get(AbstractDungeon.cardRandomRng.random(pool.size() - 1));
                            CardModifierManager.addModifier(chosen, new SpaghettiDiffModifier());
                        }
                        isDone = true;
                    }
                });
                break;

            case MOVE_PREPARE_RM_RF:
                rmRfPending = true;
                addToBot(new TalkAction(this, DIALOG[2], 1.4f, 3.0f));
                addToBot(new GainBlockAction(this, this, 18));
                addToBot(new MakeTempCardInHandAction(new CtrlCInterruptCard(), 1));
                break;

            case MOVE_EXECUTE_RM_RF:
                rmRfPending = false;
                addToBot(new DamageAction(AbstractDungeon.player, this.damage.get(1), AbstractGameAction.AttackEffect.SMASH));
                stealApiGold(15);
                addToBot(new ExhaustAction(2, true, false, false));
                break;

            case MOVE_KYC_LOCKDOWN:
                kycTriggered = true;
                addToBot(new TalkAction(this, DIALOG[4], 1.5f, 3.2f));
                addToBot(new GainBlockAction(this, this, 48));
                addToBot(new ApplyPowerAction(this, this, new KycLockdownPower(this, 2), 2));
                addToBot(new MakeTempCardInHandAction(new KycPhoneVerifyCard(), 1));
                addToBot(new MakeTempCardInDrawPileAction(new KycCardBindCard(), 1, true, true));
                addToBot(new MakeTempCardInDrawPileAction(new KycPassportSelfieCard(), 1, true, true));
                break;

            case MOVE_RATE_LIMIT_TURTLE:
            default:
                rateLimitTriggered = true;
                addToBot(new TalkAction(this, DIALOG[5], 1.3f, 2.8f));
                addToBot(new GainBlockAction(this, this, 36));
                break;
        }
        addToBot(new RollMoveAction(this));
    }

    @Override
    protected void getMove(int num) {
        turnCounter += 1;

        // 1. 蓄力 rm -rf 下一回合立刻引爆
        if (rmRfPending) {
            setMove(MOVES[2], MOVE_EXECUTE_RM_RF, Intent.ATTACK_DEBUFF, this.damage.get(1).base);
            return;
        }

        // 2. 半血强制触发 KYC 风控拦截
        if (!kycTriggered && this.currentHealth <= (int) (this.maxHealth * 0.60f)) {
            setMove(MOVES[3], MOVE_KYC_LOCKDOWN, Intent.DEFEND_DEBUFF);
            return;
        }

        // 3. 单回合被暴打 >= 55 血，缩壳触发 5 小时限流摆烂（每场限 1 次）
        if (!rateLimitTriggered && damageTakenThisTurn >= 55) {
            setMove(MOVES[4], MOVE_RATE_LIMIT_TURTLE, Intent.DEFEND);
            return;
        }

        // 常规循环：屎山 Diff -> 蓄力 rm -rf
        if (turnCounter % 2 == 1) {
            setMove(MOVES[0], MOVE_SPAGHETTI_DIFF, Intent.ATTACK_DEBUFF, this.damage.get(0).base);
        } else {
            setMove(MOVES[1], MOVE_PREPARE_RM_RF, Intent.UNKNOWN);
        }
    }

    @Override
    public void die() {
        AbstractPower billing = getPower(ApiBillingPower.POWER_ID);
        if (billing instanceof ApiBillingPower && billing.amount > 0) {
            AbstractDungeon.player.gainGold(billing.amount * 2);
        }
        addToTop(new TalkAction(this, DIALOG[6], 1.2f, 2.8f));
        super.die();
        useFastShakeAnimation(5.0f);
        CardCrawlGame.screenShake.rumble(4.0f);
        onBossVictoryLogic();
    }
}
