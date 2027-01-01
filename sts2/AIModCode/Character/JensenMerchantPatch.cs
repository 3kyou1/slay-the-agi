using AIMod.AIModCode.Extensions;
using Godot;
using HarmonyLib;
using MegaCrit.Sts2.Core.Assets;
using MegaCrit.Sts2.Core.Helpers;
using MegaCrit.Sts2.Core.Nodes.Rooms;
using MegaCrit.Sts2.Core.Nodes.Vfx;
using MegaCrit.Sts2.Core.Nodes.Vfx.Utilities;

namespace AIMod.AIModCode.Character;

/// <summary>
/// 老黄（黄仁勋）GPU 黑市商店老板替换补丁：
/// 进入商店房间时，将原版蓝衣商人替换为老黄黑皮衣立绘，并弹出 GPU 溢价经典吐槽气泡！
/// </summary>
[HarmonyPatch(typeof(NMerchantRoom), "_Ready")]
public static class JensenMerchantPatch
{
    private static readonly string[] JensenLines =
    [
        "The more you buy, the more you save!",
        "B200 现货仅剩一张，加价 40%！",
        "摸一下我的黑皮衣，抽卡暴击翻倍！",
        "算力不够？刷卡升级你的显卡吧！",
        "没有 CUDA 护城河，你怎么爬塔？"
    ];

    private static readonly Random Rng = new();

    [HarmonyPostfix]
    public static void Postfix(NMerchantRoom __instance)
    {
        var texPath = "jensen_merchant.png".CharacterUiPath();
        var tex = PreloadManager.Cache.GetTexture2D(texPath) ?? ResourceLoader.Load<Texture2D>(texPath);
        if (tex == null) return;

        // 定位商店里的商人按钮节点（NMerchantButton）
        NMerchantButton? merchantBtn = FindMerchantButton(__instance);
        if (merchantBtn != null)
        {
            // 隐藏原版蓝衣商人的 Spine/Sprite 子节点
            foreach (var child in merchantBtn.GetChildren())
            {
                if (child is CanvasItem ci && child.Name != "JensenSprite")
                {
                    ci.Visible = false;
                }
            }

            if (merchantBtn.GetNodeOrNull<Sprite2D>("JensenSprite") == null)
            {
                var jensen = new Sprite2D
                {
                    Name = "JensenSprite",
                    Texture = tex,
                    Position = new Vector2(0, -160),
                    Scale = new Vector2(0.85f, 0.85f)
                };
                merchantBtn.AddChild(jensen);
            }

            // 弹出老黄经典台词气泡
            var line = JensenLines[Rng.Next(JensenLines.Length)];
            var bubblePos = merchantBtn.GlobalPosition + new Vector2(-120, -320);
            var bubble = NSpeechBubbleVfx.Create(line, DialogueSide.Right, bubblePos, 3.2, VfxColor.Gold);
            if (bubble != null)
            {
                __instance.AddChildSafely(bubble);
            }
        }
    }

    private static NMerchantButton? FindMerchantButton(Node root)
    {
        foreach (var child in root.GetChildren())
        {
            if (child is NMerchantButton btn) return btn;
            var found = FindMerchantButton(child);
            if (found != null) return found;
        }
        return null;
    }
}
