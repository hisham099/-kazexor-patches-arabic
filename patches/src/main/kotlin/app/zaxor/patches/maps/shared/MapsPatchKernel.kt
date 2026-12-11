/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/maps/shared/MapsPatchKernel.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / 100% Clean-Room KazeXor DEX & Manifest Kernel for Google Maps

package app.zaxor.patches.maps.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.maps.shared.MapsConstants.EXTENSION_PREFIX
import app.zaxor.patches.maps.shared.MapsConstants.PACKAGE_NAME
import app.zaxor.patches.maps.shared.MapsConstants.PREFS_CLASS
import app.zaxor.patches.maps.shared.MapsConstants.RUNTIME_CLASS
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import org.w3c.dom.Document
import org.w3c.dom.Element
import java.util.WeakHashMap

internal class MapsRunState {
    var lifecycleHooked = false
    var applicationClassDesc: String? = null
    val markedPatched = mutableSetOf<String>()
    val appliedDefaults = mutableSetOf<String>()
}

private val mapsRunStates = WeakHashMap<Any, MapsRunState>()

internal fun currentMapsState(): MapsRunState = synchronized(mapsRunStates) {
    mapsRunStates.getOrPut(packageMetadata) { MapsRunState() }
}

internal fun Document.mapsEl(tag: String, vararg attrs: Pair<String, String>): Element =
    createElement(tag).apply {
        for ((k, v) in attrs) setAttribute(k, v)
    }

internal fun Instruction.mapsMethodRef(): MethodReference? =
    (this as? ReferenceInstruction)?.reference as? MethodReference

internal fun Instruction.mapsStringRef(): String? =
    ((this as? ReferenceInstruction)?.reference as? StringReference)?.string

internal fun Method.mapsLocalRegisterCount(): Int {
    val impl = implementation ?: return 0
    val paramWords = parameterTypes.sumOf { p -> if (p == "J" || p == "D") 2 else 1 } +
        if ((accessFlags and 0x8) != 0) 0 else 1
    return (impl.registerCount - paramWords).coerceAtLeast(0)
}

internal object MapsPatchKernel {

    /**
     * Resolves the host `<application android:name="...">` class from `AndroidManifest.xml`,
     * walks its superclass chain to find `onCreate()V`, and injects a single clean-room
     * bootstrap call into [RUNTIME_CLASS] `->onApplicationCreate(Landroid/app/Application;)V`.
     */
    fun ensureMapsLifecycleHooked() {
        val state = currentMapsState()
        if (state.lifecycleHooked) return

        var appName = ""
        document("AndroidManifest.xml").use { manifest ->
            val appEl = manifest.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException("Maps X0R: AndroidManifest.xml missing <application> element.")
            appName = appEl.getAttribute("android:name").trim()
        }
        if (appName.isEmpty()) {
            throw PatchException("Maps X0R: <application> has no android:name class to hook.")
        }
        val fqcn = when {
            appName.startsWith(".") -> "$PACKAGE_NAME$appName"
            !appName.contains('.') -> "$PACKAGE_NAME.$appName"
            else -> appName
        }
        var curDesc: String? = "L${fqcn.replace('.', '/')};"
        var targetDesc: String? = null
        var hops = 0
        while (curDesc != null && hops < 12) {
            val cls = classDefByOrNull(curDesc) ?: break
            val hasOnCreate = cls.methods.any { m ->
                m.name == "onCreate" && m.parameterTypes.isEmpty() && m.returnType == "V" && m.implementation != null
            }
            if (hasOnCreate) {
                targetDesc = curDesc
                break
            }
            curDesc = cls.superclass
            hops++
        }
        val resolvedDesc = targetDesc
            ?: throw PatchException("Maps X0R: could not locate Application.onCreate()V starting from $fqcn")

        val mutableCls = mutableClassDefBy(resolvedDesc)
        val onCreate = mutableCls.methods.first {
            it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V" && it.implementation != null
        }
        val impl = onCreate.implementation!!
        val superIdx = impl.instructions.indexOfFirst { insn ->
            insn.opcode == Opcode.INVOKE_SUPER && insn.mapsMethodRef()?.name == "onCreate"
        }
        val insertAt = if (superIdx >= 0) superIdx + 1 else 0
        onCreate.addInstructions(
            insertAt,
            "invoke-static/range { p0 .. p0 }, $RUNTIME_CLASS->onApplicationCreate(Landroid/app/Application;)V",
        )
        state.lifecycleHooked = true
        state.applicationClassDesc = resolvedDesc
    }

    /** Flips a `public static boolean <methodName>()` marker in `ZaxorMapsPrefs` to return `true`. */
    fun markMapsPatched(vararg markerNames: String) {
        val state = currentMapsState()
        val missing = markerNames.filter { it !in state.markedPatched }
        if (missing.isEmpty()) return
        val prefsCls = mutableClassDefBy(PREFS_CLASS)
        for (name in missing) {
            val m = prefsCls.methods.firstOrNull {
                it.name == name && it.parameterTypes.isEmpty() && it.returnType == "Z"
            } ?: throw PatchException("Maps X0R: marker $PREFS_CLASS->$name()Z not found")
            m.addInstructions(
                0,
                """
                    const/4 v0, 0x1
                    return v0
                """.trimIndent(),
            )
            state.markedPatched.add(name)
        }
    }

    /** Injects a default key/value into `MapsX0RRuntime.onApplicationCreate(Application)`. */
    fun applyMapsDefault(key: String, value: String) {
        val state = currentMapsState()
        val token = "$key=$value"
        if (!state.appliedDefaults.add(token)) return
        ensureMapsLifecycleHooked()
        val appDesc = state.applicationClassDesc ?: return
        val appCls = mutableClassDefBy(appDesc)
        val onCreate = appCls.methods.first {
            it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V" && it.implementation != null
        }
        val hookIdx = onCreate.implementation!!.instructions.indexOfFirst { insn ->
            insn.mapsMethodRef()?.let { it.definingClass == RUNTIME_CLASS && it.name == "onApplicationCreate" } == true
        }
        if (hookIdx >= 0 && onCreate.mapsLocalRegisterCount() >= 2) {
            val escKey = escapeSmaliString(key)
            val escVal = escapeSmaliString(value)
            onCreate.addInstructions(
                hookIdx + 1,
                """
                    const-string v0, "$escKey"
                    const-string v1, "$escVal"
                    invoke-static { p0, v0, v1 }, $RUNTIME_CLASS->applyDefault(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;)V
                """.trimIndent(),
            )
        }
    }

    data class VirtualCallRedirect(
        val ownerClass: String,
        val methodName: String,
        val parameterTypes: List<String>,
        val returnType: String,
        val staticBridge: String,
    )

    /**
     * Redirects matching Android SDK virtual/interface call sites across all non-extension DEX
     * classes to a static bridge method taking `(receiver, args...) -> returnType`.
     * Handles both `invoke-virtual` (<= 5 regs) and `invoke-virtual/range` safely.
     */
    fun redirectVirtualCalls(redirects: List<VirtualCallRedirect>): Int {
        if (redirects.isEmpty()) return 0
        val candidateTypes = mutableListOf<String>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            val hit = cls.methods.any { m ->
                m.implementation?.instructions?.any { insn ->
                    val r = insn.mapsMethodRef() ?: return@any false
                    redirects.any { it.matches(r) }
                } == true
            }
            if (hit) candidateTypes.add(cls.type)
        }
        var total = 0
        for (type in candidateTypes) {
            val mCls = mutableClassDefBy(type)
            for (m in mCls.methods) {
                val impl = m.implementation ?: continue
                val insns = impl.instructions
                for (i in insns.indices.reversed()) {
                    val insn = insns[i]
                    if (insn.opcode != Opcode.INVOKE_VIRTUAL && insn.opcode != Opcode.INVOKE_VIRTUAL_RANGE) continue
                    val ref = insn.mapsMethodRef() ?: continue
                    val target = redirects.firstOrNull { it.matches(ref) } ?: continue
                    val replacement = when (insn) {
                        is FiveRegisterInstruction -> {
                            val regs = listOf(
                                insn.registerC, insn.registerD, insn.registerE, insn.registerF, insn.registerG,
                            ).take(insn.registerCount).joinToString(", ") { "v$it" }
                            "invoke-static { $regs }, ${target.staticBridge}"
                        }
                        is RegisterRangeInstruction -> {
                            val start = insn.startRegister
                            val end = start + insn.registerCount - 1
                            "invoke-static/range { v$start .. v$end }, ${target.staticBridge}"
                        }
                        else -> continue
                    }
                    m.replaceInstruction(i, replacement)
                    total++
                }
            }
        }
        return total
    }

    private fun VirtualCallRedirect.matches(ref: MethodReference): Boolean =
        ref.definingClass == ownerClass &&
            ref.name == methodName &&
            ref.returnType == returnType &&
            ref.parameterTypes.size == parameterTypes.size &&
            ref.parameterTypes.zip(parameterTypes).all { (a, b) -> a.toString() == b }

    /**
     * Prepends a double-back exit guard into `onBackPressed()V` on `MapsActivity` subclasses
     * (standard public Android Activity callback — zero obfuscated names).
     */
    fun hookMapsActivityOnBackPressed(): Int {
        val candidates = mutableListOf<String>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            if (!cls.type.endsWith("MapsActivity;")) return@classDefForEach
            if (cls.methods.any { it.name == "onBackPressed" && it.parameterTypes.isEmpty() && it.returnType == "V" && it.implementation != null }) {
                candidates.add(cls.type)
            }
        }
        var hooked = 0
        for (type in candidates) {
            val mCls = mutableClassDefBy(type)
            val m: MutableMethod = mCls.methods.first {
                it.name == "onBackPressed" && it.parameterTypes.isEmpty() && it.returnType == "V" && it.implementation != null
            }
            if (m.mapsLocalRegisterCount() < 1) continue
            val orig = m.getInstruction(0)
            m.addInstructionsWithLabels(
                0,
                """
                    invoke-static/range { p0 .. p0 }, $RUNTIME_CLASS->shouldConsumeBackPress(Landroid/app/Activity;)Z
                    move-result v0
                    if-eqz v0, :maps_allow_back
                    return-void
                """.trimIndent(),
                ExternalLabel("maps_allow_back", orig),
            )
            hooked++
        }
        return hooked
    }

    /**
     * Rewrites matching `const-string` / `const-string/jumbo` literals across all non-extension
     * DEX classes using [mapper], returning total rewritten sites.
     */
    fun rewriteDexStringLiterals(mapper: (String) -> String?): Int {
        val candidates = mutableListOf<String>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            val hit = cls.methods.any { m ->
                m.implementation?.instructions?.any { insn ->
                    val s = insn.mapsStringRef() ?: return@any false
                    mapper(s) != null
                } == true
            }
            if (hit) candidates.add(cls.type)
        }
        var count = 0
        for (type in candidates) {
            val mCls = mutableClassDefBy(type)
            for (m in mCls.methods) {
                val impl = m.implementation ?: continue
                val insns = impl.instructions
                for (i in insns.indices.reversed()) {
                    val insn = insns[i]
                    if (insn.opcode != Opcode.CONST_STRING && insn.opcode != Opcode.CONST_STRING_JUMBO) continue
                    val orig = insn.mapsStringRef() ?: continue
                    val mapped = mapper(orig) ?: continue
                    val reg = (insn as OneRegisterInstruction).registerA
                    val op = if (insn.opcode == Opcode.CONST_STRING_JUMBO) "const-string/jumbo" else "const-string"
                    m.replaceInstruction(i, "$op v$reg, \"${escapeSmaliString(mapped)}\"")
                    count++
                }
            }
        }
        return count
    }

    private fun escapeSmaliString(s: String): String = buildString(s.length) {
        for (ch in s) {
            when (ch) {
                '\\' -> append("\\\\")
                '"' -> append("\\\"")
                '\n' -> append("\\n")
                '\r' -> append("\\r")
                '\t' -> append("\\t")
                else -> append(ch)
            }
        }
    }
}
