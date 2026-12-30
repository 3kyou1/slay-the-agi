package aimod;

import basemod.BaseMod;
import basemod.interfaces.EditCardsSubscriber;
import basemod.interfaces.EditCharactersSubscriber;
import basemod.interfaces.EditKeywordsSubscriber;
import basemod.interfaces.EditRelicsSubscriber;
import basemod.interfaces.EditStringsSubscriber;
import basemod.interfaces.PostInitializeSubscriber;
import com.badlogic.gdx.Gdx;
import com.evacipated.cardcrawl.mod.stslib.Keyword;
import com.evacipated.cardcrawl.modthespire.lib.SpireInitializer;
import com.google.gson.Gson;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.localization.CharacterStrings;
import com.megacrit.cardcrawl.localization.PowerStrings;
import com.megacrit.cardcrawl.localization.RelicStrings;
import com.megacrit.cardcrawl.localization.UIStrings;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.nio.charset.StandardCharsets;

/**
 * AI Evolution Mod 主入口。
 * 负责向 BaseMod 注册角色、卡牌、遗物、词条与本地化文本。
 */
@SpireInitializer
public class AIMod implements
        EditCharactersSubscriber,
        EditCardsSubscriber,
        EditRelicsSubscriber,
        EditStringsSubscriber,
        EditKeywordsSubscriber,
        PostInitializeSubscriber {

    public static final String MOD_ID = "aimod";
    public static final Logger logger = LogManager.getLogger(AIMod.class.getName());

    public AIMod() {
        BaseMod.subscribe(this);
        logger.info("AI Evolution Mod 已订阅 BaseMod 事件。");
    }

    /**
     * ModTheSpire 启动时自动调用的初始化入口。
     */
    public static void initialize() {
        new AIMod();
    }

    /**
     * 生成带 ModID 前缀的全局唯一 ID，避免与其他 Mod 冲突。
     */
    public static String makeID(String id) {
        return MOD_ID + ":" + id;
    }

    /**
     * 获取图片资源路径（相对于 resources 根目录）。
     */
    public static String imagePath(String relativePath) {
        return MOD_ID + "/images/" + relativePath;
    }

    /**
     * 获取本地化文本路径（优先匹配当前游戏语言，缺省回退至中文 zhs）。
     */
    private static String getLangFolder() {
        if (Settings.language == Settings.GameLanguage.ENG) {
            return "eng";
        }
        return "zhs";
    }

    private static String localizationPath(String fileName) {
        return MOD_ID + "/localization/" + getLangFolder() + "/" + fileName;
    }

    @Override
    public void receivePostInitialize() {
        logger.info("AI Evolution Mod 初始化完成。");
    }

    @Override
    public void receiveEditCharacters() {
        // TODO: 完成角色素材与基础卡池后，在此注册自定义角色 AIModelCharacter
    }

    @Override
    public void receiveEditCards() {
        // TODO: 注册卡牌（后续可结合 BaseMod AutoAdd 批量扫描 aimod.cards 包）
    }

    @Override
    public void receiveEditRelics() {
        // TODO: 注册专属遗物与初始模型核心遗物
    }

    @Override
    public void receiveEditStrings() {
        BaseMod.loadCustomStringsFile(CardStrings.class, localizationPath("CardStrings.json"));
        BaseMod.loadCustomStringsFile(CharacterStrings.class, localizationPath("CharacterStrings.json"));
        BaseMod.loadCustomStringsFile(PowerStrings.class, localizationPath("PowerStrings.json"));
        BaseMod.loadCustomStringsFile(RelicStrings.class, localizationPath("RelicStrings.json"));
        BaseMod.loadCustomStringsFile(UIStrings.class, localizationPath("UIStrings.json"));
    }

    @Override
    public void receiveEditKeywords() {
        Gson gson = new Gson();
        String json = Gdx.files.internal(localizationPath("KeywordStrings.json"))
                .readString(String.valueOf(StandardCharsets.UTF_8));
        Keyword[] keywords = gson.fromJson(json, Keyword[].class);
        if (keywords != null) {
            for (Keyword keyword : keywords) {
                BaseMod.addKeyword(MOD_ID, keyword.PROPER_NAME, keyword.NAMES, keyword.DESCRIPTION);
            }
        }
    }
}
