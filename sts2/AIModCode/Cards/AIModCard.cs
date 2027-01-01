using BaseLib.Abstracts;
using BaseLib.Extensions;
using BaseLib.Utils;
using AIMod.AIModCode.Character;
using AIMod.AIModCode.Extensions;
using MegaCrit.Sts2.Core.Entities.Cards;
using MegaCrit.Sts2.Core.Entities.Creatures;
using MegaCrit.Sts2.Core.Entities.Players;
using MegaCrit.Sts2.Core.GameActions.Multiplayer;
using MegaCrit.Sts2.Core.Helpers;
using MegaCrit.Sts2.Core.Nodes.Rooms;
using MegaCrit.Sts2.Core.Nodes.Vfx;

namespace AIMod.AIModCode.Cards;

public enum HunyuanDivision
{
    Army,
    Navy,
    Unified
}

/// <summary>
/// 腾讯·混元（Hy）统一卡牌基类（STS2 BaseLib 版）。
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

    public virtual Task OnOusted(PlayerChoiceContext choiceContext, Player owner) => Task.CompletedTask;

    /// <summary>
    /// 在战斗中于角色头顶弹出简短梗吐槽气泡，不污染卡牌描述区。
    /// </summary>
    public static void SayBubble(Creature? speaker, string text, double duration = 2.0)
    {
        if (speaker == null) return;
        var vfx = NSpeechBubbleVfx.Create(text, speaker, duration, VfxColor.White);
        if (vfx != null)
        {
            NCombatRoom.Instance?.CombatVfxContainer.AddChildSafely(vfx);
        }
    }
}
