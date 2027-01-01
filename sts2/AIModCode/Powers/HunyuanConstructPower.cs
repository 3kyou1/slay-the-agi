using MegaCrit.Sts2.Core.Combat;
using MegaCrit.Sts2.Core.Commands;
using MegaCrit.Sts2.Core.Entities.Creatures;
using MegaCrit.Sts2.Core.Entities.Powers;
using MegaCrit.Sts2.Core.GameActions.Multiplayer;
using MegaCrit.Sts2.Core.ValueProps;

namespace AIMod.AIModCode.Powers;

/// <summary>
/// 混元造物（Hunyuan3D 开源造物）：
/// 每回合结束时，每层自动对随机敌人造成 3 点伤害并提供 2 点格挡。
/// </summary>
public class HunyuanConstructPower : AIModPower
{
    public override PowerType Type => PowerType.Buff;
    public override PowerStackType StackType => PowerStackType.Counter;

    public override async Task BeforeSideTurnEnd(
        PlayerChoiceContext choiceContext,
        CombatSide side,
        IEnumerable<Creature> creatures)
    {
        if (side != Owner.Side || Amount <= 0)
            return;

        Flash();
        await CreatureCmd.GainBlock(Owner, Amount * 2, ValueProp.Unpowered, null);
        var enemies = Owner.CombatState?.HittableEnemies;
        if (enemies != null && enemies.Count > 0 && Owner.Player != null)
        {
            var target = Owner.Player.RunState.Rng.CombatTargets.NextItem(enemies);
            if (target != null)
            {
                await CreatureCmd.Damage(choiceContext, target, Amount * 3, ValueProp.Unpowered, Owner);
            }
        }
    }
}
