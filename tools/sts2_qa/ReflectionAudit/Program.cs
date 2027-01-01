using System.Reflection;
using System.Text.RegularExpressions;
using HarmonyLib;

string repoRoot = Path.GetFullPath(Path.Combine(AppContext.BaseDirectory, "../../../../../.."));
string aimodDll = Path.Combine(repoRoot, "sts2/.godot/mono/temp/bin/Debug/AIMod.dll");
string sts2Dir = Path.Combine(
    Environment.GetFolderPath(Environment.SpecialFolder.UserProfile),
    "Library/Application Support/Steam/steamapps/common/Slay the Spire 2/SlayTheSpire2.app/Contents/Resources/data_sts2_macos_arm64");
string baselibDir = Path.Combine(
    Environment.GetFolderPath(Environment.SpecialFolder.UserProfile),
    "Library/Application Support/Steam/steamapps/common/Slay the Spire 2/SlayTheSpire2.app/Contents/MacOS/mods/BaseLib");

AppDomain.CurrentDomain.AssemblyResolve += (_, args) =>
{
    var name = new AssemblyName(args.Name).Name + ".dll";
    foreach (var dir in new[] { sts2Dir, baselibDir, Path.GetDirectoryName(aimodDll)! })
    {
        var p = Path.Combine(dir, name);
        if (File.Exists(p)) return Assembly.LoadFrom(p);
    }
    return null;
};

var errors = new List<string>();
var asm = Assembly.LoadFrom(aimodDll);
Console.WriteLine($"[Layer 2] Loaded {asm.GetName().Name} ({asm.GetTypes().Length} types) against live sts2.dll & BaseLib.dll");

// 1. Verify EVERY [HarmonyPatch] in AIMod.dll resolves to a real target type + real method!
int patchCount = 0;
foreach (var type in asm.GetTypes())
{
    var attrs = type.GetCustomAttributes<HarmonyPatch>().ToList();
    if (attrs.Count == 0) continue;

    patchCount++;
    Type? targetType = attrs.Select(a => a.info.declaringType).FirstOrDefault(t => t != null);
    string? methodName = attrs.Select(a => a.info.methodName).FirstOrDefault(m => !string.IsNullOrEmpty(m));
    MethodType? methodType = attrs.Select(a => a.info.methodType).FirstOrDefault(mt => mt.HasValue);

    if (targetType == null)
    {
        errors.Add($"[Harmony] {type.Name}: target declaringType is null!");
        continue;
    }

    MemberInfo? resolved = null;
    if (methodType == MethodType.Getter && methodName != null)
    {
        resolved = AccessTools.PropertyGetter(targetType, methodName);
    }
    else if (methodType == MethodType.Setter && methodName != null)
    {
        resolved = AccessTools.PropertySetter(targetType, methodName);
    }
    else if (methodName != null)
    {
        resolved = AccessTools.Method(targetType, methodName);
    }

    if (resolved == null)
    {
        errors.Add($"[Harmony] {type.Name}: target {targetType.FullName}.{methodName} ({methodType}) NOT FOUND in sts2.dll!");
    }
    else
    {
        Console.WriteLine($"  OK HarmonyPatch: {type.Name} -> {targetType.Name}.{resolved.Name}");
    }
}

// 2. Verify all AccessTools.Field(typeof(X), "fieldName") calls in C# source actually exist on X!
string codeDir = Path.Combine(repoRoot, "sts2/AIModCode");
foreach (var file in Directory.GetFiles(codeDir, "*.cs", SearchOption.AllDirectories))
{
    var txt = File.ReadAllText(file);
    foreach (Match m in Regex.Matches(txt, @"AccessTools\.Field\s*\(\s*typeof\((\w+)\)\s*,\s*""([^""]+)""\s*\)"))
    {
        string typeShort = m.Groups[1].Value;
        string fieldName = m.Groups[2].Value;
        var sts2Asm = typeof(MegaCrit.Sts2.Core.Models.CardModel).Assembly;
        var t = sts2Asm.GetTypes().FirstOrDefault(x => x.Name == typeShort);
        if (t == null)
        {
            errors.Add($"[Reflection] {Path.GetFileName(file)}: Type '{typeShort}' not found in sts2.dll");
        }
        else if (AccessTools.Field(t, fieldName) == null)
        {
            errors.Add($"[Reflection] {Path.GetFileName(file)}: Field '{typeShort}.{fieldName}' NOT FOUND in sts2.dll!");
        }
        else
        {
            Console.WriteLine($"  OK FieldRef:     {typeShort}.{fieldName}");
        }
    }
}

// 3. Verify all Card/Relic/Power/Potion concrete models have parameterless public constructors
int modelCount = 0;
foreach (var type in asm.GetTypes())
{
    if (type.IsAbstract || !type.IsPublic) continue;
    var baseName = type.BaseType?.Name ?? "";
    if (baseName is "AIModCard" or "AIModRelic" or "SharedAiRelic" or "AIModPower" or "AIModPotion")
    {
        modelCount++;
        if (type.GetConstructor(Type.EmptyTypes) == null)
        {
            errors.Add($"[Model] {type.Name} ({baseName}) is missing a public parameterless constructor!");
        }
    }
}

Console.WriteLine($"[Layer 2] Verified {patchCount} Harmony patches and {modelCount} concrete models.");
if (errors.Count > 0)
{
    Console.WriteLine($"[Layer 2] ERRORS ({errors.Count}):");
    foreach (var e in errors) Console.WriteLine("  ERR: " + e);
    return 1;
}

Console.WriteLine("[Layer 2] PASSED WITH 0 ERRORS!");
return 0;
