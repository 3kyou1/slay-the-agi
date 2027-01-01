using BaseLib.Abstracts;
using BaseLib.Extensions;
using BaseLib.Utils;
using AIMod.AIModCode.Extensions;
using HarmonyLib;
using MegaCrit.Sts2.Core.Models;
using MegaCrit.Sts2.Core.Models.RelicPools;

namespace AIMod.AIModCode.Relics.Shared;

/// <summary>
/// 50 件纯血 AI 共用遗物统一基类（自动注册进 STS2 SharedRelicPool）。
/// </summary>
[Pool(typeof(SharedRelicPool))]
public abstract class SharedAiRelic : CustomRelicModel
{
    public override string PackedIconPath => $"{Id.Entry.RemovePrefix().ToLowerInvariant()}.png".RelicImagePath();
    protected override string PackedIconOutlinePath => $"{Id.Entry.RemovePrefix().ToLowerInvariant()}_outline.png".RelicImagePath();
    protected override string BigIconPath => $"{Id.Entry.RemovePrefix().ToLowerInvariant()}.png".BigRelicImagePath();
}

/// <summary>
/// 纯血 AI 遗物池补丁：直接拦截 SharedRelicPool.GetUnlockedRelics，
/// 局内 100% 纯血只掉落本 Mod 的 50 件 AI 共用遗物，同时保持 AllRelics 完整不破坏「遗物收集」！
/// </summary>
[HarmonyPatch(typeof(SharedRelicPool), nameof(SharedRelicPool.GetUnlockedRelics))]
public static class PureAiSharedRelicPoolPatch
{
    [HarmonyPostfix]
    public static void Postfix(ref IEnumerable<RelicModel> __result)
    {
        var aiOnly = __result.Where(r => r is SharedAiRelic).ToList();
        if (aiOnly.Count > 0)
        {
            __result = aiOnly;
        }
    }
}
