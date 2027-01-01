package aimod.factions.deepseek.character;

import aimod.AIMod;
import aimod.factions.deepseek.cards.DeepSeekDefend;
import aimod.factions.deepseek.cards.DeepSeekStrike;
import aimod.factions.deepseek.cards.TempDownGeekCard;
import aimod.factions.deepseek.cards.TempUpWhaleCard;
import aimod.factions.deepseek.relics.TemperatureCoreRelic;
import basemod.abstracts.CustomPlayer;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.evacipated.cardcrawl.modthespire.lib.SpireEnum;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.core.EnergyManager;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.helpers.CardLibrary;
import com.megacrit.cardcrawl.helpers.FontHelper;
import com.megacrit.cardcrawl.helpers.ScreenShake;
import com.megacrit.cardcrawl.localization.CharacterStrings;
import com.megacrit.cardcrawl.screens.CharSelectInfo;

import java.util.ArrayList;

/**
 * 首发可玩角色：DeepSeek（温度双态：Temp 0.0 极致理工男 ⇄ Temp 1.5 二次元鲸鱼娘）。
 */
public class DeepSeekCharacter extends CustomPlayer {

    public static final String ID = AIMod.makeID("deepseek");

    private static CharacterStrings getCharStrings() {
        return CardCrawlGame.languagePack.getCharacterString(ID);
    }

    public static final Color DEEPSEEK_COLOR = new Color(0.24f, 0.56f, 0.96f, 1.0f);

    public static final int STARTING_HP = 72;
    public static final int MAX_HP = 72;
    public static final int STARTING_GOLD = 99;
    public static final int CARD_DRAW = 5;
    public static final int ORB_SLOTS = 0;
    public static final int ENERGY_PER_TURN = 3;

    public static final String SHOULDER_1 = AIMod.factionImagePath("deepseek", "character/shoulder.png");
    public static final String SHOULDER_2 = AIMod.factionImagePath("deepseek", "character/shoulder2.png");
    public static final String CORPSE = AIMod.factionImagePath("deepseek", "character/corpse.png");
    public static final String IDLE = AIMod.factionImagePath("deepseek", "character/idle.png");
    public static final String SELECT_BUTTON = AIMod.factionImagePath("deepseek", "character/select/button.png");
    public static final String SELECT_PORTRAIT = AIMod.factionImagePath("deepseek", "character/select/portrait.png");

    private static final String[] ORB_TEXTURES = {
            AIMod.factionImagePath("deepseek", "character/orb/layer1.png"),
            AIMod.factionImagePath("deepseek", "character/orb/layer2.png"),
            AIMod.factionImagePath("deepseek", "character/orb/layer3.png"),
            AIMod.factionImagePath("deepseek", "character/orb/layer4.png"),
            AIMod.factionImagePath("deepseek", "character/orb/layer5.png"),
            AIMod.factionImagePath("deepseek", "character/orb/layer6.png"),
            AIMod.factionImagePath("deepseek", "character/orb/layer1d.png"),
            AIMod.factionImagePath("deepseek", "character/orb/layer2d.png"),
            AIMod.factionImagePath("deepseek", "character/orb/layer3d.png"),
            AIMod.factionImagePath("deepseek", "character/orb/layer4d.png"),
            AIMod.factionImagePath("deepseek", "character/orb/layer5d.png")
    };
    private static final String ORB_VFX = AIMod.factionImagePath("deepseek", "character/orb/vfx.png");
    private static final float[] LAYER_SPEEDS = {0.0f, -20.0f, 15.0f, -10.0f, 8.0f};

    public static class Enums {
        @SpireEnum
        public static AbstractPlayer.PlayerClass DEEPSEEK;

        @SpireEnum(name = "DEEPSEEK_BLUE")
        public static AbstractCard.CardColor CARD_COLOR;

        @SpireEnum(name = "DEEPSEEK_BLUE")
        public static CardLibrary.LibraryType LIBRARY_TYPE;
    }

    public DeepSeekCharacter(String name) {
        super(name, Enums.DEEPSEEK, ORB_TEXTURES, ORB_VFX, LAYER_SPEEDS, null, null);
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
    public ArrayList<String> getStartingDeck() {
        ArrayList<String> deck = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            deck.add(DeepSeekStrike.ID);
        }
        for (int i = 0; i < 4; i++) {
            deck.add(DeepSeekDefend.ID);
        }
        deck.add(TempUpWhaleCard.ID);
        deck.add(TempDownGeekCard.ID);
        return deck;
    }

    @Override
    public ArrayList<String> getStartingRelics() {
        ArrayList<String> relics = new ArrayList<>();
        relics.add(TemperatureCoreRelic.ID);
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
        return DEEPSEEK_COLOR.cpy();
    }

    @Override
    public AbstractCard getStartCardForEvent() {
        return new TempDownGeekCard();
    }

    @Override
    public Color getCardTrailColor() {
        return DEEPSEEK_COLOR.cpy();
    }

    @Override
    public int getAscensionMaxHPLoss() {
        return 4;
    }

    @Override
    public BitmapFont getEnergyNumFont() {
        return FontHelper.energyNumFontBlue;
    }

    @Override
    public void doCharSelectScreenSelectEffect() {
        CardCrawlGame.sound.playA("ORB_LIGHTNING_CHANNEL", 0.1f);
        CardCrawlGame.screenShake.shake(ScreenShake.ShakeIntensity.LOW, ScreenShake.ShakeDur.SHORT, false);
    }

    @Override
    public String getCustomModeCharacterButtonSoundKey() {
        return "ORB_LIGHTNING_CHANNEL";
    }

    @Override
    public String getLocalizedCharacterName() {
        return getCharStrings().NAMES[0];
    }

    @Override
    public AbstractPlayer newInstance() {
        return new DeepSeekCharacter(this.name);
    }

    @Override
    public String getSpireHeartText() {
        CharacterStrings cs = getCharStrings();
        return cs.TEXT.length > 1 ? cs.TEXT[1] : cs.TEXT[0];
    }

    @Override
    public Color getSlashAttackColor() {
        return DEEPSEEK_COLOR.cpy();
    }

    @Override
    public AbstractGameAction.AttackEffect[] getSpireHeartSlashEffect() {
        return new AbstractGameAction.AttackEffect[] {
                AbstractGameAction.AttackEffect.SLASH_HORIZONTAL,
                AbstractGameAction.AttackEffect.LIGHTNING,
                AbstractGameAction.AttackEffect.SLASH_HEAVY
        };
    }

    @Override
    public String getVampireText() {
        CharacterStrings cs = getCharStrings();
        return cs.TEXT.length > 2 ? cs.TEXT[2] : cs.TEXT[0];
    }
}
