package dev.dorfandiy.patches.lawnchair

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import dev.dorfandiy.patches.lawnchair.Constants.COMPATIBILITY_LAWNCHAIR_NIGHTLY

private const val SETTINGS_ACTIVITY = "dev.dorfandiy.extension.lawnchair.StyleSettingsActivity"

/** Adds a small "Launcher style" screen (its own app icon) where the style and the blur are chosen. */
@Suppress("unused")
val styleSettingsPatch = patch(
    name = "Launcher style settings",
    description = "Adds the \"Launcher style\" screen for the animation style and the menu blur.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LAWNCHAIR_NIGHTLY)

    dependsOn(lawnchairExtensionPatch)

    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            val application = manifest.elements("application").first()
            application.appendChild("activity") {
                setAttribute("android:name", SETTINGS_ACTIVITY)
                setAttribute("android:label", "Launcher style")
                setAttribute("android:exported", "true")
                setAttribute("android:theme", "@android:style/Theme.DeviceDefault.Light")
                appendChild("intent-filter") {
                    appendChild("action") { setAttribute("android:name", "android.intent.action.MAIN") }
                    appendChild("category") { setAttribute("android:name", "android.intent.category.LAUNCHER") }
                }
            }
        }
    }
}
