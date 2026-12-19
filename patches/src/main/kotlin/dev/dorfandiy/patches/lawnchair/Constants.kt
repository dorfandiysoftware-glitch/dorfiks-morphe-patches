package dev.dorfandiy.patches.lawnchair

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    const val ORIGINAL_PACKAGE = "app.lawnchair.nightly"

    /** Lawnchair nightly (branch 16-dev). Every version is accepted: nightlies change daily. */
    val COMPATIBILITY_LAWNCHAIR_NIGHTLY = Compatibility(
        name = "Lawnchair Nightly",
        packageName = ORIGINAL_PACKAGE,
        apkFileType = ApkFileType.APK,
        appIconColor = 0x3A86FF,
        targets = listOf(AppTarget(version = null)),
    )
}
