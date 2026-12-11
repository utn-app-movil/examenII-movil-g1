package cr.ac.utn.examenI.data.remote.catalog

data class ExchangeRateDto(val code: String = "", val name: String = "", val rate: Double = 0.0)
data class CurrencyDto(val code: String = "", val name: String = "", val symbol: String = "", val dailyLimit: Double = 0.0)
data class BankDto(val code: String = "", val name: String = "")

data class ExchCatalogDto(
    val exchangeRates: List<ExchangeRateDto>? = null,
    val currencies: List<CurrencyDto>? = null,
    val banks: List<BankDto>? = null
)
