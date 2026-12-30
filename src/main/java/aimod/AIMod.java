package aimod;

import aimod.common.relics.AscendCloudMatrixRelic;
import aimod.common.relics.CppCoreRelic;
import aimod.common.relics.LinuxKernelRelic;
import aimod.common.relics.MooncakeCacheRelic;
import aimod.common.relics.PythonGlueRelic;
import aimod.common.relics.RustBorrowCheckerRelic;
import aimod.common.relics.UvFastStartRelic;
import aimod.common.relics.VllmPagedAttentionRelic;
import basemod.BaseMod;
import basemod.helpers.RelicType;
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
import com.megacrit.cardcrawl.localization.EventStrings;
import com.megacrit.cardcrawl.localization.MonsterStrings;
import com.megacrit.cardcrawl.localization.PotionStrings;
import com.megacrit.cardcrawl.localization.PowerStrings;
import com.megacrit.cardcrawl.localization.RelicStrings;
import com.megacrit.cardcrawl.localization.UIStrings;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.nio.charset.StandardCharsets;

/**
 * AI Evolution Mod 主入口。
 * 采用按模块拆分架构：common（共用生态）+ bosses/anthropic（反派三层）+ factions/<company>（八大主角公司）。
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

    /**
     * 八大可玩公司阵营目录名（与 java 包、images、audio、localization、doc 镜像一致）。
     */
    public static final String[] FACTIONS = {
            "openai",
            "deepseek",
            "qwen",
            "gemini",
            "zhipu_kimi",
            "doubao",
            "hunyuan",
            "grok"
    };

    public AIMod() {
        BaseMod.subscribe(this);
        logger.info("AI Evolution Mod 已订阅 BaseMod 事件。");
    }

    public static void initialize() {
        new AIMod();
    }

    public static String makeID(String id) {
        return MOD_ID + ":" + id;
    }

    public static String commonImagePath(String relativePath) {
        return MOD_ID + "/images/common/" + relativePath;
    }

    public static String bossImagePath(String relativePath) {
        return MOD_ID + "/images/bosses/anthropic/" + relativePath;
    }

    public static String factionImagePath(String faction, String relativePath) {
        return MOD_ID + "/images/factions/" + faction + "/" + relativePath;
    }

    private static String getLangFolder() {
        if (Settings.language == Settings.GameLanguage.ENG) {
            return "eng";
        }
        return "zhs";
    }

    private static String localizationRoot() {
        return MOD_ID + "/localization/" + getLangFolder() + "/";
    }

    private static void loadStringsIfExists(Class<?> stringType, String path) {
        if (Gdx.files.internal(path).exists()) {
            BaseMod.loadCustomStringsFile(stringType, path);
        }
    }

    private static void loadKeywordsIfExists(Gson gson, String path) {
        if (!Gdx.files.internal(path).exists()) {
            return;
        }
        String json = Gdx.files.internal(path).readString(String.valueOf(StandardCharsets.UTF_8));
        Keyword[] keywords = gson.fromJson(json, Keyword[].class);
        if (keywords != null) {
            for (Keyword keyword : keywords) {
                BaseMod.addKeyword(MOD_ID, keyword.PROPER_NAME, keyword.NAMES, keyword.DESCRIPTION);
            }
        }
    }

    @Override
    public void receivePostInitialize() {
        // TODO: 注册三层 Anthropic Boss（BaseMod.addBoss）与共用 AI Native 事件/药水
        logger.info("AI Evolution Mod 初始化完成。");
    }

    @Override
    public void receiveEditCharacters() {
        // TODO: 按开发进度逐个注册 factions/<company> 角色
    }

    @Override
    public void receiveEditCards() {
        // TODO: 扫描并注册 common / bosses.anthropic / factions.* 卡牌
    }

    @Override
    public void receiveEditRelics() {
        // 首批共用纯血 AI 遗物（全部注册进 SHARED 池）
        BaseMod.addRelic(new AscendCloudMatrixRelic(), RelicType.SHARED);
        BaseMod.addRelic(new VllmPagedAttentionRelic(), RelicType.SHARED);
        BaseMod.addRelic(new MooncakeCacheRelic(), RelicType.SHARED);
        BaseMod.addRelic(new RustBorrowCheckerRelic(), RelicType.SHARED);
        BaseMod.addRelic(new PythonGlueRelic(), RelicType.SHARED);
        BaseMod.addRelic(new CppCoreRelic(), RelicType.SHARED);
        BaseMod.addRelic(new UvFastStartRelic(), RelicType.SHARED);
        BaseMod.addRelic(new LinuxKernelRelic(), RelicType.SHARED);
    }

    @Override
    public void receiveEditStrings() {
        String root = localizationRoot();

        // 1. 共用 AI Native 生态文案
        String commonDir = root + "common/";
        loadStringsIfExists(CardStrings.class, commonDir + "CardStrings.json");
        loadStringsIfExists(PowerStrings.class, commonDir + "PowerStrings.json");
        loadStringsIfExists(RelicStrings.class, commonDir + "RelicStrings.json");
        loadStringsIfExists(PotionStrings.class, commonDir + "PotionStrings.json");
        loadStringsIfExists(EventStrings.class, commonDir + "EventStrings.json");
        loadStringsIfExists(UIStrings.class, commonDir + "UIStrings.json");

        // 2. 反派三层 Boss（Anthropic）文案
        String bossDir = root + "bosses/anthropic/";
        loadStringsIfExists(MonsterStrings.class, bossDir + "MonsterStrings.json");
        loadStringsIfExists(CardStrings.class, bossDir + "CardStrings.json");
        loadStringsIfExists(PowerStrings.class, bossDir + "PowerStrings.json");
        loadStringsIfExists(UIStrings.class, bossDir + "UIStrings.json");

        // 3. 八大公司阵营各自独立文案（避免多人协作冲突）
        for (String faction : FACTIONS) {
            String dir = root + "factions/" + faction + "/";
            loadStringsIfExists(CardStrings.class, dir + "CardStrings.json");
            loadStringsIfExists(CharacterStrings.class, dir + "CharacterStrings.json");
            loadStringsIfExists(PowerStrings.class, dir + "PowerStrings.json");
            loadStringsIfExists(RelicStrings.class, dir + "RelicStrings.json");
            loadStringsIfExists(UIStrings.class, dir + "UIStrings.json");
        }
    }

    @Override
    public void receiveEditKeywords() {
        Gson gson = new Gson();
        String root = localizationRoot();
        loadKeywordsIfExists(gson, root + "common/KeywordStrings.json");
        for (String faction : FACTIONS) {
            loadKeywordsIfExists(gson, root + "factions/" + faction + "/KeywordStrings.json");
        }
    }
}
