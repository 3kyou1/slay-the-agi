using AIMod.AIModCode.Extensions;
using Godot;
using HarmonyLib;
using MegaCrit.Sts2.Core.Assets;
using MegaCrit.Sts2.Core.Helpers;
using MegaCrit.Sts2.Core.Nodes.Combat;
using MegaCrit.Sts2.Core.Nodes.Rooms;
using MegaCrit.Sts2.Core.Nodes.Screens.Shops;
using MegaCrit.Sts2.Core.Nodes.Vfx;
using MegaCrit.Sts2.Core.Nodes.Vfx.Utilities;

namespace AIMod.AIModCode.Character;

/// <summary>
/// 商店房间视觉补丁（挂载 NMerchantRoom.AfterRoomIsLoaded）：
/// 1. 彻底隐藏原版蓝衣商人的 Spine 骨骼，换上穿黑皮衣的老黄（黄仁勋）立绘并冒 GPU 溢价气泡；
/// 2. 确保玩家侧（混元角色）在商店里的混元徽章清晰居中可见！
/// </summary>
[HarmonyPatch(typeof(NMerchantRoom), "AfterRoomIsLoaded")]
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
        ReplaceShopkeeperWithJensen(__instance);
        EnsureHunyuanPlayerVisibleInShop(__instance);
    }

    private static void ReplaceShopkeeperWithJensen(NMerchantRoom room)
    {
        var merchantBtn = room.MerchantButton;
        if (merchantBtn == null) return;

        var texPath = "jensen_merchant.png".CharacterUiPath();
        var tex = PreloadManager.Cache.GetTexture2D(texPath) ?? ResourceLoader.Load<Texture2D>(texPath);
        if (tex == null) return;

        // 递归隐藏原版蓝衣商人的所有视觉节点（保留选择高亮框 NSelectionReticle 与老黄节点）
        HideVanillaMerchantVisuals(merchantBtn);

        var jensen = merchantBtn.GetNodeOrNull<Sprite2D>("JensenSprite");
        if (jensen == null)
        {
            var center = merchantBtn.Size.LengthSquared() > 1f
                ? merchantBtn.Size * 0.5f
                : new Vector2(0, -160);

            jensen = new Sprite2D
            {
                Name = "JensenSprite",
                Texture = tex,
                Position = center,
                Scale = new Vector2(0.85f, 0.85f),
                ZIndex = 2
            };
            merchantBtn.AddChild(jensen);
        }
        jensen.Visible = true;

        // 弹出老黄 GPU 黑市经典吐槽气泡
        var line = JensenLines[Rng.Next(JensenLines.Length)];
        var bubblePos = merchantBtn.GlobalPosition + new Vector2(0, -140);
        var bubble = NSpeechBubbleVfx.Create(line, DialogueSide.Right, bubblePos, 3.5, VfxColor.Gold);
        if (bubble != null)
        {
            room.AddChildSafely(bubble);
        }
    }

    private static void HideVanillaMerchantVisuals(Node node)
    {
        foreach (var child in node.GetChildren())
        {
            var name = child.Name.ToString();
            if (name == "JensenSprite" || child is NSelectionReticle)
                continue;

            if (child is Node2D n2d)
            {
                n2d.Visible = false;
            }
            else if (child is TextureRect tr)
            {
                tr.Visible = false;
            }
            else
            {
                HideVanillaMerchantVisuals(child);
            }
        }
    }

    private static void EnsureHunyuanPlayerVisibleInShop(NMerchantRoom room)
    {
        var hyTexPath = "hunyuan_merchant.png".CharacterUiPath();
        var hyTex = PreloadManager.Cache.GetTexture2D(hyTexPath) ?? ResourceLoader.Load<Texture2D>(hyTexPath);
        if (hyTex == null) return;

        // 确保每个混元 NMerchantCharacter 内的混元立绘可见且比例/位置正常
        bool foundAnyVisual = false;
        if (room.PlayerVisuals != null)
        {
            foreach (var pv in room.PlayerVisuals)
            {
                if (pv == null) continue;
                foundAnyVisual = true;
                var vis = pv.GetNodeOrNull<Sprite2D>("Visuals");
                if (vis != null)
                {
                    vis.Texture = hyTex;
                    vis.Visible = true;
                    vis.Scale = new Vector2(0.85f, 0.85f);
                    vis.Position = new Vector2(0, -160);
                    vis.ZIndex = 2;
                }
                else if (pv.GetNodeOrNull<Sprite2D>("HunyuanShopPlayer") == null)
                {
                    pv.AddChild(new Sprite2D
                    {
                        Name = "HunyuanShopPlayer",
                        Texture = hyTex,
                        Position = new Vector2(0, -160),
                        Scale = new Vector2(0.85f, 0.85f),
                        ZIndex = 2
                    });
                }
            }
        }

        // 若 _characterContainer 里没有有效玩家立绘，兜底在左侧站位补上混元立绘
        var charContainer = AccessTools.Field(typeof(NMerchantRoom), "_characterContainer")?.GetValue(room) as Control;
        if (!foundAnyVisual && charContainer != null && charContainer.GetNodeOrNull<Sprite2D>("HunyuanShopFallback") == null)
        {
            charContainer.AddChild(new Sprite2D
            {
                Name = "HunyuanShopFallback",
                Texture = hyTex,
                Position = new Vector2(180, -160),
                Scale = new Vector2(0.85f, 0.85f),
                ZIndex = 2
            });
        }
    }
}
