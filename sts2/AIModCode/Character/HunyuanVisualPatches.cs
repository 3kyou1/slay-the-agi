using AIMod.AIModCode.Extensions;
using Godot;
using HarmonyLib;
using MegaCrit.Sts2.Core.Assets;
using MegaCrit.Sts2.Core.Models;
using MegaCrit.Sts2.Core.Nodes.Screens.CharacterSelect;

namespace AIMod.AIModCode.Character;

/// <summary>
/// 纯 C# 替换选人界面背景为「混元徽章 + 陆海对打壁纸」，无需 .tscn 即可被 PckPacker 一键打包！
/// </summary>
[HarmonyPatch(typeof(NCharacterSelectScreen), nameof(NCharacterSelectScreen.SelectCharacter))]
public static class HunyuanSelectBgPatch
{
    private const string BgNodeName = "HunyuanCustomSelectBg";

    [HarmonyPostfix]
    public static void Postfix(NCharacterSelectScreen __instance, CharacterModel characterModel)
    {
        bool isHunyuan = characterModel is AIMod;

        // 定位选人界面的背景容器节点（BGContainer / BackgroundContainer）
        Node bgParent = __instance;
        foreach (var child in __instance.GetChildren())
        {
            var n = child.Name.ToString();
            if (n.Contains("Bg", StringComparison.OrdinalIgnoreCase) || n.Contains("Background", StringComparison.OrdinalIgnoreCase))
            {
                bgParent = child;
                break;
            }
        }

        // 选中混元时隐藏原版战士背景节点；切回其他角色时恢复显示
        if (bgParent != __instance)
        {
            foreach (var child in bgParent.GetChildren())
            {
                if (child.Name != BgNodeName && child is CanvasItem ci)
                {
                    ci.Visible = !isHunyuan;
                }
            }
        }

        var existing = bgParent.GetNodeOrNull<TextureRect>(BgNodeName);
        if (!isHunyuan)
        {
            if (existing != null) existing.Visible = false;
            return;
        }

        if (existing == null)
        {
            var texPath = "char_select_bg_hunyuan.png".CharacterUiPath();
            var tex = PreloadManager.Cache.GetTexture2D(texPath) ?? ResourceLoader.Load<Texture2D>(texPath);
            if (tex == null) return;

            existing = new TextureRect
            {
                Name = BgNodeName,
                Texture = tex,
                ExpandMode = TextureRect.ExpandModeEnum.IgnoreSize,
                StretchMode = TextureRect.StretchModeEnum.KeepAspectCovered,
                MouseFilter = Control.MouseFilterEnum.Ignore,
                CustomMinimumSize = new Vector2(1920, 1080),
                Size = new Vector2(1920, 1080)
            };
            existing.SetAnchorsAndOffsetsPreset(Control.LayoutPreset.FullRect);
            bgParent.AddChild(existing);
            if (bgParent == __instance)
            {
                bgParent.MoveChild(existing, 0);
            }
            else
            {
                bgParent.MoveChild(existing, bgParent.GetChildCount() - 1);
            }
        }
        existing.Visible = true;
    }
}
