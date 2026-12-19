package dev.dorfandiy.patches.lawnchair

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import dev.dorfandiy.patches.lawnchair.Constants.COMPATIBILITY_LAWNCHAIR_NIGHTLY

private const val STYLE = "Ldev/dorfandiy/extension/lawnchair/LauncherStyle;"

@Suppress("unused")
val popupBlurPatch = patch(
    name = "Blurred menus",
    description = "Blurs the home screen behind icon menus and other popups (Android 12+). Switch it in the \"Launcher style\" app.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LAWNCHAIR_NIGHTLY)

    dependsOn(lawnchairExtensionPatch)

    execute {
        PopupAnimateOpenFingerprint.method.addInstructions(0, "invoke-static {p0}, $STYLE->popupOpened(Landroid/view/View;)V")
        PopupAnimateCloseFingerprint.method.addInstructions(0, "invoke-static {p0}, $STYLE->popupClosed(Landroid/view/View;)V")
        PopupCloseCompleteFingerprint.method.addInstructions(0, "invoke-static {p0}, $STYLE->popupClosed(Landroid/view/View;)V")
    }
}
