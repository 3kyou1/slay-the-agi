using BaseLib.Abstracts;
using BaseLib.Extensions;
using BaseLib.Utils;
using AIMod.AIModCode.Character;
using AIMod.AIModCode.Extensions;
using MegaCrit.Sts2.Core.Entities.Cards;
using MegaCrit.Sts2.Core.Entities.Players;
using MegaCrit.Sts2.Core.GameActions.Multiplayer;

namespace AIMod.AIModCode.Cards;

public enum HunyuanDivision
{
    Army,
    Navy,
    Unified
}

/// <summary>
/// 腾讯·混元（Hy）统一卡牌基类（STS2 BaseLib 版）。
/// - 支持陆军（Army）/ 海军（Navy）/ 统合（Unified）兵种标签；
/// - 支持「被踢出群聊时（OnOusted）」反击钩子（全卡池仅 4 张破局反击牌覆写，其余 20 张被排挤均为真实负面弃置）。
/// </summary>
[Pool(typeof(AIModCardPool))]
public abstract class AIModCard(
    int cost,
    CardType type,
    CardRarity rarity,
    TargetType target,
    HunyuanDivision division = HunyuanDivision.Unified
) : CustomCardModel(cost, type, rarity, target)
{
    public HunyuanDivision Division { get; } = division;

    protected override string PortraitPngPath => $"{Id.Entry.RemovePrefix().ToLowerInvariant()}.png".BigCardImagePath();
    public override string PortraitPath => $"{Id.Entry.RemovePrefix().ToLowerInvariant()}.png".CardImagePath();
    public override string BetaPortraitPath => $"beta/{Id.Entry.RemovePrefix().ToLowerInvariant()}.png".CardImagePath();

    /// <summary>
    /// 当本牌被另一兵种「踢出群聊（排挤）」时触发；默认无收益（纯负面内耗）。
    /// </summary>
    public virtual Task OnOusted(PlayerChoiceContext choiceContext, Player owner) => Task.CompletedTask;
}
