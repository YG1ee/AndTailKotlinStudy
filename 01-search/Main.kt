data class AppInfo(val name: String, val packageName: String)

fun searchApps(apps: List<AppInfo>, query: String): List<AppInfo> {
    TODO("검색을 구현해 보세요")
}

fun main() {
    val apps = listOf(
        AppInfo("Chrome", "com.android.chrome"),
        AppInfo("YouTube", "com.google.android.youtube"),
        AppInfo("Discord", "com.discord"),
    )
    val cases = listOf(
        "  yOuT " to listOf("YouTube"),
        "GOOGLE" to listOf("YouTube"),
        "android" to listOf("Chrome", "YouTube"),
        "   " to listOf("Chrome", "YouTube", "Discord"),
        "없는 앱" to emptyList(),
    )
    for ((query, expected) in cases) {
        val actual = searchApps(apps, query).map { it.name }
        check(actual == expected) {
            "검색어 '$query' → 예상: $expected / 실제: $actual"
        }
        println("통과: '$query' → $actual")
    }
}
