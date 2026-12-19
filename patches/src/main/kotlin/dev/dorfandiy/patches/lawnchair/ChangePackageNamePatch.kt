package dev.dorfandiy.patches.lawnchair

import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.replaceStrings
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.string
import dev.dorfandiy.patches.lawnchair.Constants.COMPATIBILITY_LAWNCHAIR_NIGHTLY
import dev.dorfandiy.patches.lawnchair.Constants.ORIGINAL_PACKAGE

/**
 * Lawnchair builds every authority, permission and action name from its application id, and the code
 * has the id baked in as a string. So renaming means: the manifest, the string resources, and every
 * string in the code that mentions the id. Keep "nightly" in the new name: the app checks for it.
 */
@Suppress("unused")
val changePackageNamePatch = patch(
    name = "Change package name",
    description = "Installs the patched Lawnchair under another package name, so the original stays installed next to it.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LAWNCHAIR_NIGHTLY)

    val packageNameOption by stringOption(
        key = "packageName",
        default = "$ORIGINAL_PACKAGE.dorfik",
        title = "Package name",
        description = "New package name. Keep the word \"nightly\" in it. Must differ from the original.",
        required = true,
    )

    execute {
        val newPackage = packageNameOption!!.trim()
        require(Regex("[A-Za-z][A-Za-z0-9_]*(\\.[A-Za-z][A-Za-z0-9_]*)+").matches(newPackage)) {
            "Invalid package name: $newPackage"
        }
        if (newPackage == ORIGINAL_PACKAGE) throw PatchException("The new package name must differ from $ORIGINAL_PACKAGE")

        // 1. Manifest: package, authorities, permissions, actions, meta-data.
        resourceXml("AndroidManifest.xml").use { manifest ->
            manifest.root.setAttribute("package", newPackage)
            for (element in manifest.elements()) {
                for (name in element.attributeNames) {
                    val value = element.attribute(name) ?: continue
                    if (name == "package") continue
                    if (value.contains(ORIGINAL_PACKAGE)) {
                        element.setAttribute(name, value.replace(ORIGINAL_PACKAGE, newPackage))
                    }
                }
            }
        }

        // 2. String resources (for example launcher_component).
        resourceXml("res/values/strings.xml").use { strings ->
            for (element in strings.root.children) {
                if (element.tag != "string") continue
                val text = element.text
                if (text.contains(ORIGINAL_PACKAGE)) element.text = text.replace(ORIGINAL_PACKAGE, newPackage)
            }
        }

        // 3. Strings in the code: BuildConfig.APPLICATION_ID and everything built from it.
        replaceStrings(string(ORIGINAL_PACKAGE, StringComparisonType.CONTAINS)) { _, _, value ->
            value.replace(ORIGINAL_PACKAGE, newPackage)
        }
    }
}
