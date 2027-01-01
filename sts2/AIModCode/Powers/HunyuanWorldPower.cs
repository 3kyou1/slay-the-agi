using MegaCrit.Sts2.Core.Combat;
using MegaCrit.Sts2.Core.Commands;
using MegaCrit.Sts2.Core.Entities.Creatures;
using MegaCrit.Sts2.Core.Entities.Powers;
using MegaCrit.Sts2.Core.GameActions.Multiplayer;

namespace AIMod.AIModCode.Powers;

/// <summary>
/// 混元 3D 世界（HY-World 2.0）：每回合开始自动生成 Amount 层【混元造物】。
/// </summary>
public class HunyuanWorldPower : AIModPower
{
    public override PowerType Type => PowerType.Buff;
    public override PowerStackType StackType => PowerStackType.Counter;

    public override async Task BeforeSideTurnStart(
        PlayerChoiceContext choiceContext,
        CombatSide side,
        IReadOnlyList<Creature> creatures,
        ICombatState combatState)
    {
        if (side != Owner.Side || Amount <= 0)
            return;

        Flash();
        await PowerCmd.Apply<HunyuanConstructPower>(choiceContext, Owner, Amount, Owner, null);
    }
}
