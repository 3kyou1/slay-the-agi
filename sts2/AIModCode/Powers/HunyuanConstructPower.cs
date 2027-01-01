using MegaCrit.Sts2.Core.Combat;
using MegaCrit.Sts2.Core.Commands;
using MegaCrit.Sts2.Core.Entities.Creatures;
using MegaCrit.Sts2.Core.Entities.Powers;
using MegaCrit.Sts2.Core.GameActions.Multiplayer;
using MegaCrit.Sts2.Core.ValueProps;

namespace AIMod.AIModCode.Powers;

/// <summary>
/// 自动代打（AI Agent）：
/// 每回合结束时，每层自动对随机敌人造成 3 点伤害（受【算力超频加速】加成）并提供 2 点格挡。
/// </summary>
public class HunyuanConstructPower : AIModPower
{
    public override PowerType Type => PowerType.Buff;
    public override PowerStackType StackType => PowerStackType.Counter;

    public static async Task TriggerOnce(PlayerChoiceContext choiceContext, Creature owner)
    {
        var power = owner.GetPower<HunyuanConstructPower>();
        if (power == null || power.Amount <= 0)
            return;

        power.Flash();
        int bonusPerStack = owner.GetPower<OverclockPower>()?.Amount ?? 0;
        int dmg = power.Amount * (3 + bonusPerStack);
        int blk = power.Amount * 2;

        await CreatureCmd.GainBlock(owner, blk, ValueProp.Unpowered, null);
        var enemies = owner.CombatState?.HittableEnemies;
        if (enemies != null && enemies.Count > 0 && owner.Player != null)
        {
            var target = owner.Player.RunState.Rng.CombatTargets.NextItem(enemies);
            if (target != null)
            {
                await CreatureCmd.Damage(choiceContext, target, dmg, ValueProp.Unpowered, owner);
            }
        }
    }

    public override async Task BeforeSideTurnEnd(
        PlayerChoiceContext choiceContext,
        CombatSide side,
        IEnumerable<Creature> creatures)
    {
        if (side != Owner.Side || Amount <= 0)
            return;

        int times = 1 + (Owner.GetPower<SuperEcosystemPower>()?.Amount ?? 0);
        for (int i = 0; i < times; i++)
        {
            await TriggerOnce(choiceContext, Owner);
        }
    }
}
