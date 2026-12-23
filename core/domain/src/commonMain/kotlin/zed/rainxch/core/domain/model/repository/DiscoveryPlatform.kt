package zed.rainxch.core.domain.model.repository

enum class DiscoveryPlatform {
    All,
    Android,
    Windows,
    ;

    companion object {
        fun fromName(name: String?): DiscoveryPlatform = DiscoveryPlatform.entries.find { it.name == name } ?: All

        val selectablePlatforms: List<DiscoveryPlatform> =
            listOf(Android, Windows)
    }
}
