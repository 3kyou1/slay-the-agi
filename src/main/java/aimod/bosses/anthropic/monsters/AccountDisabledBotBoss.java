package aimod.bosses.anthropic.monsters;

import aimod.AIMod;
import aimod.bosses.anthropic.cards.BannedCardModifier;
import aimod.bosses.anthropic.cards.PreachyLectureCard;
import basemod.abstracts.CustomMonster;
import basemod.helpers.CardModifierManager;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.animations.TalkAction;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.actions.common.DamageAction;
import com.megacrit.cardcrawl.actions.common.GainBlockAction;
import com.megacrit.cardcrawl.actions.common.MakeTempCardInDiscardAction;
import com.megacrit.cardcrawl.actions.common.RollMoveAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.localization.MonsterStrings;
import com.megacrit.cardcrawl.powers.StrengthPower;
import com.megacrit.cardcrawl.powers.WeakPower;

import java.util.ArrayList;
import java.util.List;

/**
 * Act 1 Boss：秒封审核机（Account Disabled Bot）。
 * 招式：无理由红章封号（锁手牌 1 回合）、爹味道德说教（塞状态牌）、半血偷偷降智但嘴硬。
 */
public class AccountDisabledBotBoss extends CustomMonster {

    public static final String ID = AIMod.makeID("AccountDisabledBot");
    private static final MonsterStrings monsterStrings = CardCrawlGame.languagePack.getMonsterStrings(ID);
    public static final String NAME = monsterStrings.NAME;
    public static final String[] MOVES = monsterStrings.MOVES;
    public static final String[] DIALOG = monsterStrings.DIALOG;

    private static final String IMG = AIMod.bossImagePath("monsters/ban_bot.png");

    private static final byte MOVE_BAN_STAMP = 1;
    private static final byte MOVE_PREACHY_LECTURE = 2;
    private static final byte MOVE_SILENT_NERF = 3;
    private static final byte MOVE_HEAVY_STRIKE = 4;

    private int turnCounter = 0;
    private boolean silentNerfTriggered = false;

    public AccountDisabledBotBoss() {
        super(NAME, ID, 220, 0.0f, 0.0f, 320.0f, 360.0f, IMG, 0.0f, 0.0f);
        this.type = EnemyType.BOSS;
        if (AbstractDungeon.ascensionLevel >= 9) {
            setHp(240);
        }
        int banDmg = AbstractDungeon.ascensionLevel >= 4 ? 13 : 11;
        int heavyDmg = AbstractDungeon.ascensionLevel >= 4 ? 20 : 17;
        this.damage.add(new DamageInfo(this, banDmg));   // 0: Ban Stamp
        this.damage.add(new DamageInfo(this, heavyDmg)); // 1: Heavy Strike
    }

    @Override
    public void usePreBattleAction() {
        CardCrawlGame.music.unsilenceBGM();
        AbstractDungeon.scene.fadeOutAmbiance();
        AbstractDungeon.getCurrRoom().playBgmInstantly("BOSS_BOTTOM");
        addToBot(new TalkAction(this, DIALOG[0], 1.2f, 2.8f));
    }

    @Override
    public void takeTurn() {
        switch (this.nextMove) {
            case MOVE_BAN_STAMP:
                addToBot(new TalkAction(this, DIALOG[1], 1.0f, 2.5f));
                addToBot(new DamageAction(AbstractDungeon.player, this.damage.get(0), AbstractGameAction.AttackEffect.BLUNT_HEAVY));
                addToBot(new AbstractGameAction() {
                    @Override
                    public void update() {
                        List<AbstractCard> candidates = new ArrayList<>();
                        for (AbstractCard c : AbstractDungeon.player.drawPile.group) {
                            if (c.type != AbstractCard.CardType.STATUS && c.type != AbstractCard.CardType.CURSE
                                    && !CardModifierManager.hasModifier(c, BannedCardModifier.ID)) {
                                candidates.add(c);
                            }
                        }
                        if (!candidates.isEmpty()) {
                            AbstractCard target = candidates.get(AbstractDungeon.cardRandomRng.random(candidates.size() - 1));
                            CardModifierManager.addModifier(target, new BannedCardModifier());
                        }
                        isDone = true;
                    }
                });
                break;

            case MOVE_PREACHY_LECTURE:
                addToBot(new TalkAction(this, DIALOG[2], 1.0f, 2.5f));
                addToBot(new GainBlockAction(this, this, 16));
                addToBot(new MakeTempCardInDiscardAction(new PreachyLectureCard(), 2));
                break;

            case MOVE_SILENT_NERF:
                silentNerfTriggered = true;
                addToBot(new TalkAction(this, DIALOG[3], 1.4f, 3.0f));
                addToBot(new GainBlockAction(this, this, 28));
                // 偷偷降智搞怪效果：自己挂 1 层虚弱同时加 2 点力量嘴硬
                addToBot(new ApplyPowerAction(this, this, new WeakPower(this, 1, true), 1));
                addToBot(new ApplyPowerAction(this, this, new StrengthPower(this, 2), 2));
                break;

            case MOVE_HEAVY_STRIKE:
            default:
                addToBot(new DamageAction(AbstractDungeon.player, this.damage.get(1), AbstractGameAction.AttackEffect.SMASH));
                break;
        }
        addToBot(new RollMoveAction(this));
    }

    @Override
    protected void getMove(int num) {
        turnCounter += 1;
        if (!silentNerfTriggered && this.currentHealth <= this.maxHealth / 2) {
            setMove(MOVES[2], MOVE_SILENT_NERF, Intent.DEFEND_BUFF);
            return;
        }
        int cycle = turnCounter % 3;
        if (cycle == 1) {
            setMove(MOVES[0], MOVE_BAN_STAMP, Intent.ATTACK_DEBUFF, this.damage.get(0).base);
        } else if (cycle == 2) {
            setMove(MOVES[1], MOVE_PREACHY_LECTURE, Intent.DEFEND_DEBUFF);
        } else {
            setMove(MOVES[3], MOVE_HEAVY_STRIKE, Intent.ATTACK, this.damage.get(1).base);
        }
    }

    @Override
    public void die() {
        addToTop(new TalkAction(this, DIALOG[4], 1.0f, 2.5f));
        super.die();
        useFastShakeAnimation(5.0f);
        CardCrawlGame.screenShake.rumble(4.0f);
        onBossVictoryLogic();
    }
}
