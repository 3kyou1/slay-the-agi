using MegaCrit.Sts2.Core.Entities.Powers;

namespace AIMod.AIModCode.Powers;

/// <summary>
/// 拉通对齐会议：接下来 Amount 次打牌不会触发陆海排挤。
/// </summary>
public class AlignMeetingPower : AIModPower
{
    public override PowerType Type => PowerType.Buff;
    public override PowerStackType StackType => PowerStackType.Counter;
}
