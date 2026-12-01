package info.hannes.github

import java.math.BigInteger

private data class ParsedVersion(
    val numbers: List<BigInteger>,
    val prerelease: List<String>?
)

private val versionPattern =
    Regex("""^[vV]?(\d+(?:\.\d+)*)(?:-([0-9A-Za-z.-]+))?(?:\+[0-9A-Za-z.-]+)?$""")

internal fun isVersionNewer(candidate: String, current: String): Boolean {
    val candidateVersion = parseVersion(candidate)
    val currentVersion = parseVersion(current)
    if (candidateVersion == null || currentVersion == null) {
        return candidate > current
    }

    for (index in 0 until maxOf(candidateVersion.numbers.size, currentVersion.numbers.size)) {
        val candidateNumber = candidateVersion.numbers.getOrElse(index) { BigInteger.ZERO }
        val currentNumber = currentVersion.numbers.getOrElse(index) { BigInteger.ZERO }
        if (candidateNumber != currentNumber) {
            return candidateNumber > currentNumber
        }
    }

    val candidatePrerelease = candidateVersion.prerelease
    val currentPrerelease = currentVersion.prerelease
    if (candidatePrerelease == null || currentPrerelease == null) {
        return candidatePrerelease == null && currentPrerelease != null
    }

    for (index in 0 until minOf(candidatePrerelease.size, currentPrerelease.size)) {
        val candidateIdentifier = candidatePrerelease[index]
        val currentIdentifier = currentPrerelease[index]
        val candidateNumber = candidateIdentifier.toBigIntegerOrNull()
        val currentNumber = currentIdentifier.toBigIntegerOrNull()
        val comparison = when {
            candidateNumber != null && currentNumber != null -> candidateNumber.compareTo(currentNumber)
            candidateNumber != null -> -1
            currentNumber != null -> 1
            else -> candidateIdentifier.compareTo(currentIdentifier)
        }
        if (comparison != 0) {
            return comparison > 0
        }
    }

    return candidatePrerelease.size > currentPrerelease.size
}

private fun parseVersion(version: String): ParsedVersion? {
    val match = versionPattern.matchEntire(version) ?: return null
    return ParsedVersion(
        numbers = match.groupValues[1].split('.').map { it.toBigInteger() },
        prerelease = match.groupValues[2].takeIf { it.isNotEmpty() }?.split('.')
    )
}
