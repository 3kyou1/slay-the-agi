using MegaCrit.Sts2.Core.Entities.Powers;

namespace AIMod.AIModCode.Powers;

/// <summary>
/// 姚顺雨：拆墙整编（基础模型部）：
/// 陆海排挤不再弃置手牌，依然触发反击特效，且每次触发额外获得 Amount 点格挡。
/// </summary>
public class BreakWallsPower : AIModPower
{
    public override PowerType Type => PowerType.Buff;
    public override PowerStackType StackType => PowerStackType.Counter;
}
