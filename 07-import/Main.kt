data class Backup(
    val packages: List<String>,
    val exitId: String? = null,
    val mode: String = "include",
    val version: Int = 1,
)

data class Peer(val id: String, val offersExit: Boolean)
enum class Reason { NOT_FOUND, UNAVAILABLE }

sealed interface Preview {
    data object Invalid : Preview
    data class Ready(val keep: List<String>, val skipped: Int) : Preview
    data class Partial(val apps: Ready, val reason: Reason) : Preview
}

fun preview(backup: Backup, installed: Set<String>, peers: List<Peer>): Preview {
    TODO("아무것도 저장하지 않고 복원할 결과를 예측한다")
}

fun main() {
    val base = Backup(listOf("a", "missing", "b"))
    val ready = Preview.Ready(listOf("a", "b"), 1)
    val installed = setOf("b", "a")
    val peers = listOf(Peer("ok", true), Peer("no", false))
    fun expect(label: String, backup: Backup, expected: Preview) {
        val actual = preview(backup, installed, peers)
        check(actual == expected) { "$label: 예상 $expected / 실제 $actual" }
        println("통과: $label")
    }
    expect("일부 미설치", base, ready)
    expect("전체 미설치", Backup(listOf("x")), Preview.Ready(emptyList(), 1))
    expect("빈 목록", Backup(emptyList()), Preview.Ready(emptyList(), 0))
    expect("중복은 미설치가 아님", Backup(listOf("a", "a")), Preview.Ready(listOf("a", "a"), 0))
    expect("버전 우선", base.copy(version = 2, exitId = "gone"), Preview.Invalid)
    expect("모드", base.copy(mode = "other"), Preview.Invalid)
    expect("공백 패키지", Backup(listOf("a", " ")), Preview.Invalid)
    expect("공백 노드", base.copy(exitId = " "), ready)
    expect("허용된 노드", base.copy(mode = "exclude", exitId = "ok"), ready)
    expect("없는 노드", base.copy(exitId = "gone"), Preview.Partial(ready, Reason.NOT_FOUND))
    expect("기능 미제공", base.copy(exitId = "no"), Preview.Partial(ready, Reason.UNAVAILABLE))
}
