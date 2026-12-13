data class AppInfo(val name: String, val packageName: String)
data class Selection(val ids: Set<String> = emptySet())

fun toggle(state: Selection, id: String): Selection {
    TODO("이전 상태를 바꾸지 않고 선택 한 건을 반전한다")
}

fun visibleSelected(apps: List<AppInfo>, state: Selection): List<AppInfo> {
    TODO("현재 검색 결과 중 선택한 행만 원래 순서로 반환한다")
}

fun main() {
    val a = AppInfo("Mail", "demo.work")
    val b = AppInfo("Mail", "demo.home")
    val c = AppInfo("Maps", "demo.map")
    val all = listOf(a, b, c)
    val start = Selection()
    val first = toggle(start, b.packageName)
    check(start.ids.isEmpty()) { "시작 상태가 바뀌었다" }
    check(visibleSelected(all, first) == listOf(b)) { "이름은 같아도 다른 앱이다" }
    check(visibleSelected(listOf(c), first).isEmpty()) { "화면에 없는 행이 나타났다" }
    val both = toggle(first, a.packageName)
    check(visibleSelected(all, both) == listOf(a, b)) { "체크 순서와 화면 순서를 구분하자" }
    check(toggle(both, a.packageName) == first) { "두 번 토글하면 원래 상태로 돌아와야 한다" }
    check(first.ids == setOf(b.packageName)) { "과거 상태가 바뀌었다" }
    println("통과: 동명 앱, 숨김, 순서, 토글, 이전 상태 보존")
}
