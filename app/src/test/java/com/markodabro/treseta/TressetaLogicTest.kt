package com.markodabro.treseta

import com.markodabro.treseta.ui.theme.TresetaThemeStyle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TressetaLogicTest {

    @Test
    fun roundTotalsIncludeAkuza() {
        val round = TressetaRound(puntiMi = 7, puntiVi = 4, akuzaMi = 3, akuzaVi = 4)
        assertEquals(10, round.mi)
        assertEquals(8, round.vi)
    }

    @Test
    fun determineWinnerReturnsNullWhenEmpty() {
        assertNull(determineWinner(emptyList(), 41))
    }

    @Test
    fun determineWinnerReturnsNullBelowMaxScore() {
        val rounds31 = listOf(
            TressetaRound(puntiMi = 8, puntiVi = 3, akuzaMi = 3, akuzaVi = 0),
            TressetaRound(puntiMi = 7, puntiVi = 4, akuzaMi = 0, akuzaVi = 3)
        )
        assertNull(determineWinner(rounds31, 31))

        val rounds41 = listOf(
            TressetaRound(puntiMi = 11, puntiVi = 0, akuzaMi = 4, akuzaVi = 0),
            TressetaRound(puntiMi = 10, puntiVi = 1, akuzaMi = 4, akuzaVi = 0),
            TressetaRound(puntiMi = 8, puntiVi = 3, akuzaMi = 0, akuzaVi = 0)
        )
        assertNull(determineWinner(rounds41, 41))
    }

    @Test
    fun determineWinnerDetectsMiAndViWin() {
        val miWins = listOf(
            TressetaRound(puntiMi = 10, puntiVi = 1, akuzaMi = 4, akuzaVi = 0),
            TressetaRound(puntiMi = 10, puntiVi = 1, akuzaMi = 4, akuzaVi = 0),
            TressetaRound(puntiMi = 6, puntiVi = 5, akuzaMi = 0, akuzaVi = 0)
        )
        val miResult = determineWinner(miWins, 31)
        assertEquals(1, miResult?.winner)
        assertNull(miResult?.tieBreakerReason)

        val viWins = listOf(
            TressetaRound(puntiMi = 2, puntiVi = 9, akuzaMi = 0, akuzaVi = 4),
            TressetaRound(puntiMi = 3, puntiVi = 8, akuzaMi = 0, akuzaVi = 4),
            TressetaRound(puntiMi = 4, puntiVi = 7, akuzaMi = 0, akuzaVi = 0)
        )
        val viResult = determineWinner(viWins, 31)
        assertEquals(2, viResult?.winner)
        assertNull(viResult?.tieBreakerReason)
    }

    @Test
    fun determineWinnerBreaksTieByLastRoundTotal() {
        val rounds = listOf(
            TressetaRound(puntiMi = 11, puntiVi = 0, akuzaMi = 4, akuzaVi = 0), // 15 : 0
            TressetaRound(puntiMi = 0, puntiVi = 11, akuzaMi = 0, akuzaVi = 4), // 15 : 15
            TressetaRound(puntiMi = 11, puntiVi = 0, akuzaMi = 4, akuzaVi = 0), // 30 : 15
            TressetaRound(puntiMi = 1, puntiVi = 10, akuzaMi = 0, akuzaVi = 6)  // 31 : 31
        )
        val result = determineWinner(rounds, 31)
        assertEquals(2, result?.winner)
        assertEquals(
            "Izjednačeno (31 : 31) — pobjeda zbog više punata u zadnjoj rundi (1 : 16)",
            result?.tieBreakerReason
        )
    }

    @Test
    fun determineWinnerBreaksEqualLastRoundTotalByGamePunti() {
        val rounds = listOf(
            TressetaRound(puntiMi = 11, puntiVi = 0, akuzaMi = 3, akuzaVi = 0), // 14 : 0
            TressetaRound(puntiMi = 0, puntiVi = 11, akuzaMi = 0, akuzaVi = 3), // 14 : 14
            TressetaRound(puntiMi = 9, puntiVi = 2, akuzaMi = 0, akuzaVi = 7),  // 23 : 23
            TressetaRound(puntiMi = 8, puntiVi = 3, akuzaMi = 0, akuzaVi = 5)   // 31 : 31, last round 8:8, punti 8:3
        )
        val result = determineWinner(rounds, 31)
        assertEquals(1, result?.winner)
        assertEquals(
            "Izjednačeno (31 : 31) — pobjeda zbog više punata iz igre u zadnjoj rundi (8 : 3)",
            result?.tieBreakerReason
        )
    }

    @Test
    fun themeStyleResolvesFromStorageKeyWithTriestineFallback() {
        assertEquals(TresetaThemeStyle.TRIESTINE, TresetaThemeStyle.fromStorageKey("triestine"))
        assertEquals(TresetaThemeStyle.EMERALD, TresetaThemeStyle.fromStorageKey("emerald"))
        assertEquals(TresetaThemeStyle.TRIESTINE, TresetaThemeStyle.fromStorageKey(null))
        assertEquals(TresetaThemeStyle.TRIESTINE, TresetaThemeStyle.fromStorageKey("unknown"))
    }
}
