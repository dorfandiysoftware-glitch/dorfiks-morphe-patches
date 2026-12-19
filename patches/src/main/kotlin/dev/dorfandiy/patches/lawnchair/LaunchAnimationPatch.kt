package dev.dorfandiy.patches.lawnchair

import app.morphe.patcher.patch.patch
import dev.dorfandiy.patches.lawnchair.Constants.COMPATIBILITY_LAWNCHAIR_NIGHTLY

private const val STYLE = "Ldev/dorfandiy/extension/lawnchair/LauncherStyle;"

@Suppress("unused")
val launchAnimationPatch = patch(
    name = "App launch animation styles",
    description = "Choose how an app opens from its icon: Expressive, Lawnchair, HyperOS or iOS. Pick the style in the \"Launcher style\" app.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LAWNCHAIR_NIGHTLY)

    dependsOn(lawnchairExtensionPatch)

    execute {
        // p1 is the View of the tapped icon: it gives the extension a Context to read the chosen style from.
        OpeningWindowAnimatorsFingerprint.method.beforeEveryReturnObject(
            call = "$STYLE->tuneOpening(Landroid/animation/Animator;Landroid/view/View;)V",
            other = "p1",
        )
    }
}
