package dev.dorfandiy.patches.lawnchair

import app.morphe.patcher.Fingerprint

/**
 * Lawnchair's release builds keep the names of the Launcher3 / Quickstep classes
 * (see proguard.pro: `-keep ... class com.android.launcher3.**`), so these match by name.
 */
private const val TRANSITION_MANAGER = "Lcom/android/launcher3/QuickstepTransitionManager;"
private const val ARROW_POPUP = "Lcom/android/launcher3/popup/ArrowPopup;"

/** Builds the animation that grows an app window out of its icon. */
object OpeningWindowAnimatorsFingerprint : Fingerprint(
    definingClass = TRANSITION_MANAGER,
    name = "getOpeningWindowAnimators",
    returnType = "Landroid/animation/Animator;",
)

object PopupAnimateOpenFingerprint : Fingerprint(
    definingClass = ARROW_POPUP,
    name = "animateOpen",
    returnType = "V",
    parameters = listOf(),
)

object PopupAnimateCloseFingerprint : Fingerprint(
    definingClass = ARROW_POPUP,
    name = "animateClose",
    returnType = "V",
    parameters = listOf(),
)

object PopupCloseCompleteFingerprint : Fingerprint(
    definingClass = ARROW_POPUP,
    name = "closeComplete",
    returnType = "V",
    parameters = listOf(),
)
