package dev.dorfandiy.patches.lawnchair

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

/** Runs [smali] right before every return-void of the method. */
internal fun MutableMethod.beforeEveryReturnVoid(smali: String) {
    val returns = implementation!!.instructions
        .withIndex()
        .filter { it.value.opcode == Opcode.RETURN_VOID }
        .map { it.index }
        .reversed()
    for (index in returns) addInstructions(index, smali)
}

/**
 * Before every return-object, calls [call] (a static method taking the returned object and another
 * register, [other]). Registers above v15 do not fit a plain invoke, so the values are first copied
 * into v0 and v1: nothing is live any more right before a return, so clobbering them is safe.
 */
internal fun MutableMethod.beforeEveryReturnObject(call: String, other: String) {
    val returns = implementation!!.instructions
        .withIndex()
        .filter { it.value.opcode == Opcode.RETURN_OBJECT }
        .map { it.index to (it.value as OneRegisterInstruction).registerA }
        .reversed()
    for ((index, register) in returns) {
        addInstructions(
            index,
            """
                move-object/from16 v0, v$register
                move-object/from16 v1, $other
                invoke-static {v0, v1}, $call
            """,
        )
    }
}

/** Merges the extension code once; the Lawnchair patches depend on it. Not listed (it has no name). */
internal val lawnchairExtensionPatch = app.morphe.patcher.patch.patch {
    extendWith("extensions/extension.mpe")
}
