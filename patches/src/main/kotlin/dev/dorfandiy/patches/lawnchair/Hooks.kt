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
 * Runs the smali that [smali] builds from the returned register, right before every return-object.
 * `%r` in the template stands for that register.
 */
internal fun MutableMethod.beforeEveryReturnObject(smali: (register: String) -> String) {
    val returns = implementation!!.instructions
        .withIndex()
        .filter { it.value.opcode == Opcode.RETURN_OBJECT }
        .map { it.index to (it.value as OneRegisterInstruction).registerA }
        .reversed()
    for ((index, register) in returns) {
        require(register < 16) { "Returned register v$register does not fit a 4-bit invoke" }
        addInstructions(index, smali("v$register"))
    }
}

/** Merges the extension code once; the Lawnchair patches depend on it. Not listed (it has no name). */
internal val lawnchairExtensionPatch = app.morphe.patcher.patch.patch {
    extendWith("extensions/extension.mpe")
}
