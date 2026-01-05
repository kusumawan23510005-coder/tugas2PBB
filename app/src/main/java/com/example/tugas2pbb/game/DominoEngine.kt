package com.example.tugas2pbb.game

class DominoEngine {

    val deck = mutableListOf<DominoTile>()
    val playerHand = mutableListOf<DominoTile>()
    val botHand = mutableListOf<DominoTile>()
    val tableCards = mutableListOf<DominoTile>()

    var leftEnd: Int = -1
    var rightEnd: Int = -1

    fun generateDeck() {
        deck.clear()
        for (i in 0..6) {
            for (j in i..6) {
                deck.add(DominoTile(i, j))
            }
        }
    }

    fun shuffleAndDeal() {
        deck.shuffle()
        playerHand.clear()
        botHand.clear()
        tableCards.clear()

        // Bagi 7 kartu
        for (i in 0 until 7) {
            playerHand.add(deck.removeAt(0))
            botHand.add(deck.removeAt(0))
        }

        leftEnd = -1
        rightEnd = -1
    }

    fun isValidMove(card: DominoTile): Boolean {
        if (tableCards.isEmpty()) return true
        return card.top == leftEnd || card.bottom == leftEnd ||
                card.top == rightEnd || card.bottom == rightEnd
    }

    fun playCard(hand: MutableList<DominoTile>, cardIndex: Int): Boolean {
        val card = hand[cardIndex]

        if (tableCards.isEmpty()) {
            tableCards.add(card)
            leftEnd = card.top
            rightEnd = card.bottom
            hand.removeAt(cardIndex)
            return true
        }

        if (card.bottom == leftEnd) {
            tableCards.add(0, card)
            leftEnd = card.top
            hand.removeAt(cardIndex)
            return true
        }
        else if (card.top == leftEnd) {
            val flipped = card.flip()
            tableCards.add(0, flipped)
            leftEnd = flipped.top
            hand.removeAt(cardIndex)
            return true
        }
        else if (card.top == rightEnd) {
            tableCards.add(card)
            rightEnd = card.bottom
            hand.removeAt(cardIndex)
            return true
        }
        else if (card.bottom == rightEnd) {
            val flipped = card.flip()
            tableCards.add(flipped)
            rightEnd = flipped.bottom
            hand.removeAt(cardIndex)
            return true
        }

        return false
    }

    fun getBotMoveIndex(): Int {
        for (i in botHand.indices) {
            if (isValidMove(botHand[i])) {
                return i
            }
        }
        return -1
    }

    // --- FUNGSI BARU: HITUNG SISA BALAK/TITIK ---
    // Dipakai kalau terjadi Deadlock (Sama-sama lewat)
    fun calculateHandPoints(hand: List<DominoTile>): Int {
        var total = 0
        for (card in hand) {
            total += (card.top + card.bottom)
        }
        return total
    }
}