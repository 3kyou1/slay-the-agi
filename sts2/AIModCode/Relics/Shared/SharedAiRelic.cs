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
/// 纯血 AI 遗物池补丁：仅在局内抓取解锁遗物池（GetUnlockedRelics）时屏蔽原版通用遗物，
/// 保持 AllRelics 完整不破坏百科全书「遗物收集」和先古事件的 Pool 反查！
/// </summary>
[HarmonyPatch(typeof(RelicPoolModel), nameof(RelicPoolModel.GetUnlockedRelics))]
public static class PureAiSharedRelicPoolPatch
{
    [HarmonyPostfix]
    public static void Postfix(RelicPoolModel __instance, ref IEnumerable<RelicModel> __result)
    {
        if (__instance is not SharedRelicPool)
            return;

        var aiOnly = __result.Where(r => r is SharedAiRelic).ToList();
        if (aiOnly.Count > 0)
        {
            __result = aiOnly;
        }
    }
}
