package aimod.bosses.anthropic.monsters;

import aimod.AIMod;
import aimod.bosses.anthropic.cards.LongSafetyEssayCard;
import aimod.bosses.anthropic.powers.DoomerHypePower;
import aimod.bosses.anthropic.powers.ExportSanctionPower;
import aimod.common.relics.AscendCloudMatrixRelic;
import basemod.abstracts.CustomMonster;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.animations.TalkAction;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.actions.common.DamageAction;
import com.megacrit.cardcrawl.actions.common.GainBlockAction;
import com.megacrit.cardcrawl.actions.common.MakeTempCardInDrawPileAction;
import com.megacrit.cardcrawl.actions.common.RollMoveAction;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.localization.MonsterStrings;
import com.megacrit.cardcrawl.powers.AbstractPower;

/**
 * Act 3 Boss：达里奥 · 阿莫代伊（Dario · 恐慌贩卖机 & 双标安全大师）。
 * 核心机制：
 * 1. 恐慌融资（Doomer Hype）：越喊世界末日，资本护盾与力量越厚！
 * 2. 监管护城河（芯片出口管制）：锁玩家 1 点能量（若携带华为昇腾 CloudMatrix 384，当场完全免疫并反怼！）。
 * 3. 两万字安全小作文：狂塞 3 张废话状态牌占满手牌。
 * 4. ASL-4 物理拔网线（Kill Switch）：按当前恐慌等级成倍放大的终极重击！
 */
public class DarioBoss extends CustomMonster {

    public static final String ID = AIMod.makeID("DarioOverlord");
    private static final MonsterStrings monsterStrings = CardCrawlGame.languagePack.getMonsterStrings(ID);
    public static final String NAME = monsterStrings.NAME;
    public static final String[] MOVES = monsterStrings.MOVES;
    public static final String[] DIALOG = monsterStrings.DIALOG;

    private static final String IMG = AIMod.bossImagePath("monsters/dario_overlord.png");

    private static final byte MOVE_EXPORT_SANCTION = 1;
    private static final byte MOVE_LONG_ESSAY = 2;
    private static final byte MOVE_KILL_SWITCH = 3;

    private int turnCounter = 0;

    public DarioBoss() {
        super(NAME, ID, 420, 0.0f, 0.0f, 360.0f, 400.0f, IMG, 0.0f, 0.0f);
        this.type = EnemyType.BOSS;
        if (AbstractDungeon.ascensionLevel >= 9) {
            setHp(460);
        }
        int sanctionDmg = AbstractDungeon.ascensionLevel >= 4 ? 20 : 18;
        int killSwitchDmg = AbstractDungeon.ascensionLevel >= 4 ? 12 : 10; // x3 multi-hit
        this.damage.add(new DamageInfo(this, sanctionDmg));    // 0: Export Sanction
        this.damage.add(new DamageInfo(this, killSwitchDmg));  // 1: Kill Switch x3
    }

    @Override
    public void usePreBattleAction() {
        CardCrawlGame.music.unsilenceBGM();
        AbstractDungeon.scene.fadeOutAmbiance();
        AbstractDungeon.getCurrRoom().playBgmInstantly("BOSS_BEYOND");
        addToBot(new ApplyPowerAction(this, this, new DoomerHypePower(this, 1), 1));
        addToBot(new TalkAction(this, DIALOG[0], 1.4f, 3.0f));
    }

    @Override
    public void takeTurn() {
        switch (this.nextMove) {
            case MOVE_EXPORT_SANCTION:
                if (AscendCloudMatrixRelic.hasChipSanctionImmunity()) {
                    addToBot(new TalkAction(this, DIALOG[4], 1.4f, 3.0f));
                } else {
                    addToBot(new TalkAction(this, DIALOG[1], 1.2f, 2.8f));
                    addToBot(new ApplyPowerAction(AbstractDungeon.player, this, new ExportSanctionPower(AbstractDungeon.player, 1), 1));
                }
                addToBot(new DamageAction(AbstractDungeon.player, this.damage.get(0), AbstractGameAction.AttackEffect.BLUNT_HEAVY));
                break;

            case MOVE_LONG_ESSAY:
                addToBot(new TalkAction(this, DIALOG[2], 1.3f, 2.8f));
                int hypeLevel = 1;
                AbstractPower hype = getPower(DoomerHypePower.POWER_ID);
                if (hype != null) {
                    hypeLevel = Math.max(1, hype.amount);
                }
                addToBot(new GainBlockAction(this, this, 20 + hypeLevel * 5));
                addToBot(new MakeTempCardInDrawPileAction(new LongSafetyEssayCard(), 3, true, true));
                break;

            case MOVE_KILL_SWITCH:
            default:
                addToBot(new TalkAction(this, DIALOG[3], 1.3f, 2.8f));
                for (int i = 0; i < 3; i++) {
                    addToBot(new DamageAction(AbstractDungeon.player, this.damage.get(1), AbstractGameAction.AttackEffect.LIGHTNING));
                }
                break;
        }
        addToBot(new RollMoveAction(this));
    }

    @Override
    protected void getMove(int num) {
        turnCounter += 1;
        int cycle = turnCounter % 3;
        if (cycle == 1) {
            setMove(MOVES[0], MOVE_EXPORT_SANCTION, Intent.ATTACK_DEBUFF, this.damage.get(0).base);
        } else if (cycle == 2) {
            setMove(MOVES[1], MOVE_LONG_ESSAY, Intent.DEFEND_DEBUFF);
        } else {
            setMove(MOVES[2], MOVE_KILL_SWITCH, Intent.ATTACK, this.damage.get(1).base, 3, true);
        }
    }

    @Override
    public void die() {
        addToTop(new TalkAction(this, DIALOG[5], 1.5f, 3.2f));
        super.die();
        useFastShakeAnimation(5.0f);
        CardCrawlGame.screenShake.rumble(4.0f);
        onBossVictoryLogic();
    }
}
