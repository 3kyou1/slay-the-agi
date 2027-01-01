package aimod.factions.hunyuan.character;

import aimod.AIMod;
import aimod.factions.hunyuan.cards.ArmyDefendCard;
import aimod.factions.hunyuan.cards.ArmyStrikeCard;
import aimod.factions.hunyuan.cards.CashCowCard;
import aimod.factions.hunyuan.cards.NavyStrikeCard;
import aimod.factions.hunyuan.cards.QingyunRecruitCard;
import aimod.factions.hunyuan.powers.ArmyNavySystemPower;
import aimod.factions.hunyuan.relics.ArmyNavyRivalryRelic;
import basemod.abstracts.CustomPlayer;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.evacipated.cardcrawl.modthespire.lib.SpireEnum;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.core.EnergyManager;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.helpers.CardLibrary;
import com.megacrit.cardcrawl.helpers.FontHelper;
import com.megacrit.cardcrawl.helpers.ScreenShake;
import com.megacrit.cardcrawl.localization.CharacterStrings;
import com.megacrit.cardcrawl.screens.CharSelectInfo;

import java.util.ArrayList;

/**
 * 腾讯 · 混元（Hy）可玩角色：陆海两军赛马对打 × 降本增效转岗 × 拆墙整编与 3D/微信王牌。
 */
public class HunyuanCharacter extends CustomPlayer {

    public static final String ID = AIMod.makeID("hunyuan");

    private static CharacterStrings getCharStrings() {
        return CardCrawlGame.languagePack.getCharacterString(ID);
    }

    public static final Color HUNYUAN_COLOR = new Color(0.08f, 0.72f, 0.65f, 1.0f);

    public static final int STARTING_HP = 78;
    public static final int MAX_HP = 78;
    public static final int STARTING_GOLD = 99;
    public static final int CARD_DRAW = 5;
    public static final int ORB_SLOTS = 0;
    public static final int ENERGY_PER_TURN = 3;

    public static final String SHOULDER_1 = AIMod.factionImagePath("hunyuan", "character/shoulder.png");
    public static final String SHOULDER_2 = AIMod.factionImagePath("hunyuan", "character/shoulder2.png");
    public static final String CORPSE = AIMod.factionImagePath("hunyuan", "character/corpse.png");
    public static final String IDLE = AIMod.factionImagePath("hunyuan", "character/idle.png");
    public static final String SELECT_BUTTON = AIMod.factionImagePath("hunyuan", "character/select/button.png");
    public static final String SELECT_PORTRAIT = AIMod.factionImagePath("hunyuan", "character/select/portrait.png");

    private static final String[] ORB_TEXTURES = {
            AIMod.factionImagePath("hunyuan", "character/orb/layer1.png"),
            AIMod.factionImagePath("hunyuan", "character/orb/layer2.png"),
            AIMod.factionImagePath("hunyuan", "character/orb/layer3.png"),
            AIMod.factionImagePath("hunyuan", "character/orb/layer4.png"),
            AIMod.factionImagePath("hunyuan", "character/orb/layer5.png"),
            AIMod.factionImagePath("hunyuan", "character/orb/layer6.png"),
            AIMod.factionImagePath("hunyuan", "character/orb/layer1d.png"),
            AIMod.factionImagePath("hunyuan", "character/orb/layer2d.png"),
            AIMod.factionImagePath("hunyuan", "character/orb/layer3d.png"),
            AIMod.factionImagePath("hunyuan", "character/orb/layer4d.png"),
            AIMod.factionImagePath("hunyuan", "character/orb/layer5d.png")
    };
    private static final String ORB_VFX = AIMod.factionImagePath("hunyuan", "character/orb/vfx.png");
    private static final float[] LAYER_SPEEDS = {0.0f, -18.0f, 14.0f, -9.0f, 7.0f};

    public static class Enums {
        @SpireEnum
        public static AbstractPlayer.PlayerClass HUNYUAN;

        @SpireEnum(name = "HUNYUAN_TEAL")
        public static AbstractCard.CardColor CARD_COLOR;

        @SpireEnum(name = "HUNYUAN_TEAL")
        public static CardLibrary.LibraryType LIBRARY_TYPE;
    }

    public HunyuanCharacter(String name) {
        super(name, Enums.HUNYUAN, ORB_TEXTURES, ORB_VFX, LAYER_SPEEDS, null, null);
        initializeClass(
                IDLE,
                SHOULDER_2,
                SHOULDER_1,
                CORPSE,
                getLoadout(),
                0.0f, -10.0f, 240.0f, 280.0f,
                new EnergyManager(ENERGY_PER_TURN)
        );
        this.dialogX = this.drawX + 0.0f * Settings.scale;
        this.dialogY = this.drawY + 220.0f * Settings.scale;
    }

    @Override
    public void applyStartOfCombatLogic() {
        super.applyStartOfCombatLogic();
        // 保底挂载陆海排挤核心系统（即使 Neow 换掉初始遗物也保证职业核心机制正常运行）
        if (!this.hasPower(ArmyNavySystemPower.POWER_ID)) {
            AbstractDungeon.actionManager.addToBottom(
                    new ApplyPowerAction(this, this, new ArmyNavySystemPower(this))
            );
        }
    }

    @Override
    public ArrayList<String> getStartingDeck() {
        ArrayList<String> deck = new ArrayList<>();
        for (int i = 0; i < 3; i++) {
            deck.add(ArmyStrikeCard.ID);
        }
        for (int i = 0; i < 3; i++) {
            deck.add(ArmyDefendCard.ID);
        }
        for (int i = 0; i < 2; i++) {
            deck.add(NavyStrikeCard.ID);
        }
        deck.add(CashCowCard.ID);
        deck.add(QingyunRecruitCard.ID);
        return deck;
    }

    @Override
    public ArrayList<String> getStartingRelics() {
        ArrayList<String> relics = new ArrayList<>();
        relics.add(ArmyNavyRivalryRelic.ID);
        return relics;
    }

    @Override
    public CharSelectInfo getLoadout() {
        CharacterStrings cs = getCharStrings();
        return new CharSelectInfo(
                cs.NAMES[0],
                cs.TEXT[0],
                STARTING_HP,
                MAX_HP,
                ORB_SLOTS,
                STARTING_GOLD,
                CARD_DRAW,
                this,
                getStartingRelics(),
                getStartingDeck(),
                false
        );
    }

    @Override
    public String getTitle(PlayerClass playerClass) {
        return getCharStrings().NAMES[1];
    }

    @Override
    public AbstractCard.CardColor getCardColor() {
        return Enums.CARD_COLOR;
    }

    @Override
    public Color getCardRenderColor() {
        return HUNYUAN_COLOR.cpy();
    }

    @Override
    public AbstractCard getStartCardForEvent() {
        return new QingyunRecruitCard();
    }

    @Override
    public Color getCardTrailColor() {
        return HUNYUAN_COLOR.cpy();
    }

    @Override
    public int getAscensionMaxHPLoss() {
        return 4;
    }

    @Override
    public BitmapFont getEnergyNumFont() {
        return FontHelper.energyNumFontGreen;
    }

    @Override
    public void doCharSelectScreenSelectEffect() {
        CardCrawlGame.sound.playA("BLOCK_GAIN_1", 0.1f);
        CardCrawlGame.screenShake.shake(ScreenShake.ShakeIntensity.LOW, ScreenShake.ShakeDur.SHORT, false);
    }

    @Override
    public String getCustomModeCharacterButtonSoundKey() {
        return "BLOCK_GAIN_1";
    }

    @Override
    public String getLocalizedCharacterName() {
        return getCharStrings().NAMES[0];
    }

    @Override
    public AbstractPlayer newInstance() {
        return new HunyuanCharacter(this.name);
    }

    @Override
    public String getSpireHeartText() {
        CharacterStrings cs = getCharStrings();
        return cs.TEXT.length > 1 ? cs.TEXT[1] : cs.TEXT[0];
    }

    @Override
    public Color getSlashAttackColor() {
        return HUNYUAN_COLOR.cpy();
    }

    @Override
    public AbstractGameAction.AttackEffect[] getSpireHeartSlashEffect() {
        return new AbstractGameAction.AttackEffect[] {
                AbstractGameAction.AttackEffect.SLASH_HORIZONTAL,
                AbstractGameAction.AttackEffect.BLUNT_HEAVY,
                AbstractGameAction.AttackEffect.SLASH_DIAGONAL
        };
    }

    @Override
    public String getVampireText() {
        CharacterStrings cs = getCharStrings();
        return cs.TEXT.length > 2 ? cs.TEXT[2] : cs.TEXT[0];
    }
}
