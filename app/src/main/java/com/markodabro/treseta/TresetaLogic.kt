package com.markodabro.treseta

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.snapshots.SnapshotStateList
import java.util.UUID

/**
 * Single round of Trešeta / Tresette with game points (sum must equal 11)
 * and optional bonus points (akuza).
 */
data class TressetaRound(
    val id: String = UUID.randomUUID().toString(),
    val puntiMi: Int,
    val puntiVi: Int,
    val akuzaMi: Int = 0,
    val akuzaVi: Int = 0
) {
    val mi: Int get() = puntiMi + akuzaMi
    val vi: Int get() = puntiVi + akuzaVi
}

/**
 * Outcome returned once at least one team reaches or exceeds the target score.
 */
data class WinnerResult(
    val winner: Int, // 1 = MI, 2 = VI
    val tieBreakerReason: String? = null
)

/**
 * Determines the match winner once either team reaches [maxScore].
 * Ties are resolved by total points in the last round, then by game points (punti)
 * in the last round.
 */
fun determineWinner(rounds: List<TressetaRound>, maxScore: Int): WinnerResult? {
    if (rounds.isEmpty()) return null
    val totalMi = rounds.sumOf { it.mi }
    val totalVi = rounds.sumOf { it.vi }

    if (totalMi < maxScore && totalVi < maxScore) return null

    return when {
        totalMi > totalVi -> WinnerResult(winner = 1)
        totalVi > totalMi -> WinnerResult(winner = 2)
        else -> {
            val lastRound = rounds.last()
            if (lastRound.mi != lastRound.vi) {
                val winTeam = if (lastRound.mi > lastRound.vi) 1 else 2
                WinnerResult(
                    winner = winTeam,
                    tieBreakerReason = "Izjednačeno ($totalMi : $totalVi) — pobjeda zbog više punata u zadnjoj rundi (${lastRound.mi} : ${lastRound.vi})"
                )
            } else {
                val winTeam = if (lastRound.puntiMi > lastRound.puntiVi) 1 else 2
                WinnerResult(
                    winner = winTeam,
                    tieBreakerReason = "Izjednačeno ($totalMi : $totalVi) — pobjeda zbog više punata iz igre u zadnjoj rundi (${lastRound.puntiMi} : ${lastRound.puntiVi})"
                )
            }
        }
    }
}

val TressetaRoundsSaver = listSaver<SnapshotStateList<TressetaRound>, Any>(
    save = { list ->
        list.flatMap { listOf(it.id, it.puntiMi, it.puntiVi, it.akuzaMi, it.akuzaVi) }
    },
    restore = { flat ->
        val restored = mutableStateListOf<TressetaRound>()
        for (i in flat.indices step 5) {
            restored.add(
                TressetaRound(
                    id = flat[i] as String,
                    puntiMi = flat[i + 1] as Int,
                    puntiVi = flat[i + 2] as Int,
                    akuzaMi = flat[i + 3] as Int,
                    akuzaVi = flat[i + 4] as Int
                )
            )
        }
        restored
    }
)
