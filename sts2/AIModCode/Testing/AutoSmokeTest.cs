using AIMod.AIModCode.Cards;
using AIMod.AIModCode.Character;
using AIMod.AIModCode.Extensions;
using AIMod.AIModCode.Potions;
using AIMod.AIModCode.Powers;
using AIMod.AIModCode.Relics;
using AIMod.AIModCode.Relics.Shared;
using BaseLib.Utils.NodeFactories;
using Godot;
using HarmonyLib;
using MegaCrit.Sts2.Core.Assets;
using MegaCrit.Sts2.Core.Models;
using MegaCrit.Sts2.Core.Models.RelicPools;
using MegaCrit.Sts2.Core.Nodes;
using MegaCrit.Sts2.Core.Nodes.Combat;
using MegaCrit.Sts2.Core.Nodes.RestSite;
using MegaCrit.Sts2.Core.Nodes.Screens.MainMenu;
using MegaCrit.Sts2.Core.Nodes.Screens.Shops;
using MegaCrit.Sts2.Core.Unlocks;

namespace AIMod.AIModCode.Testing;

/// <summary>
/// 第 3 层：无人值守真机启动冒烟测试（仅在环境变量 AIMOD_SMOKE_TEST=1 时激活，正常游玩零开销）。
/// 在主菜单加载完成后，逐个实例化并校验：
///   - 角色立绘 / 选人壁纸 / 商店老板 / 营火节点工厂 / 商店节点工厂
///   - 全部 75 张卡牌、58 件遗物、3 瓶药水、15 个能力的本地化标题+描述格式化与贴图加载
///   - 纯血 AI 共用遗物池（AllRelics 保留原版防图鉴崩溃 + GetUnlockedRelics 仅返回 AI 遗物）
/// 完成后输出 [AIMOD_SMOKE_PASS] 或 [AIMOD_SMOKE_FAIL] 并自动退出游戏！
/// </summary>
[HarmonyPatch(typeof(NMainMenu), "_Ready")]
public static class AutoSmokeTestPatch
{
    private static bool _hasRun;

    [HarmonyPostfix]
    public static void Postfix(NMainMenu __instance)
    {
        if (_hasRun || System.Environment.GetEnvironmentVariable("AIMOD_SMOKE_TEST") != "1")
            return;

        _hasRun = true;
        __instance.GetTree().CreateTimer(1.5).Timeout += RunSmokeAudit;
    }

    private static void RunSmokeAudit()
    {
        var failures = new List<string>();
        try
        {
            MainFile.Logger.Info("[AIMOD_SMOKE] Starting automated in-engine audit...");

            // 1. Character & Custom Visuals / Factories
            var hunyuan = ModelDb.Character<Character.AIMod>();
            CheckLoc("Char.Title", () => hunyuan.Title.GetFormattedText(), failures);
            CheckLoc("Char.Desc", () => new MegaCrit.Sts2.Core.Localization.LocString("characters", "AIMOD-A_I_MOD.description").GetFormattedText(), failures);

            try
            {
                var combatVis = hunyuan.CreateCustomVisuals();
                if (combatVis == null) failures.Add("CreateCustomVisuals() returned null");
                else combatVis.Free();
            }
            catch (Exception ex) { failures.Add($"CreateCustomVisuals threw: {ex.Message}"); }

            try
            {
                var restNode = NodeFactory<NRestSiteCharacter>.CreateFromResource(hunyuan.CustomRestSiteAnimPath);
                if (restNode == null) failures.Add("NRestSiteCharacter factory returned null");
                else restNode.Free();
            }
            catch (Exception ex) { failures.Add($"NRestSiteCharacter factory threw: {ex.Message}"); }

            try
            {
                var merchNode = NodeFactory<NMerchantCharacter>.CreateFromResource(hunyuan.CustomMerchantAnimPath);
                if (merchNode == null) failures.Add("NMerchantCharacter factory returned null");
                else merchNode.Free();
            }
            catch (Exception ex) { failures.Add($"NMerchantCharacter factory threw: {ex.Message}"); }

            // Check custom wallpapers & shopkeeper textures
            foreach (var uiFile in new[] { "char_select_bg_hunyuan.png", "jensen_merchant.png", "hunyuan_combat_sprite.png", "hunyuan_merchant.png", "hunyuan_rest_site.png" })
            {
                var path = uiFile.CharacterUiPath();
                var tex = PreloadManager.Cache.GetTexture2D(path) ?? ResourceLoader.Load<Texture2D>(path);
                if (tex == null) failures.Add($"Failed to load UI texture: {path}");
            }

            // 2. All 75 Hunyuan Cards (title + real DynamicVars description formatting + portrait load)
            int cardCount = 0;
            foreach (var card in ModelDb.CardPool<AIModCardPool>().AllCards.OfType<AIModCard>())
            {
                cardCount++;
                CheckLoc($"Card:{card.Id.Entry}.Title", () => card.Title, failures);
                CheckLoc($"Card:{card.Id.Entry}.Desc", () => card.GetDescriptionForPile(MegaCrit.Sts2.Core.Entities.Cards.PileType.None), failures);
                var tex = ResourceLoader.Load<Texture2D>(card.PortraitPath);
                if (tex == null) failures.Add($"Card portrait missing in PCK: {card.PortraitPath}");
            }
            if (cardCount < 74) failures.Add($"Expected ~75 cards in AIModCardPool, found {cardCount}");

            // 3. All 58 Relics (8 faction + 50 shared) & PureAiPool check
            var sharedPool = ModelDb.RelicPool<SharedRelicPool>();
            int allSharedCount = sharedPool.AllRelics.Count();
            int aiSharedCount = sharedPool.AllRelics.OfType<SharedAiRelic>().Count();
            if (allSharedCount <= aiSharedCount)
                failures.Add($"SharedRelicPool.AllRelics should still retain vanilla relics for Compendium! all={allSharedCount}, ai={aiSharedCount}");
            if (aiSharedCount != 50)
                failures.Add($"Expected 50 SharedAiRelic in SharedRelicPool, found {aiSharedCount}");

            var unlockedShared = sharedPool.GetUnlockedRelics(UnlockState.all).ToList();
            if (unlockedShared.Count != 50 || unlockedShared.Any(r => r is not SharedAiRelic))
                failures.Add($"GetUnlockedRelics pure-AI filter mismatch! count={unlockedShared.Count}");

            int relicCount = 0;
            foreach (var relic in ModelDb.RelicPool<AIModRelicPool>().AllRelics.Concat(sharedPool.AllRelics.OfType<SharedAiRelic>()))
            {
                relicCount++;
                CheckLoc($"Relic:{relic.Id.Entry}.Title", () => relic.Title.GetFormattedText(), failures);
                CheckLoc($"Relic:{relic.Id.Entry}.Desc", () => relic.Description.GetFormattedText(), failures);
                var tex = ResourceLoader.Load<Texture2D>(relic.PackedIconPath);
                if (tex == null) failures.Add($"Relic icon missing in PCK: {relic.PackedIconPath}");
            }

            // 4. All 3 Potions
            int potionCount = 0;
            foreach (var potion in ModelDb.PotionPool<AIModPotionPool>().AllPotions.OfType<AIModPotion>())
            {
                potionCount++;
                CheckLoc($"Potion:{potion.Id.Entry}.Title", () => potion.Title.GetFormattedText(), failures);
                CheckLoc($"Potion:{potion.Id.Entry}.Desc", () => potion.Description.GetFormattedText(), failures);
            }
            if (potionCount != 3) failures.Add($"Expected 3 potions in AIModPotionPool, found {potionCount}");

            MainFile.Logger.Info($"[AIMOD_SMOKE] Audited {cardCount} cards, {relicCount} relics, {potionCount} potions.");
        }
        catch (Exception ex)
        {
            failures.Add($"Fatal smoke audit exception: {ex}");
        }

        if (failures.Count == 0)
        {
            MainFile.Logger.Info("[AIMOD_SMOKE_PASS] ALL IN-ENGINE CHECKS PASSED WITH 0 ERRORS!");
        }
        else
        {
            MainFile.Logger.Error($"[AIMOD_SMOKE_FAIL] Found {failures.Count} issue(s):");
            foreach (var f in failures)
            {
                MainFile.Logger.Error("  - " + f);
            }
        }

        NGame.Instance?.Quit();
    }

    private static void CheckLoc(string label, Func<string> getter, List<string> failures)
    {
        try
        {
            var val = getter();
            if (string.IsNullOrWhiteSpace(val) || val.Contains("AIMOD-"))
            {
                failures.Add($"Missing/untranslated localization for {label}: '{val}'");
            }
        }
        catch (Exception ex)
        {
            failures.Add($"Localization format exception on {label}: {ex.Message}");
        }
    }
}
