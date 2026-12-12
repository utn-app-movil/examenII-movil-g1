package cr.ac.utn.examenI.domain.model

sealed class BidAmountResult {
    object Valid : BidAmountResult()
    data class NotHigherThanPrevious(val previousMax: Double) : BidAmountResult()
    data class BelowMinimumIncrement(val minimumRequired: Double) : BidAmountResult()
}
