package aimod;

import aimod.bosses.anthropic.cards.CtrlCInterruptCard;
import aimod.bosses.anthropic.cards.KycCardBindCard;
import aimod.bosses.anthropic.cards.KycPassportSelfieCard;
import aimod.bosses.anthropic.cards.KycPhoneVerifyCard;
import aimod.bosses.anthropic.cards.LongSafetyEssayCard;
import aimod.bosses.anthropic.cards.PreachyLectureCard;
import aimod.bosses.anthropic.monsters.AccountDisabledBotBoss;
import aimod.bosses.anthropic.monsters.ClaudeCodeBoss;
import aimod.bosses.anthropic.monsters.DarioBoss;
import aimod.common.cards.LatentNoiseCard;
import aimod.common.cards.WhisperCounterCard;
import aimod.common.relics.*;
import aimod.factions.deepseek.cards.*;
import aimod.factions.deepseek.character.DeepSeekCharacter;
import aimod.factions.deepseek.relics.*;
import aimod.factions.hunyuan.cards.*;
import aimod.factions.hunyuan.character.HunyuanCharacter;
import aimod.factions.hunyuan.relics.*;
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
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.dungeons.Exordium;
import com.megacrit.cardcrawl.dungeons.TheBeyond;
import com.megacrit.cardcrawl.dungeons.TheCity;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.localization.CharacterStrings;
import com.megacrit.cardcrawl.localization.EventStrings;
import com.megacrit.cardcrawl.localization.MonsterStrings;
import com.megacrit.cardcrawl.localization.PotionStrings;
import com.megacrit.cardcrawl.localization.PowerStrings;
import com.megacrit.cardcrawl.localization.RelicStrings;
import com.megacrit.cardcrawl.localization.UIStrings;
import com.megacrit.cardcrawl.relics.AbstractRelic;
import com.megacrit.cardcrawl.unlock.UnlockTracker;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.nio.charset.StandardCharsets;

/**
 * AI Evolution Mod 主入口。
 * 采用按模块拆分架构：common（50 件纯血共用遗物与生态）+ bosses/anthropic（反派三层）+ factions/<company>（八大主角阵营）。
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
    public static final com.badlogic.gdx.graphics.Color DEEPSEEK_COLOR = new com.badlogic.gdx.graphics.Color(0.24f, 0.56f, 0.96f, 1.0f);
    public static final com.badlogic.gdx.graphics.Color HUNYUAN_COLOR = new com.badlogic.gdx.graphics.Color(0.08f, 0.72f, 0.65f, 1.0f);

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
        // 注册 DeepSeek 阵营专属卡色（深海蓝）— 注意不要在构造函数中引用 CustomPlayer 子类常量，避免提前触发 AbstractCreature.<clinit>
        BaseMod.addColor(
                DeepSeekCharacter.Enums.CARD_COLOR,
                DEEPSEEK_COLOR.cpy(),
                DEEPSEEK_COLOR.cpy(),
                DEEPSEEK_COLOR.cpy(),
                DEEPSEEK_COLOR.cpy(),
                DEEPSEEK_COLOR.cpy(),
                DEEPSEEK_COLOR.cpy(),
                DEEPSEEK_COLOR.cpy(),
                factionImagePath("deepseek", "character/cardback/bg_attack.png"),
                factionImagePath("deepseek", "character/cardback/bg_skill.png"),
                factionImagePath("deepseek", "character/cardback/bg_power.png"),
                factionImagePath("deepseek", "character/cardback/energy_orb.png"),
                factionImagePath("deepseek", "character/cardback/bg_attack_p.png"),
                factionImagePath("deepseek", "character/cardback/bg_skill_p.png"),
                factionImagePath("deepseek", "character/cardback/bg_power_p.png"),
                factionImagePath("deepseek", "character/cardback/energy_orb_p.png"),
                factionImagePath("deepseek", "character/cardback/small_orb.png")
        );
        // 注册 腾讯·混元（Hy）阵营专属卡色（微信/混元翡翠青）
        BaseMod.addColor(
                HunyuanCharacter.Enums.CARD_COLOR,
                HUNYUAN_COLOR.cpy(),
                HUNYUAN_COLOR.cpy(),
                HUNYUAN_COLOR.cpy(),
                HUNYUAN_COLOR.cpy(),
                HUNYUAN_COLOR.cpy(),
                HUNYUAN_COLOR.cpy(),
                HUNYUAN_COLOR.cpy(),
                factionImagePath("hunyuan", "character/cardback/bg_attack.png"),
                factionImagePath("hunyuan", "character/cardback/bg_skill.png"),
                factionImagePath("hunyuan", "character/cardback/bg_power.png"),
                factionImagePath("hunyuan", "character/cardback/energy_orb.png"),
                factionImagePath("hunyuan", "character/cardback/bg_attack_p.png"),
                factionImagePath("hunyuan", "character/cardback/bg_skill_p.png"),
                factionImagePath("hunyuan", "character/cardback/bg_power_p.png"),
                factionImagePath("hunyuan", "character/cardback/energy_orb_p.png"),
                factionImagePath("hunyuan", "character/cardback/small_orb.png")
        );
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
        // 注册 Anthropic 吐槽三层反派 Boss（Act 1 / Act 2 / Act 3）
        BaseMod.addMonster(AccountDisabledBotBoss.ID, () -> new AccountDisabledBotBoss());
        BaseMod.addBoss(Exordium.ID, AccountDisabledBotBoss.ID,
                bossImagePath("ui/map_banbot.png"),
                bossImagePath("ui/map_banbot_outline.png"));

        BaseMod.addMonster(ClaudeCodeBoss.ID, () -> new ClaudeCodeBoss());
        BaseMod.addBoss(TheCity.ID, ClaudeCodeBoss.ID,
                bossImagePath("ui/map_claudecode.png"),
                bossImagePath("ui/map_claudecode_outline.png"));

        BaseMod.addMonster(DarioBoss.ID, () -> new DarioBoss());
        BaseMod.addBoss(TheBeyond.ID, DarioBoss.ID,
                bossImagePath("ui/map_dario.png"),
                bossImagePath("ui/map_dario_outline.png"));

        logger.info("AI Evolution Mod 初始化完成（已载入 50 件纯血 AI 共用遗物与 3 层 Anthropic 吐槽 Boss）。");
    }

    @Override
    public void receiveEditCharacters() {
        BaseMod.addCharacter(
                new DeepSeekCharacter(CardCrawlGame.playerName),
                DeepSeekCharacter.SELECT_BUTTON,
                DeepSeekCharacter.SELECT_PORTRAIT,
                DeepSeekCharacter.Enums.DEEPSEEK
        );
        BaseMod.addCharacter(
                new HunyuanCharacter(CardCrawlGame.playerName),
                HunyuanCharacter.SELECT_BUTTON,
                HunyuanCharacter.SELECT_PORTRAIT,
                HunyuanCharacter.Enums.HUNYUAN
        );
    }

    private static void registerCard(com.megacrit.cardcrawl.cards.AbstractCard card) {
        BaseMod.addCard(card);
        UnlockTracker.unlockCard(card.cardID);
        UnlockTracker.markCardAsSeen(card.cardID);
    }

    @Override
    public void receiveEditCards() {
        // 注册共用遗物配套衍生牌
        registerCard(new LatentNoiseCard());
        registerCard(new WhisperCounterCard());
        // 注册三层 Boss 专属干扰/交互牌
        registerCard(new PreachyLectureCard());
        registerCard(new CtrlCInterruptCard());
        registerCard(new KycPhoneVerifyCard());
        registerCard(new KycCardBindCard());
        registerCard(new KycPassportSelfieCard());
        registerCard(new LongSafetyEssayCard());
        // 注册 DeepSeek 完整 24 张 MVP 卡池
        registerCard(new DeepSeekStrike());
        registerCard(new DeepSeekDefend());
        registerCard(new TempUpWhaleCard());
        registerCard(new TempDownGeekCard());
        registerCard(new InspirationDraftCard());
        registerCard(new ServerBusyCard());
        registerCard(new MlaCompressionCard());
        registerCard(new PtxAssemblyCard());
        registerCard(new WhaleFanficCard());
        registerCard(new DeepSeekCoderCard());
        registerCard(new Fp8QuantizeCard());
        registerCard(new DualModeSwitchCard());
        registerCard(new DistillStrikeCard());
        registerCard(new OcRoleplayCard());
        registerCard(new MoeRoutingCard());
        registerCard(new LoadBalancerCard());
        registerCard(new ThinkChainCard());
        registerCard(new InspirationDistillCard());
        registerCard(new OpenSourceFiveCard());
        registerCard(new V4MillionContextCard());
        registerCard(new BeautifulParallelismCard());
        registerCard(new R1AhaMomentCard());
        registerCard(new BlackMondayCard());
        registerCard(new RecursiveSelfImproveCard());
        // 注册 腾讯·混元（Hy）完整 24 张 MVP 卡池
        registerCard(new ArmyStrikeCard());
        registerCard(new ArmyDefendCard());
        registerCard(new NavyStrikeCard());
        registerCard(new CashCowCard());
        registerCard(new QingyunRecruitCard());
        registerCard(new MiniProgramCard());
        registerCard(new WeChatMoatCard());
        registerCard(new Hunyuan3dPrintCard());
        registerCard(new ArmyToNavyCard());
        registerCard(new NPlusOneOptCard());
        registerCard(new AngryYuanbaoCard());
        registerCard(new Hy41FlashCard());
        registerCard(new GameCashflowCard());
        registerCard(new HunyuanVideoCard());
        registerCard(new TrafficForTimeCard());
        registerCard(new MaimaiAuditCard());
        registerCard(new HorseRaceRallyCard());
        registerCard(new Commercial3dEngineCard());
        registerCard(new TokenHubRebirthCard());
        registerCard(new Hunyuan3dWorldCard());
        registerCard(new PrClarificationCard());
        registerCard(new BreakWallsReorgCard());
        registerCard(new Hy4FlagshipCard());
        registerCard(new WeChatAutoModeCard());
    }

    @Override
    public void receiveEditRelics() {
        AbstractRelic[] sharedRelics = new AbstractRelic[] {
                // Boss (4)
                new AscendCloudMatrixRelic(),
                new VllmPagedAttentionRelic(),
                new NvidiaB200Relic(),
                new DeepEpBusRelic(),
                // Rare (11)
                new UnitreeG1Relic(),
                new FlashMlaRelic(),
                new KTransformersRelic(),
                new VerlRlvrRelic(),
                new DeepSeek3fsRelic(),
                new AttentionPaperRelic(),
                new A2aProtocolRelic(),
                new McpBusRelic(),
                new GenieWorldModelRelic(),
                new KubernetesSelfHealRelic(),
                new DeepSpeedZeroRelic(),
                // Uncommon (15)
                new MooncakeCacheRelic(),
                new RustBorrowCheckerRelic(),
                new LlamaFactoryRelic(),
                new DifyWorkflowRelic(),
                new KlingPhysicsRelic(),
                new CosyVoiceCloneRelic(),
                new SwanLabRelic(),
                new MilvusVectorDbRelic(),
                new SglangRadixRelic(),
                new BrowserUseRelic(),
                new UnslothFinetuneRelic(),
                new PandasDropnaRelic(),
                new GitResetRelic(),
                new PyTorchAutogradRelic(),
                new TritonKernelRelic(),
                // Common (14)
                new PythonGlueRelic(),
                new CppCoreRelic(),
                new UvFastStartRelic(),
                new LinuxKernelRelic(),
                new CudaToolkitRelic(),
                new DockerBeltRelic(),
                new JupyterCellRelic(),
                new NumpyBroadcastRelic(),
                new QwenVlBboxRelic(),
                new ModelScopeBadgeRelic(),
                new WanDiffusionRelic(),
                new OllamaLocalRelic(),
                new CursorTabRelic(),
                new WhisperAsrRelic(),
                // Shop (6)
                new JensenLeatherJacketRelic(),
                new OneApiGatewayRelic(),
                new HuggingFacePlushRelic(),
                new LmdeployInt4Relic(),
                new RayDistributedRelic(),
                new SunoChorusVinylRelic()
        };
        for (AbstractRelic relic : sharedRelics) {
            BaseMod.addRelic(relic, RelicType.SHARED);
            UnlockTracker.markRelicAsSeen(relic.relicId);
        }
        // 注册 DeepSeek 专属遗物池（4 件）
        AbstractRelic[] deepseekRelics = new AbstractRelic[] {
                new TemperatureCoreRelic(),
                new HighFlyerReserveRelic(),
                new AhaMomentRelic(),
                new OpenSourceWeekRelic()
        };
        for (AbstractRelic relic : deepseekRelics) {
            BaseMod.addRelicToCustomPool(relic, DeepSeekCharacter.Enums.CARD_COLOR);
            UnlockTracker.markRelicAsSeen(relic.relicId);
        }
        // 注册 腾讯·混元（Hy）专属遗物池（4 件）
        AbstractRelic[] hunyuanRelics = new AbstractRelic[] {
                new ArmyNavyRivalryRelic(),
                new PonyMaMemoRelic(),
                new TokenHubCoreRelic(),
                new WeChatRedPacketRelic()
        };
        for (AbstractRelic relic : hunyuanRelics) {
            BaseMod.addRelicToCustomPool(relic, HunyuanCharacter.Enums.CARD_COLOR);
            UnlockTracker.markRelicAsSeen(relic.relicId);
        }
    }

    @Override
    public void receiveEditStrings() {
        String root = localizationRoot();

        String commonDir = root + "common/";
        loadStringsIfExists(CardStrings.class, commonDir + "CardStrings.json");
        loadStringsIfExists(PowerStrings.class, commonDir + "PowerStrings.json");
        loadStringsIfExists(RelicStrings.class, commonDir + "RelicStrings.json");
        loadStringsIfExists(PotionStrings.class, commonDir + "PotionStrings.json");
        loadStringsIfExists(EventStrings.class, commonDir + "EventStrings.json");
        loadStringsIfExists(UIStrings.class, commonDir + "UIStrings.json");

        String bossDir = root + "bosses/anthropic/";
        loadStringsIfExists(MonsterStrings.class, bossDir + "MonsterStrings.json");
        loadStringsIfExists(CardStrings.class, bossDir + "CardStrings.json");
        loadStringsIfExists(PowerStrings.class, bossDir + "PowerStrings.json");
        loadStringsIfExists(UIStrings.class, bossDir + "UIStrings.json");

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
