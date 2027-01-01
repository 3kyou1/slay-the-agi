using AIMod.AIModCode.Cards;
using MegaCrit.Sts2.Core.Commands;
using MegaCrit.Sts2.Core.Entities.Cards;
using MegaCrit.Sts2.Core.Entities.Players;
using MegaCrit.Sts2.Core.Entities.Powers;
using MegaCrit.Sts2.Core.GameActions.Multiplayer;
using MegaCrit.Sts2.Core.Models;
using MegaCrit.Sts2.Core.ValueProps;

namespace AIMod.AIModCode.Powers;

/// <summary>
/// 腾讯·混元核心机制能力：陆海排挤（互相踢出群聊）。
/// - 打出【陆军】牌时，若手里有【海军】牌，随机踢出 1 张海军牌（弃置）；
/// - 打出【海军】牌时，若手里有【陆军】牌，随机踢出 1 张陆军牌（弃置）；
/// - 若拥有【拉通对齐会议】，消耗 1 层免除本次排挤；
/// - 若拥有【姚顺雨：拆墙整编】，不再弃牌，仍触发对方手牌的反击特效并额外获得格挡！
/// </summary>
public class ArmyNavySystemPower : AIModPower
{
    public override PowerType Type => PowerType.Buff;
    public override PowerStackType StackType => PowerStackType.Single;

    public static int OustedCountThisCombat { get; set; }

    public override Task BeforeCombatStart()
    {
        OustedCountThisCombat = 0;
        return Task.CompletedTask;
    }

    public override async Task AfterCardPlayed(PlayerChoiceContext choiceContext, CardPlay cardPlay)
    {
        if (Owner.Player == null || cardPlay.Card.Owner != Owner.Player)
            return;

        if (cardPlay.Card is not AIModCard played || played.Division == HunyuanDivision.Unified)
            return;

        var align = Owner.GetPower<AlignMeetingPower>();
        if (align != null && align.Amount > 0)
        {
            await PowerCmd.Decrement(align);
            return;
        }

        var opposite = played.Division == HunyuanDivision.Army
            ? HunyuanDivision.Navy
            : HunyuanDivision.Army;

        await TriggerOust(choiceContext, Owner.Player, opposite, cardPlay.Card);
    }

    private static readonly string[] ArmyOustsNavyLines =
    [
        "你这股海军味太冲了！",
        "已将对方踢出群聊！",
        "别光发论文了，KPI 呢？",
        "这就用 AI 查一下你论文！",
        "没现金牛养着，拿啥烧卡？",
        "先去业务线轮岗半年再说！"
    ];

    private static readonly string[] NavyOustsArmyLines =
    [
        "无语，你这是陆军思维！",
        "已将对方踢出群聊！",
        "你懂什么叫 AI Native 吗？",
        "还在守老业务？格局打开！",
        "别对齐颗粒度了，先上船！",
        "建议原地活水转岗！"
    ];

    private static readonly string[] BreakWallsLines =
    [
        "拆墙拉通，陆海合一！",
        "老板发话了，一起打仗！",
        "别内耗了，合力干对面！"
    ];

    public static async Task<bool> TriggerOust(
        PlayerChoiceContext choiceContext,
        Player player,
        HunyuanDivision targetDivision,
        CardModel? excludeCard = null)
    {
        var handPile = PileType.Hand.GetPile(player);
        var candidates = handPile.Cards
            .OfType<AIModCard>()
            .Where(c => c != excludeCard && c.Division == targetDivision)
            .ToList();

        if (candidates.Count == 0)
            return false;

        var rng = player.RunState.Rng.CombatCardSelection;
        var chosen = rng.NextItem(candidates)!;
        OustedCountThisCombat += 1;

        var breakWalls = player.Creature.GetPower<BreakWallsPower>();
        if (breakWalls != null && breakWalls.Amount > 0)
        {
            breakWalls.Flash();
            AIModCard.SayBubble(player.Creature, rng.NextItem(BreakWallsLines)!, 2.0);
            await CreatureCmd.GainBlock(player.Creature, breakWalls.Amount, ValueProp.Unpowered, null);
        }
        else
        {
            var pool = targetDivision == HunyuanDivision.Navy ? ArmyOustsNavyLines : NavyOustsArmyLines;
            AIModCard.SayBubble(player.Creature, rng.NextItem(pool)!, 2.2);
            await CardCmd.Discard(choiceContext, chosen);
        }

        await chosen.OnOusted(choiceContext, player);
        return true;
    }
}
