package com.markodabro.treseta

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.markodabro.treseta.ui.components.AceOfDanariSeal
import com.markodabro.treseta.ui.components.CardBannerRibbon
import com.markodabro.treseta.ui.components.DanariRosette
import com.markodabro.treseta.ui.components.TriestineCardSurface
import com.markodabro.treseta.ui.components.TriestineFiligreeOrnament
import com.markodabro.treseta.ui.components.TriestineRefreshIcon
import com.markodabro.treseta.ui.components.TriestineTableBackground
import com.markodabro.treseta.ui.theme.CardWhitePure
import com.markodabro.treseta.ui.theme.EmeraldFeltPalette
import com.markodabro.treseta.ui.theme.LocalTresetaPalette
import com.markodabro.treseta.ui.theme.TresetaTheme
import com.markodabro.treseta.ui.theme.TresetaThemeStyle
import com.markodabro.treseta.ui.theme.TriestineNavyPalette
import com.markodabro.treseta.ui.theme.loadSavedThemeStyle
import com.markodabro.treseta.ui.theme.saveThemeStyle
import java.util.UUID

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT)
        )
        setContent {
            var themeStyle by rememberSaveable { mutableStateOf(loadSavedThemeStyle(this)) }

            TresetaTheme(themeStyle = themeStyle) {
                TressetaApp(
                    modifier = Modifier.fillMaxSize(),
                    themeStyle = themeStyle,
                    onThemeChange = { newStyle ->
                        themeStyle = newStyle
                        saveThemeStyle(this, newStyle)
                    }
                )
            }
        }
    }
}

@Composable
fun TressetaApp(
    modifier: Modifier = Modifier,
    themeStyle: TresetaThemeStyle = TresetaThemeStyle.TRIESTINE,
    onThemeChange: (TresetaThemeStyle) -> Unit = {}
) {
    val rounds = rememberSaveable(saver = TressetaRoundsSaver) { mutableStateListOf() }
    var maxScore by rememberSaveable { mutableIntStateOf(41) }
    var roundToEditId by rememberSaveable { mutableStateOf<String?>(null) }
    var showVictoryScreen by rememberSaveable { mutableStateOf(false) }

    val roundToEdit = rounds.find { it.id == roundToEditId }

    val totalMi = rounds.sumOf { it.mi }
    val totalVi = rounds.sumOf { it.vi }
    val winnerResult = determineWinner(rounds, maxScore)

    if (showVictoryScreen && winnerResult != null) {
        TressetaVictoryScreen(
            modifier = modifier,
            winner = winnerResult.winner,
            totalMi = totalMi,
            totalVi = totalVi,
            tieBreakerReason = winnerResult.tieBreakerReason,
            onNewGame = {
                rounds.clear()
                roundToEditId = null
                showVictoryScreen = false
            },
            onContinueViewing = {
                showVictoryScreen = false
            }
        )
    } else {
        TressetaBlokScreen(
            modifier = modifier,
            rounds = rounds,
            maxScore = maxScore,
            onMaxScoreChange = { newMax ->
                maxScore = newMax
                if (determineWinner(rounds, newMax) != null) {
                    showVictoryScreen = true
                }
            },
            themeStyle = themeStyle,
            onThemeChange = onThemeChange,
            roundToEdit = roundToEdit,
            onEditRoundSelect = { roundToEditId = it.id },
            onCancelEdit = { roundToEditId = null },
            onDeleteRound = { round ->
                rounds.removeAll { it.id == round.id }
                roundToEditId = null
            },
            onSaveRound = { newRound ->
                val index = rounds.indexOfFirst { it.id == newRound.id }
                if (index != -1) {
                    rounds[index] = newRound
                } else {
                    rounds.add(newRound)
                }
                roundToEditId = null

                if (determineWinner(rounds, maxScore) != null) {
                    showVictoryScreen = true
                }
            },
            onResetGame = {
                rounds.clear()
                roundToEditId = null
            }
        )
    }
}

@Composable
fun TressetaBlokScreen(
    modifier: Modifier = Modifier,
    rounds: List<TressetaRound>,
    maxScore: Int,
    onMaxScoreChange: (Int) -> Unit,
    themeStyle: TresetaThemeStyle = TresetaThemeStyle.TRIESTINE,
    onThemeChange: (TresetaThemeStyle) -> Unit = {},
    roundToEdit: TressetaRound?,
    onEditRoundSelect: (TressetaRound) -> Unit,
    onCancelEdit: () -> Unit,
    onDeleteRound: (TressetaRound) -> Unit,
    onSaveRound: (TressetaRound) -> Unit,
    onResetGame: () -> Unit
) {
    val palette = LocalTresetaPalette.current

    var puntiMi by rememberSaveable(roundToEdit?.id) { mutableIntStateOf(roundToEdit?.puntiMi ?: 0) }
    var puntiVi by rememberSaveable(roundToEdit?.id) { mutableIntStateOf(roundToEdit?.puntiVi ?: 0) }

    var akuzaMi by rememberSaveable(roundToEdit?.id) { mutableIntStateOf(roundToEdit?.akuzaMi ?: 0) }
    var akuzaVi by rememberSaveable(roundToEdit?.id) { mutableIntStateOf(roundToEdit?.akuzaVi ?: 0) }

    var showResetConfirmDialog by rememberSaveable { mutableStateOf(false) }
    var showThemePickerDialog by rememberSaveable { mutableStateOf(false) }

    val isPuntiReady = (puntiMi + puntiVi) == 11
    val totalInputMi = puntiMi + akuzaMi
    val totalInputVi = puntiVi + akuzaVi

    val totalMi = rounds.sumOf { it.mi }
    val totalVi = rounds.sumOf { it.vi }
    val listState = rememberLazyListState()
    val density = LocalDensity.current

    fun incrementMi() {
        if (!isPuntiReady) {
            puntiMi = 1
            puntiVi = 10
        } else if (puntiMi < 11) {
            puntiMi += 1
            puntiVi = 11 - puntiMi
        }
    }

    fun decrementMi() {
        if (isPuntiReady && puntiMi > 0) {
            puntiMi -= 1
            puntiVi = 11 - puntiMi
        }
    }

    fun incrementVi() {
        if (!isPuntiReady) {
            puntiVi = 1
            puntiMi = 10
        } else if (puntiVi < 11) {
            puntiVi += 1
            puntiMi = 11 - puntiVi
        }
    }

    fun decrementVi() {
        if (isPuntiReady && puntiVi > 0) {
            puntiVi -= 1
            puntiMi = 11 - puntiVi
        }
    }

    if (showThemePickerDialog) {
        ThemePickerDialog(
            currentTheme = themeStyle,
            onSelectTheme = { selected ->
                onThemeChange(selected)
                showThemePickerDialog = false
            },
            onDismiss = { showThemePickerDialog = false }
        )
    }

    if (showResetConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showResetConfirmDialog = false },
            containerColor = palette.cardSurface,
            titleContentColor = palette.cardInk,
            textContentColor = palette.cardInkMuted,
            shape = RoundedCornerShape(16.dp),
            icon = {
                DanariRosette(modifier = Modifier.size(34.dp))
            },
            title = {
                Text(
                    text = "Nova partija?",
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "Jeste li sigurni da želite obrisati sve upisane runde iz bloka?",
                    textAlign = TextAlign.Center
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showResetConfirmDialog = false
                        puntiMi = 0
                        puntiVi = 0
                        akuzaMi = 0
                        akuzaVi = 0
                        onResetGame()
                    }
                ) {
                    Text(
                        text = "Obriši sve",
                        color = palette.teamViAccent,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirmDialog = false }) {
                    Text(
                        text = "Odustani",
                        color = palette.teamMiDark,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        )
    }

    TriestineTableBackground(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top Bar: Segmented Target Pill (Do 31 | Do 41) + Round Counter + Theme & Reset Buttons
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = palette.traySurface,
                    border = BorderStroke(1.dp, palette.trayBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(3.dp),
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        listOf(31, 41).forEach { target ->
                            val selected = maxScore == target
                            Surface(
                                onClick = { onMaxScoreChange(target) },
                                shape = RoundedCornerShape(16.dp),
                                color = if (selected) palette.goldAccent else Color.Transparent,
                                modifier = Modifier.height(30.dp)
                            ) {
                                Box(
                                    modifier = Modifier.padding(horizontal = 14.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "Do $target",
                                        color = if (selected) palette.cardInk else palette.cardSurface,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }
                    }
                }

                if (rounds.isNotEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = palette.traySurface.copy(alpha = 0.85f),
                        border = BorderStroke(1.dp, palette.goldAccent.copy(alpha = 0.35f))
                    ) {
                        Text(
                            text = "Runda ${rounds.size}",
                            color = palette.goldAccent,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        onClick = { showThemePickerDialog = true },
                        shape = CircleShape,
                        color = palette.traySurface,
                        border = BorderStroke(1.dp, palette.goldAccent.copy(alpha = 0.55f)),
                        modifier = Modifier.size(36.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            DanariRosette(modifier = Modifier.size(22.dp))
                        }
                    }

                    Surface(
                        onClick = {
                            if (rounds.isNotEmpty()) {
                                showResetConfirmDialog = true
                            } else {
                                puntiMi = 0
                                puntiVi = 0
                                akuzaMi = 0
                                akuzaVi = 0
                            }
                        },
                        shape = CircleShape,
                        color = palette.traySurface,
                        border = BorderStroke(1.dp, palette.goldAccent.copy(alpha = 0.55f)),
                        modifier = Modifier.size(36.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            TriestineRefreshIcon(
                                tint = palette.cardSurface,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            // ==========================================
            // PLAYING-CARD SCOREPAD
            // ==========================================
            TriestineCardSurface(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                cornerRadius = 14.dp,
                cornerIndex = "$maxScore",
                fillHeight = true
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CardBannerRibbon(
                        text = "TRESETTE",
                        showRosettes = true,
                        modifier = Modifier.padding(bottom = 10.dp)
                    )

                    // Framed Score Table with continuous center rule
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(4.dp))
                            .border(1.5.dp, palette.cardOuterBorder, RoundedCornerShape(4.dp))
                    ) {
                        Column(modifier = Modifier.fillMaxSize()) {
                            // Header: Mi | Vi
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(40.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .background(palette.teamMiSoft),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "Mi",
                                        fontSize = 22.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.Serif,
                                        color = palette.teamMiDark
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .background(palette.teamViSoft),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "Vi",
                                        fontSize = 22.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.Serif,
                                        color = palette.teamViDark
                                    )
                                }
                            }

                            HorizontalDivider(thickness = 1.5.dp, color = palette.cardOuterBorder)

                            // Scrollable Round Rows
                            BoxWithConstraints(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                            ) {
                                val rowHeight = with(density) { maxOf(38.dp, 34.sp.toDp()) }
                                val dividerHeight = 1.dp
                                val minVisibleRows = (maxHeight / (rowHeight + dividerHeight))
                                    .toInt()
                                    .coerceAtLeast(1)
                                val totalRowsToDraw = maxOf(rounds.size, minVisibleRows)

                                LaunchedEffect(rounds.size, minVisibleRows) {
                                    if (rounds.size > minVisibleRows) {
                                        listState.animateScrollToItem(rounds.size - 1)
                                    } else if (rounds.isNotEmpty()) {
                                        listState.scrollToItem(0)
                                    }
                                }

                                LazyColumn(
                                    state = listState,
                                    userScrollEnabled = rounds.size > minVisibleRows,
                                    modifier = Modifier.fillMaxSize()
                                ) {
                                    items(totalRowsToDraw) { index ->
                                        val round = rounds.getOrNull(index)
                                        val isEditingThis = round != null && round.id == roundToEdit?.id

                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(rowHeight)
                                                .background(
                                                    if (isEditingThis) palette.goldSoft else Color.Transparent
                                                )
                                                .clickable(enabled = round != null) {
                                                    if (round != null) onEditRoundSelect(round)
                                                }
                                        ) {
                                            if (isEditingThis) {
                                                Box(
                                                    modifier = Modifier
                                                        .align(Alignment.CenterStart)
                                                        .fillMaxHeight()
                                                        .width(3.dp)
                                                        .background(palette.goldAccent)
                                                )
                                                Box(
                                                    modifier = Modifier
                                                        .align(Alignment.CenterEnd)
                                                        .fillMaxHeight()
                                                        .width(3.dp)
                                                        .background(palette.goldAccent)
                                                )
                                            }

                                            Row(
                                                modifier = Modifier.fillMaxSize(),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                // MI Column
                                                Box(
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .fillMaxHeight()
                                                        .padding(horizontal = 8.dp),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    if (round != null) {
                                                        Text(
                                                            text = "${index + 1}",
                                                            fontSize = 11.sp,
                                                            fontFamily = FontFamily.Serif,
                                                            color = palette.cardInkMuted,
                                                            modifier = Modifier.align(Alignment.CenterStart)
                                                        )
                                                        RoundScoreCell(
                                                            punti = round.puntiMi,
                                                            akuza = round.akuzaMi
                                                        )
                                                    }
                                                }

                                                // VI Column
                                                Box(
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .fillMaxHeight()
                                                        .padding(horizontal = 8.dp),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    if (round != null) {
                                                        RoundScoreCell(
                                                            punti = round.puntiVi,
                                                            akuza = round.akuzaVi
                                                        )
                                                    }
                                                }
                                            }
                                        }

                                        HorizontalDivider(
                                            thickness = dividerHeight,
                                            color = palette.ruleLineInk
                                        )
                                    }
                                }
                            }

                            // Totals Footer + Target Progress Bars
                            HorizontalDivider(thickness = 1.5.dp, color = palette.cardOuterBorder)
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(palette.cardPaperWarm)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(44.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    TotalScoreCell(
                                        score = totalMi,
                                        textColor = palette.teamMiDark,
                                        isLeading = totalMi > totalVi,
                                        modifier = Modifier.weight(1f)
                                    )
                                    TotalScoreCell(
                                        score = totalVi,
                                        textColor = palette.teamViDark,
                                        isLeading = totalVi > totalMi,
                                        modifier = Modifier.weight(1f)
                                    )
                                }

                                // Twin target progress strips
                                val miProgress = (totalMi.toFloat() / maxScore).coerceIn(0f, 1f)
                                val viProgress = (totalVi.toFloat() / maxScore).coerceIn(0f, 1f)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(3.5.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxHeight()
                                            .background(palette.teamMiSoft)
                                    ) {
                                        if (miProgress > 0f) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxHeight()
                                                    .fillMaxWidth(miProgress)
                                                    .background(palette.teamMiAccent)
                                            )
                                        }
                                    }
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxHeight()
                                            .background(palette.teamViSoft)
                                    ) {
                                        if (viProgress > 0f) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxHeight()
                                                    .fillMaxWidth(viProgress)
                                                    .background(palette.teamViAccent)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Continuous center rule from top to bottom of table
                        Box(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .fillMaxHeight()
                                .width(1.5.dp)
                                .background(palette.cardOuterBorder)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // ==========================================
            // ROUND INPUT CONSOLE (11 PUNTI + AKUŽA)
            // ==========================================
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = palette.traySurface,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, palette.goldAccent.copy(alpha = 0.4f)),
                shadowElevation = 6.dp
            ) {
                Column(
                    modifier = Modifier.padding(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (roundToEdit != null) {
                        val roundNumber = rounds.indexOfFirst { it.id == roundToEdit.id } + 1
                        Surface(
                            color = palette.goldSoft,
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(1.dp, palette.goldDeep),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp)
                        ) {
                            Text(
                                text = "Uređivanje runde #$roundNumber",
                                color = palette.cardInk,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(vertical = 4.dp)
                            )
                        }
                    }

                    // 11-Punti visual split bar / hint
                    if (isPuntiReady) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp)
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(palette.trayBorder)
                        ) {
                            if (puntiMi > 0) {
                                Box(
                                    modifier = Modifier
                                        .weight(puntiMi.toFloat())
                                        .fillMaxHeight()
                                        .background(palette.teamMiAccent)
                                )
                            }
                            if (puntiVi > 0) {
                                Box(
                                    modifier = Modifier
                                        .weight(puntiVi.toFloat())
                                        .fillMaxHeight()
                                        .background(palette.teamViAccent)
                                )
                            }
                        }
                    } else {
                        Text(
                            text = "Punti (zbroj 11)",
                            color = palette.cardSurface.copy(alpha = 0.7f),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(bottom = 6.dp)
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        TeamScoreInputColumn(
                            label = "MI",
                            accentColor = palette.teamMiAccent,
                            totalScore = totalInputMi,
                            puntiScore = puntiMi,
                            akuzaScore = akuzaMi,
                            minusEnabled = isPuntiReady && puntiMi > 0,
                            plusEnabled = !isPuntiReady || puntiMi < 11,
                            onMinus = { decrementMi() },
                            onPlusOne = { incrementMi() },
                            onPlusThree = { akuzaMi += 3 },
                            onPlusFour = { akuzaMi += 4 },
                            onResetAkuza = { akuzaMi = 0 },
                            modifier = Modifier.weight(1f)
                        )

                        TeamScoreInputColumn(
                            label = "VI",
                            accentColor = palette.teamViAccent,
                            totalScore = totalInputVi,
                            puntiScore = puntiVi,
                            akuzaScore = akuzaVi,
                            minusEnabled = isPuntiReady && puntiVi > 0,
                            plusEnabled = !isPuntiReady || puntiVi < 11,
                            onMinus = { decrementVi() },
                            onPlusOne = { incrementVi() },
                            onPlusThree = { akuzaVi += 3 },
                            onPlusFour = { akuzaVi += 4 },
                            onResetAkuza = { akuzaVi = 0 },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Action Buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (roundToEdit != null) {
                            OutlinedButton(
                                onClick = onCancelEdit,
                                border = BorderStroke(1.dp, palette.cardSurface.copy(alpha = 0.75f)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = palette.cardSurface),
                                contentPadding = PaddingValues(horizontal = 6.dp),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(42.dp)
                            ) {
                                Text(
                                    text = "Odustani",
                                    maxLines = 1,
                                    softWrap = false,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Button(
                                onClick = { onDeleteRound(roundToEdit) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = palette.teamViAccent,
                                    contentColor = CardWhitePure
                                ),
                                contentPadding = PaddingValues(horizontal = 6.dp),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(0.9f)
                                    .height(42.dp)
                            ) {
                                Text(
                                    text = "Obriši",
                                    maxLines = 1,
                                    softWrap = false,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        } else {
                            OutlinedButton(
                                onClick = {
                                    puntiMi = 0
                                    puntiVi = 0
                                    akuzaMi = 0
                                    akuzaVi = 0
                                },
                                border = BorderStroke(1.dp, palette.cardSurface.copy(alpha = 0.65f)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = palette.cardSurface),
                                contentPadding = PaddingValues(horizontal = 8.dp),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(0.42f)
                                    .height(44.dp)
                            ) {
                                Text(
                                    text = "0 : 0",
                                    maxLines = 1,
                                    softWrap = false,
                                    fontWeight = FontWeight.SemiBold,
                                    style = TextStyle(fontFeatureSettings = "tnum")
                                )
                            }
                        }

                        Button(
                            onClick = {
                                if (isPuntiReady) {
                                    onSaveRound(
                                        TressetaRound(
                                            id = roundToEdit?.id ?: UUID.randomUUID().toString(),
                                            puntiMi = puntiMi,
                                            puntiVi = puntiVi,
                                            akuzaMi = akuzaMi,
                                            akuzaVi = akuzaVi
                                        )
                                    )
                                    puntiMi = 0
                                    puntiVi = 0
                                    akuzaMi = 0
                                    akuzaVi = 0
                                }
                            },
                            enabled = isPuntiReady,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = palette.goldAccent,
                                contentColor = palette.cardInk,
                                disabledContainerColor = palette.trayBorder.copy(alpha = 0.65f),
                                disabledContentColor = palette.cardSurface.copy(alpha = 0.45f)
                            ),
                            contentPadding = PaddingValues(horizontal = 8.dp),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(if (roundToEdit != null) 1.1f else 1f)
                                .height(if (roundToEdit != null) 42.dp else 44.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                if (isPuntiReady && roundToEdit == null) {
                                    DanariRosette(modifier = Modifier.size(18.dp))
                                }
                                Text(
                                    text = if (roundToEdit != null) "Ažuriraj" else "Upiši u blok",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = if (roundToEdit != null) 14.sp else 16.sp,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ThemePickerDialog(
    currentTheme: TresetaThemeStyle,
    onSelectTheme: (TresetaThemeStyle) -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalTresetaPalette.current

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.cardSurface,
        titleContentColor = palette.cardInk,
        textContentColor = palette.cardInkMuted,
        shape = RoundedCornerShape(16.dp),
        title = {
            Text(
                text = "Odaberi temu",
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                TresetaThemeStyle.entries.forEach { style ->
                    val isSelected = style == currentTheme
                    val optionPalette = when (style) {
                        TresetaThemeStyle.TRIESTINE -> TriestineNavyPalette
                        TresetaThemeStyle.EMERALD -> EmeraldFeltPalette
                    }
                    val borderStroke = if (isSelected) {
                        BorderStroke(2.dp, palette.goldDeep)
                    } else {
                        BorderStroke(1.dp, palette.ruleLineInk)
                    }

                    Surface(
                        onClick = { onSelectTheme(style) },
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) palette.goldSoft.copy(alpha = 0.55f) else palette.cardPaperWarm,
                        border = borderStroke,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            DanariRosette(
                                modifier = Modifier.size(34.dp),
                                primaryColor = optionPalette.teamMiAccent,
                                goldColor = optionPalette.goldAccent,
                                flipHalves = style == TresetaThemeStyle.EMERALD
                            )

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = style.displayName,
                                    fontFamily = FontFamily.Serif,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = palette.cardInk
                                )
                                Text(
                                    text = style.subtitle,
                                    fontSize = 12.sp,
                                    color = palette.cardInkMuted
                                )
                                Spacer(modifier = Modifier.height(5.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                    listOf(
                                        optionPalette.teamMiAccent,
                                        optionPalette.teamViAccent,
                                        optionPalette.goldAccent
                                    ).forEach { swatch ->
                                        Box(
                                            modifier = Modifier
                                                .size(10.dp)
                                                .background(swatch, CircleShape)
                                                .border(0.7.dp, optionPalette.cardInk, CircleShape)
                                        )
                                    }
                                }
                            }

                            if (isSelected) {
                                Box(
                                    modifier = Modifier
                                        .size(22.dp)
                                        .background(palette.goldAccent, CircleShape)
                                        .border(1.dp, palette.goldDeep, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "✓",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = palette.cardInk
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = "Zatvori",
                    color = palette.teamMiDark,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    )
}

@Composable
private fun RoundScoreCell(
    punti: Int,
    akuza: Int
) {
    val palette = LocalTresetaPalette.current

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Text(
            text = "$punti",
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold,
            color = palette.cardInk,
            maxLines = 1,
            softWrap = false,
            style = TextStyle(fontFeatureSettings = "tnum")
        )
        if (akuza > 0) {
            Surface(
                color = palette.goldSoft,
                shape = RoundedCornerShape(4.dp),
                border = BorderStroke(1.dp, palette.goldDeep)
            ) {
                Text(
                    text = "+$akuza",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = palette.cardInk,
                    maxLines = 1,
                    softWrap = false,
                    style = TextStyle(fontFeatureSettings = "tnum"),
                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                )
            }
        }
    }
}

@Composable
private fun TotalScoreCell(
    score: Int,
    textColor: Color,
    isLeading: Boolean,
    modifier: Modifier = Modifier
) {
    val palette = LocalTresetaPalette.current

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (isLeading) {
            Box(
                modifier = Modifier
                    .padding(end = 6.dp)
                    .size(8.dp)
                    .background(palette.goldAccent, CircleShape)
                    .border(1.dp, palette.cardInk, CircleShape)
            )
        }
        Text(
            text = "$score",
            fontSize = 24.sp,
            fontWeight = FontWeight.ExtraBold,
            color = textColor,
            maxLines = 1,
            softWrap = false,
            style = TextStyle(fontFeatureSettings = "tnum")
        )
    }
}

@Composable
fun TeamScoreInputColumn(
    label: String,
    accentColor: Color,
    totalScore: Int,
    puntiScore: Int,
    akuzaScore: Int,
    minusEnabled: Boolean,
    plusEnabled: Boolean,
    onMinus: () -> Unit,
    onPlusOne: () -> Unit,
    onPlusThree: () -> Unit,
    onPlusFour: () -> Unit,
    onResetAkuza: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalTresetaPalette.current

    Surface(
        modifier = modifier,
        color = palette.cardTileSurface,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.2.dp, accentColor)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            // Team card header strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(accentColor)
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = label,
                    color = CardWhitePure,
                    fontFamily = FontFamily.Serif,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "$totalScore",
                    color = CardWhitePure,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.ExtraBold,
                    style = TextStyle(fontFeatureSettings = "tnum")
                )
            }

            Column(
                modifier = Modifier.padding(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (akuzaScore > 0) {
                    Surface(
                        color = palette.goldSoft,
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(1.dp, palette.goldDeep),
                        modifier = Modifier
                            .padding(bottom = 6.dp)
                            .clickable { onResetAkuza() }
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "$puntiScore + $akuzaScore akuža",
                                color = palette.cardInk,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false,
                                style = TextStyle(fontFeatureSettings = "tnum")
                            )
                            Text(
                                text = "✕",
                                color = palette.teamViDark,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                } else {
                    Text(
                        text = "Punti: $puntiScore",
                        color = palette.cardInkMuted,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        style = TextStyle(fontFeatureSettings = "tnum"),
                        modifier = Modifier.padding(top = 2.dp, bottom = 7.dp)
                    )
                }

                // Row 1: -1 and +1 (linked to 11 punti)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ScoreStepButton(
                        text = "-1",
                        onClick = onMinus,
                        enabled = minusEnabled,
                        containerColor = accentColor,
                        contentColor = CardWhitePure,
                        modifier = Modifier
                            .weight(1f)
                            .height(38.dp)
                    )
                    ScoreStepButton(
                        text = "+1",
                        onClick = onPlusOne,
                        enabled = plusEnabled,
                        containerColor = accentColor,
                        contentColor = CardWhitePure,
                        modifier = Modifier
                            .weight(1f)
                            .height(38.dp)
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Row 2: +3 and +4 (Akuža)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ScoreStepButton(
                        text = "+3",
                        onClick = onPlusThree,
                        containerColor = palette.goldAccent,
                        contentColor = palette.cardInk,
                        border = BorderStroke(1.dp, palette.goldDeep),
                        modifier = Modifier
                            .weight(1f)
                            .height(36.dp)
                    )
                    ScoreStepButton(
                        text = "+4",
                        onClick = onPlusFour,
                        containerColor = palette.goldAccent,
                        contentColor = palette.cardInk,
                        border = BorderStroke(1.dp, palette.goldDeep),
                        modifier = Modifier
                            .weight(1f)
                            .height(36.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun ScoreStepButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    containerColor: Color = LocalTresetaPalette.current.teamMiAccent,
    contentColor: Color = CardWhitePure,
    border: BorderStroke? = null
) {
    val palette = LocalTresetaPalette.current

    Button(
        onClick = onClick,
        enabled = enabled,
        contentPadding = PaddingValues(0.dp),
        shape = RoundedCornerShape(7.dp),
        border = if (enabled) border else BorderStroke(1.dp, palette.ruleLineInk),
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor,
            disabledContainerColor = palette.cardPaperWarm,
            disabledContentColor = palette.cardInkMuted.copy(alpha = 0.55f)
        ),
        modifier = modifier
    ) {
        Text(
            text = text,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            style = TextStyle(fontFeatureSettings = "tnum")
        )
    }
}

@Composable
fun TressetaVictoryScreen(
    winner: Int,
    totalMi: Int,
    totalVi: Int,
    tieBreakerReason: String? = null,
    onNewGame: () -> Unit,
    onContinueViewing: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalTresetaPalette.current
    val winnerText = if (winner == 1) "Pobjednik je MI!" else "Pobjednik je VI!"
    val winnerColor = if (winner == 1) palette.teamMiDark else palette.teamViDark

    TriestineTableBackground(modifier = modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(20.dp),
            contentAlignment = Alignment.Center
        ) {
            TriestineCardSurface(
                cornerRadius = 18.dp,
                cornerIndex = "1",
                fillHeight = false,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 24.dp, vertical = 22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    TriestineFiligreeOrnament(
                        modifier = Modifier
                            .fillMaxWidth(0.86f)
                            .height(34.dp)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    AceOfDanariSeal(modifier = Modifier.size(96.dp))

                    Spacer(modifier = Modifier.height(14.dp))

                    CardBannerRibbon(
                        text = "KRAJ PARTIJE",
                        showRosettes = false
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = winnerText,
                        fontSize = 24.sp,
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Bold,
                        color = winnerColor,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Framed final score plaque
                    Surface(
                        color = palette.cardPaperWarm,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.2.dp, palette.cardOuterBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "MI",
                                    fontFamily = FontFamily.Serif,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.teamMiDark
                                )
                                Text(
                                    text = "$totalMi",
                                    fontSize = 32.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = palette.teamMiDark,
                                    style = TextStyle(fontFeatureSettings = "tnum")
                                )
                            }

                            DanariRosette(modifier = Modifier.size(28.dp))

                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "VI",
                                    fontFamily = FontFamily.Serif,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.teamViDark
                                )
                                Text(
                                    text = "$totalVi",
                                    fontSize = 32.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = palette.teamViDark,
                                    style = TextStyle(fontFeatureSettings = "tnum")
                                )
                            }
                        }
                    }

                    if (tieBreakerReason != null) {
                        Spacer(modifier = Modifier.height(14.dp))
                        Surface(
                            color = palette.goldSoft,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, palette.goldDeep),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = tieBreakerReason,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = palette.cardInk,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Button(
                        onClick = onNewGame,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, palette.goldDeep),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.goldAccent,
                            contentColor = palette.cardInk
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Text(
                            text = "Nova igra",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedButton(
                        onClick = onContinueViewing,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.2.dp, palette.cardOuterBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                    ) {
                        Text(
                            text = "Povratak na blok",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = palette.cardInk
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    TriestineFiligreeOrnament(
                        flipVertical = true,
                        modifier = Modifier
                            .fillMaxWidth(0.72f)
                            .height(26.dp)
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun TressetaPreview() {
    TresetaTheme {
        TressetaApp()
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun TressetaMidGamePreview() {
    val sampleRounds = listOf(
        TressetaRound(id = "r1", puntiMi = 7, puntiVi = 4, akuzaMi = 3, akuzaVi = 0),
        TressetaRound(id = "r2", puntiMi = 3, puntiVi = 8, akuzaMi = 0, akuzaVi = 4),
        TressetaRound(id = "r3", puntiMi = 6, puntiVi = 5, akuzaMi = 0, akuzaVi = 0),
        TressetaRound(id = "r4", puntiMi = 9, puntiVi = 2, akuzaMi = 4, akuzaVi = 0)
    )
    TresetaTheme {
        TressetaBlokScreen(
            rounds = sampleRounds,
            maxScore = 41,
            onMaxScoreChange = {},
            roundToEdit = sampleRounds[2],
            onEditRoundSelect = {},
            onCancelEdit = {},
            onDeleteRound = {},
            onSaveRound = {},
            onResetGame = {}
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun TressetaVictoryPreview() {
    TresetaTheme {
        TressetaVictoryScreen(
            winner = 1,
            totalMi = 41,
            totalVi = 41,
            tieBreakerReason = "Izjednačeno (41 : 41) — pobjeda zbog više punata u zadnjoj rundi (8 : 3)",
            onNewGame = {},
            onContinueViewing = {}
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun TressetaEmeraldMidGamePreview() {
    val sampleRounds = listOf(
        TressetaRound(id = "r1", puntiMi = 8, puntiVi = 3, akuzaMi = 3, akuzaVi = 0),
        TressetaRound(id = "r2", puntiMi = 4, puntiVi = 7, akuzaMi = 0, akuzaVi = 4),
        TressetaRound(id = "r3", puntiMi = 6, puntiVi = 5, akuzaMi = 0, akuzaVi = 0)
    )
    TresetaTheme(themeStyle = TresetaThemeStyle.EMERALD) {
        TressetaBlokScreen(
            rounds = sampleRounds,
            maxScore = 41,
            onMaxScoreChange = {},
            themeStyle = TresetaThemeStyle.EMERALD,
            roundToEdit = null,
            onEditRoundSelect = {},
            onCancelEdit = {},
            onDeleteRound = {},
            onSaveRound = {},
            onResetGame = {}
        )
    }
}
