package com.wordle.presentation.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wordle.R
import com.wordle.domain.model.LetterState
import com.wordle.domain.model.WordleGame
import com.wordle.engine.WordleEngine

private val CorrectGreen = Color(0xFF6AAA64)
private val PresentYellow = Color(0xFFC9B458)
private val AbsentGray = Color(0xFF787C7E)
private val EmptyTile = Color(0xFFD3D6DA)
private val KeyDefault = Color(0xFFD3D6DA)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WordleBoard(
    game: WordleGame,
    reducedMotion: Boolean,
    onLetterClick: (Char) -> Unit,
    onBackspace: () -> Unit,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val boardDescription = stringResource(R.string.wordle_game)
    val wordLength = WordleEngine.WORD_LENGTH
    val maxRows = game.level.maxGuesses

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(12.dp)
            .semantics { contentDescription = boardDescription },
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(R.string.theme_label, game.level.theme.replaceFirstChar { it.uppercase() }),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary
        )

        if (game.revealedIndices.isNotEmpty()) {
            Text(
                text = buildHintText(game),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.secondary,
                fontWeight = FontWeight.SemiBold
            )
        }

        Text(
            text = stringResource(R.string.guesses_remaining, game.guessesRemaining, maxRows),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Column(
            verticalArrangement = Arrangement.spacedBy(6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            repeat(maxRows) { rowIndex ->
                val guessRow = game.guesses.getOrNull(rowIndex)
                val isCurrentRow = rowIndex == game.guesses.size && !game.isCompleted && !game.isFailed
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    repeat(wordLength) { colIndex ->
                        val letter = when {
                            guessRow != null -> guessRow.word.getOrNull(colIndex)?.toString() ?: ""
                            isCurrentRow -> game.currentGuess.getOrNull(colIndex)?.toString() ?: ""
                            else -> ""
                        }
                        val state = guessRow?.feedback?.getOrNull(colIndex)
                        val hinted = colIndex in game.revealedIndices && guessRow == null && isCurrentRow
                        LetterTile(
                            letter = if (hinted) {
                                WordleEngine.hintLetter(game, colIndex)?.toString() ?: letter
                            } else {
                                letter
                            },
                            state = state,
                            active = isCurrentRow && letter.isNotEmpty(),
                            hinted = hinted
                        )
                    }
                }
            }
        }

        val canSubmit = game.currentGuess.length == wordLength &&
            !game.isCompleted && !game.isFailed
        val keyboardEnabled = !game.isCompleted && !game.isFailed

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            KeyboardRow("QWERTYUIOP", game, keyboardEnabled, onLetterClick)
            KeyboardRow("ASDFGHJKL", game, keyboardEnabled, onLetterClick)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally)
            ) {
                Button(
                    onClick = onSubmit,
                    enabled = canSubmit,
                    modifier = Modifier.height(48.dp),
                    shape = RoundedCornerShape(4.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = KeyDefault),
                    contentPadding = ButtonDefaults.ContentPadding
                ) {
                    Text("ENTER", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
                KeyboardRow("ZXCVBNM", game, keyboardEnabled, onLetterClick, inline = true)
                Button(
                    onClick = onBackspace,
                    enabled = keyboardEnabled && game.currentGuess.isNotEmpty(),
                    modifier = Modifier.height(48.dp),
                    shape = RoundedCornerShape(4.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = KeyDefault),
                    contentPadding = ButtonDefaults.ContentPadding
                ) {
                    Text("⌫", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            }
        }
    }
}

@Composable
private fun KeyboardRow(
    letters: String,
    game: WordleGame,
    enabled: Boolean,
    onLetterClick: (Char) -> Unit,
    inline: Boolean = false
) {
    val keys: @Composable () -> Unit = {
        letters.forEach { letter ->
            KeyButton(
                letter = letter,
                state = game.keyboardStates[letter],
                enabled = enabled,
                onClick = { onLetterClick(letter) }
            )
        }
    }
    if (inline) {
        keys()
    } else {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally)
        ) {
            keys()
        }
    }
}

@Composable
private fun KeyButton(
    letter: Char,
    state: LetterState?,
    enabled: Boolean,
    onClick: () -> Unit
) {
    val bg = when (state) {
        LetterState.CORRECT -> CorrectGreen
        LetterState.PRESENT -> PresentYellow
        LetterState.ABSENT -> AbsentGray
        null -> KeyDefault
    }
    val textColor = if (state != null) Color.White else Color.Black
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier
            .size(width = 32.dp, height = 48.dp)
            .padding(0.dp),
        shape = RoundedCornerShape(4.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = bg,
            disabledContainerColor = bg
        ),
        contentPadding = ButtonDefaults.ContentPadding
    ) {
        Text(
            letter.toString(),
            color = textColor,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp
        )
    }
}

@Composable
private fun LetterTile(
    letter: String,
    state: LetterState?,
    active: Boolean,
    hinted: Boolean
) {
    val bg = when (state) {
        LetterState.CORRECT -> CorrectGreen
        LetterState.PRESENT -> PresentYellow
        LetterState.ABSENT -> AbsentGray
        null -> if (hinted) PresentYellow.copy(alpha = 0.35f) else Color.Transparent
    }
    val borderColor = when {
        state != null -> Color.Transparent
        active -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
        else -> EmptyTile
    }
    Box(
        modifier = Modifier
            .size(52.dp)
            .border(2.dp, borderColor, RoundedCornerShape(4.dp))
            .background(
                if (state != null || hinted) bg else Color.Transparent,
                RoundedCornerShape(4.dp)
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = letter,
            style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp
            ),
            textAlign = TextAlign.Center,
            color = if (state != null || hinted) Color.White else MaterialTheme.colorScheme.onSurface
        )
    }
}

private fun buildHintText(game: WordleGame): String {
    val word = game.level.word.uppercase()
    return word.indices.joinToString(" ") { index ->
        when {
            index in game.revealedIndices -> word[index].toString()
            game.guesses.any { it.feedback.getOrNull(index) == LetterState.CORRECT } ->
                word[index].toString()
            else -> "•"
        }
    }
}

@Composable
fun GameStatChip(label: String, value: String, modifier: Modifier = Modifier) {
    Text(
        text = "$label: $value",
        style = MaterialTheme.typography.labelLarge,
        modifier = modifier
    )
}
