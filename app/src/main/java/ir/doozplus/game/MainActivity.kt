package ir.doozplus.game

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import kotlinx.coroutines.delay
import kotlin.random.Random

private val Ink = Color(0xFF24213A)
private val Purple = Color(0xFF6956D8)
private val Lilac = Color(0xFFECE8FF)
private val Page = Color(0xFFF7F6FC)
private val Teal = Color(0xFF20A99A)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MaterialTheme { CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) { DoozApp() } } }
    }
}

@Composable
private fun DoozApp() {
    var board by remember { mutableStateOf(List(9) { "" }) }
    var turn by remember { mutableStateOf("X") }
    var mode by remember { mutableStateOf("computer") }
    var difficulty by remember { mutableStateOf("متوسط") }
    var xWins by remember { mutableIntStateOf(0) }
    var oWins by remember { mutableIntStateOf(0) }
    var draws by remember { mutableIntStateOf(0) }
    var finished by remember { mutableStateOf(false) }
    var result by remember { mutableStateOf("") }
    var thinking by remember { mutableStateOf(false) }

    fun reset() { board = List(9) { "" }; turn = "X"; finished = false; result = ""; thinking = false }
    fun finishIfNeeded(next: List<String>): Boolean {
        val winner = winnerOf(next)
        if (winner != null) {
            finished = true; result = if (winner == "X") "برنده: X 🎉" else "برنده: O 🎉"
            if (winner == "X") xWins++ else oWins++
            return true
        }
        if (next.none { it.isEmpty() }) { finished = true; result = "بازی مساوی شد!"; draws++; return true }
        return false
    }
    fun play(index: Int) {
        if (finished || thinking || board[index].isNotEmpty()) return
        val next = board.toMutableList().also { it[index] = turn }
        board = next
        if (finishIfNeeded(next)) return
        turn = if (turn == "X") "O" else "X"
        if (mode == "computer" && turn == "O") thinking = true
    }

    LaunchedEffect(board, thinking, finished, mode, difficulty) {
        if (thinking && !finished && mode == "computer") {
            delay(420)
            val move = chooseMove(board, difficulty)
            if (move >= 0 && board[move].isEmpty()) {
                val next = board.toMutableList().also { it[move] = "O" }
                board = next
                if (!finishIfNeeded(next)) turn = "X"
            }
            thinking = false
        }
    }

    Surface(color = Page, modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 22.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text("دوز پلاس", fontSize = 30.sp, fontWeight = FontWeight.Black, color = Ink)
                    Text("یه بازی کوتاه، یه رقابت جذاب!", color = Color(0xFF77738B), fontSize = 13.sp)
                }
                Box(Modifier.size(52.dp).background(Lilac, RoundedCornerShape(17.dp)), contentAlignment = Alignment.Center) {
                    Text("✕", color = Purple, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                }
            }

            Row(Modifier.fillMaxWidth().background(Color.White, RoundedCornerShape(18.dp)).padding(5.dp), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                ModeChip("با هوش مصنوعی", mode == "computer", Modifier.weight(1f)) { mode = "computer"; reset() }
                ModeChip("دو نفره", mode == "two", Modifier.weight(1f)) { mode = "two"; reset() }
            }
            if (mode == "computer") {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("سطح بازی", color = Ink, fontWeight = FontWeight.SemiBold)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("آسان", "متوسط", "سخت").forEach { level ->
                            FilterChip(selected = difficulty == level, onClick = { difficulty = level; reset() }, label = { Text(level, fontSize = 12.sp) })
                        }
                    }
                }
            }

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ScoreCard("بازیکن X", xWins.toString(), Purple, Modifier.weight(1f))
                ScoreCard(if (mode == "computer") "هوش مصنوعی O" else "بازیکن O", oWins.toString(), Teal, Modifier.weight(1f))
                ScoreCard("مساوی", draws.toString(), Color(0xFF8C879D), Modifier.weight(1f))
            }

            Column(Modifier.fillMaxWidth().background(Color.White, RoundedCornerShape(26.dp)).padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    when { finished -> result; thinking -> "هوش مصنوعی در حال فکر کردنه…"; else -> "نوبت ${if (turn == "X") "بازیکن X" else if (mode == "computer") "هوش مصنوعی" else "بازیکن O"}" },
                    color = Ink, fontWeight = FontWeight.Bold, fontSize = 17.sp,
                    modifier = Modifier.padding(vertical = 8.dp), textAlign = TextAlign.Center
                )
                Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    for (r in 0..2) {
                        Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                            for (c in 0..2) {
                                val i = r * 3 + c
                                Box(
                                    Modifier.size(88.dp).background(Lilac, RoundedCornerShape(18.dp))
                                        .clickable(enabled = !finished && !thinking && board[i].isEmpty() && !(mode == "computer" && turn == "O")) { play(i) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(board[i], fontSize = 43.sp, fontWeight = FontWeight.Black, color = if (board[i] == "X") Purple else Teal)
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(14.dp))
                Button(onClick = { reset() }, colors = ButtonDefaults.buttonColors(containerColor = Purple), shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth().height(50.dp)) {
                    Text("بازی جدید", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }
            Text("بدون نیاز به اینترنت  •  رایگان", color = Color(0xFF858197), fontSize = 12.sp)
            Spacer(Modifier.weight(1f))
            Text("نسخه ۱٫۰٫۰", color = Color(0xFFA29EB0), fontSize = 11.sp)
        }
    }
}

@Composable
private fun ModeChip(label: String, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Surface(onClick = onClick, modifier = modifier, shape = RoundedCornerShape(14.dp), color = if (selected) Purple else Color.Transparent) {
        Text(label, modifier = Modifier.padding(vertical = 12.dp), textAlign = TextAlign.Center, color = if (selected) Color.White else Ink, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
    }
}

@Composable
private fun ScoreCard(title: String, score: String, accent: Color, modifier: Modifier = Modifier) {
    Column(modifier.background(Color.White, RoundedCornerShape(17.dp)).padding(vertical = 12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(score, color = accent, fontSize = 24.sp, fontWeight = FontWeight.Black)
        Text(title, color = Color(0xFF77738B), fontSize = 10.sp, textAlign = TextAlign.Center)
    }
}

private val wins = listOf(listOf(0,1,2), listOf(3,4,5), listOf(6,7,8), listOf(0,3,6), listOf(1,4,7), listOf(2,5,8), listOf(0,4,8), listOf(2,4,6))
private fun winnerOf(b: List<String>): String? = wins.firstNotNullOfOrNull { line -> b[line[0]].takeIf { it.isNotEmpty() && it == b[line[1]] && it == b[line[2]] } }

private fun chooseMove(board: List<String>, difficulty: String): Int {
    val empty = board.indices.filter { board[it].isEmpty() }
    if (empty.isEmpty()) return -1
    if (difficulty == "آسان") return empty.random()
    fun immediate(mark: String): Int? = empty.firstOrNull { i -> board.toMutableList().also { it[i] = mark }.let { winnerOf(it) == mark } }
    immediate("O")?.let { return it }
    immediate("X")?.let { return it }
    if (difficulty == "متوسط") {
        if (4 in empty) return 4
        val corners = listOf(0, 2, 6, 8).filter { it in empty }
        if (corners.isNotEmpty()) return corners.random()
        return empty.random()
    }
    fun minimax(state: MutableList<String>, maximizing: Boolean): Int {
        when (winnerOf(state)) { "O" -> return 10; "X" -> return -10 }
        val spots = state.indices.filter { state[it].isEmpty() }
        if (spots.isEmpty()) return 0
        if (maximizing) {
            var best = -100
            for (i in spots) { state[i] = "O"; best = maxOf(best, minimax(state, false)); state[i] = "" }
            return best
        } else {
            var best = 100
            for (i in spots) { state[i] = "X"; best = minOf(best, minimax(state, true)); state[i] = "" }
            return best
        }
    }
    var bestScore = -100
    var bestMove = empty.first()
    for (i in empty) {
        val state = board.toMutableList(); state[i] = "O"
        val score = minimax(state, false)
        if (score > bestScore) { bestScore = score; bestMove = i }
    }
    return bestMove
}
