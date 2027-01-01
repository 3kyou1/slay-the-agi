using AIMod.AIModCode.Cards;
using AIMod.AIModCode.Relics;
using MegaCrit.Sts2.Core.Combat;
using MegaCrit.Sts2.Core.Commands;
using MegaCrit.Sts2.Core.Entities.Cards;
using MegaCrit.Sts2.Core.Entities.Creatures;
using MegaCrit.Sts2.Core.Entities.Players;
using MegaCrit.Sts2.Core.Entities.Powers;
using MegaCrit.Sts2.Core.GameActions.Multiplayer;
using MegaCrit.Sts2.Core.Models;
using MegaCrit.Sts2.Core.ValueProps;

namespace AIMod.AIModCode.Powers;

/// <summary>
/// 腾讯·混元核心机制能力：陆海排挤（互相踢出群聊）。
/// 支持分方向随机互喷台词、本回合排挤追踪、架构拉通免排挤、马化腾拆墙整编、腾讯总部工牌与企鹅中枢联动。
/// </summary>
public class ArmyNavySystemPower : AIModPower
{
    public override PowerType Type => PowerType.Buff;
    public override PowerStackType StackType => PowerStackType.Single;

    public static int OustedCountThisCombat { get; set; }
    public static int OustedCountThisTurn { get; set; }
    public static bool PlayedArmyThisTurn { get; set; }
    public static bool PlayedNavyThisTurn { get; set; }
    public static bool TempNoDiscardThisTurn { get; set; }
    public static bool FirstOustSavedThisCombat { get; set; }

    private static readonly string[] ArmyOustsNavyLines =
    [
        "又在画大模型大饼？",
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

    public override Task BeforeCombatStart()
    {
        OustedCountThisCombat = 0;
        OustedCountThisTurn = 0;
        PlayedArmyThisTurn = false;
        PlayedNavyThisTurn = false;
        TempNoDiscardThisTurn = false;
        FirstOustSavedThisCombat = false;
        return Task.CompletedTask;
    }

    public override Task BeforeSideTurnStart(
        PlayerChoiceContext choiceContext,
        CombatSide side,
        IReadOnlyList<Creature> creatures,
        ICombatState combatState)
    {
        if (side == Owner.Side)
        {
            OustedCountThisTurn = 0;
            PlayedArmyThisTurn = false;
            PlayedNavyThisTurn = false;
            TempNoDiscardThisTurn = false;
        }
        return Task.CompletedTask;
    }

    public override async Task AfterCardPlayed(PlayerChoiceContext choiceContext, CardPlay cardPlay)
    {
        if (Owner.Player == null || cardPlay.Card.Owner != Owner.Player)
            return;

        if (cardPlay.Card is not AIModCard played)
            return;

        if (played.Division == HunyuanDivision.Army) PlayedArmyThisTurn = true;
        if (played.Division == HunyuanDivision.Navy) PlayedNavyThisTurn = true;

        if (played.Division == HunyuanDivision.Unified)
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

    public static async Task<bool> TriggerOust(
        PlayerChoiceContext choiceContext,
        Player player,
        HunyuanDivision targetDivision,
        CardModel? excludeCard = null,
        AIModCard? specificCard = null)
    {
        AIModCard? chosen = specificCard;
        if (chosen == null)
        {
            var handPile = PileType.Hand.GetPile(player);
            var candidates = handPile.Cards
                .OfType<AIModCard>()
                .Where(c => c != excludeCard && c.Division == targetDivision)
                .ToList();

            if (candidates.Count == 0)
                return false;

            chosen = player.RunState.Rng.CombatCardSelection.NextItem(candidates)!;
        }

        var rng = player.RunState.Rng.CombatCardSelection;
        OustedCountThisCombat += 1;
        OustedCountThisTurn += 1;

        // 企鹅全生态中枢 Boss 遗物代价：每次排挤损失 2 点格挡（无盾不扣血）
        if (player.Relics.OfType<PenguinEcosystemHubRelic>().Any() && player.Creature.Block > 0)
        {
            await CreatureCmd.LoseBlock(choiceContext, player.Creature, Math.Min(2, player.Creature.Block), player.Creature);
        }

        // 腾讯总部工牌：每场战斗首次排挤不弃牌且本回合 -1 费
        var badge = player.Relics.OfType<TencentBadgeRelic>().FirstOrDefault();
        if (badge != null && !FirstOustSavedThisCombat)
        {
            FirstOustSavedThisCombat = true;
            badge.Flash();
            chosen.EnergyCost.AddThisTurn(-1);
            AIModCard.SayBubble(player.Creature, "刷总部工牌，免踢并减费！", 2.0);
            await chosen.OnOusted(choiceContext, player);
            return true;
        }

        var breakWalls = player.Creature.GetPower<BreakWallsPower>();
        if ((breakWalls != null && breakWalls.Amount > 0) || TempNoDiscardThisTurn)
        {
            breakWalls?.Flash();
            AIModCard.SayBubble(player.Creature, rng.NextItem(BreakWallsLines)!, 2.0);
            if (breakWalls != null && breakWalls.Amount > 0)
            {
                await CreatureCmd.GainBlock(player.Creature, breakWalls.Amount, ValueProp.Unpowered, null);
            }
        }
        else
        {
            var pool = chosen.Division == HunyuanDivision.Navy ? ArmyOustsNavyLines : NavyOustsArmyLines;
            AIModCard.SayBubble(player.Creature, rng.NextItem(pool)!, 2.2);
            await CardCmd.Discard(choiceContext, chosen);
        }

        await chosen.OnOusted(choiceContext, player);
        return true;
    }
}
