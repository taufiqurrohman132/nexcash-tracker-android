package com.example.nexcashapplication.feature.account.presentation.addedit.form.catalog

import androidx.compose.ui.graphics.Color
import com.example.nexcashapplication.feature.account.domain.model.TypeAccount
import com.example.nexcashapplication.feature.account.presentation.addedit.form.model.AccountProviderUiModel


object ProviderCatalog {

    private val bankProviders = listOf(
        AccountProviderUiModel("bca", "BCA", TypeAccount.BANK, Color(0xFF0060AF), "BCA"),
        AccountProviderUiModel("mandiri", "Mandiri", TypeAccount.BANK, Color(0xFF003D79), "MDR"),
        AccountProviderUiModel("bri", "BRI", TypeAccount.BANK, Color(0xFF00529C), "BRI"),
        AccountProviderUiModel("bni", "BNI", TypeAccount.BANK, Color(0xFFF15A23), "BNI"),
        AccountProviderUiModel("bsi", "BSI", TypeAccount.BANK, Color(0xFF00A39D), "BSI"),
        AccountProviderUiModel("cimb", "CIMB Niaga", TypeAccount.BANK, Color(0xFFC4161C), "CIMB"),
        AccountProviderUiModel("permata", "Permata Bank", TypeAccount.BANK, Color(0xFF00A651), "PMT"),
        AccountProviderUiModel("btn", "BTN", TypeAccount.BANK, Color(0xFF004B8D), "BTN"),
        AccountProviderUiModel("danamon", "Danamon", TypeAccount.BANK, Color(0xFFF58220), "DMN"),
        AccountProviderUiModel("ocbc", "OCBC", TypeAccount.BANK, Color(0xFFE60028), "OCBC"),
        AccountProviderUiModel("maybank", "Maybank", TypeAccount.BANK, Color(0xFFFFC72C), "MBB"),
        AccountProviderUiModel("mega", "Bank Mega", TypeAccount.BANK, Color(0xFF00539F), "MEGA"),
        AccountProviderUiModel("panin", "Panin Bank", TypeAccount.BANK, Color(0xFF0057A8), "PNN"),
        AccountProviderUiModel("uob", "UOB", TypeAccount.BANK, Color(0xFF0B3C8A), "UOB"),
        // digital bank
        AccountProviderUiModel("btpn_jenius", "Jenius", TypeAccount.BANK, Color(0xFF00A9E0), "JNS"),
        AccountProviderUiModel("seabank", "SeaBank", TypeAccount.BANK, Color(0xFFFF6B35), "SEA"),
        AccountProviderUiModel("blu_bca", "blu by BCA Digital", TypeAccount.BANK, Color(0xFF0A84D6), "blu"),
        AccountProviderUiModel("jago", "Bank Jago", TypeAccount.BANK, Color(0xFFFFB400), "Jago"),
        AccountProviderUiModel("neo", "Neo Commerce", TypeAccount.BANK, Color(0xFFFDB913), "NEO"),
        AccountProviderUiModel("allo", "Allo Bank", TypeAccount.BANK, Color(0xFF1B9E77), "ALLO"),
    )

    private val ewalletProviders = listOf(
        AccountProviderUiModel("gopay", "GoPay", TypeAccount.EWALLET, Color(0xFF00AED6), "GoPay"),
        AccountProviderUiModel("dana", "DANA", TypeAccount.EWALLET, Color(0xFF118EEA), "DANA"),
        AccountProviderUiModel("shopeepay", "ShopeePay", TypeAccount.EWALLET, Color(0xFFEE4D2D), "SPay"),
        AccountProviderUiModel("ovo", "OVO", TypeAccount.EWALLET, Color(0xFF4C3494), "OVO"),
        AccountProviderUiModel("linkaja", "LinkAja", TypeAccount.EWALLET, Color(0xFFE82529), "LA"),
        AccountProviderUiModel("isaku", "i.saku", TypeAccount.EWALLET, Color(0xFFFF6B00), "i.saku"),
        AccountProviderUiModel("sakuku", "Sakuku", TypeAccount.EWALLET, Color(0xFF2A7DE1), "Saku"),
        AccountProviderUiModel("paypal", "PayPal", TypeAccount.EWALLET, Color(0xFF003087), "PP"),
    )

    private val investmentProviders = listOf(
        AccountProviderUiModel("bibit", "Bibit", TypeAccount.INVESTMENT, Color(0xFF26A65B), "Bibit"),
        AccountProviderUiModel("ajaib", "Ajaib", TypeAccount.INVESTMENT, Color(0xFF2F5BFF), "AJB"),
        AccountProviderUiModel("pluang", "Pluang", TypeAccount.INVESTMENT, Color(0xFF6C63FF), "PLG"),
        AccountProviderUiModel("stockbit", "Stockbit", TypeAccount.INVESTMENT, Color(0xFF00AB6B), "SB"),
        AccountProviderUiModel("ipot", "IPOT", TypeAccount.INVESTMENT, Color(0xFFD32F2F), "IPOT"),
        AccountProviderUiModel("bareksa", "Bareksa", TypeAccount.INVESTMENT, Color(0xFF1976D2), "BRK"),
        AccountProviderUiModel("pintu", "Pintu", TypeAccount.INVESTMENT, Color(0xFF1E5BFF), "PTU"),
        AccountProviderUiModel("indodax", "Indodax", TypeAccount.INVESTMENT, Color(0xFF1C4587), "IDX"),
        AccountProviderUiModel("tokocrypto", "Tokocrypto", TypeAccount.INVESTMENT, Color(0xFF1E88E5), "TKO"),
        AccountProviderUiModel("gotrade", "Gotrade", TypeAccount.INVESTMENT, Color(0xFF7B2CBF), "GTR"),
    )

    private val allProviders = bankProviders + ewalletProviders + investmentProviders

    fun getByType(type: TypeAccount): List<AccountProviderUiModel> = when (type) {
        // Kartu & tabungan dianggap produk dari bank yang sama —
        // reuse daftar bank, bukan katalog terpisah.
        TypeAccount.BANK, TypeAccount.CARD, TypeAccount.DEBIT_CARD, TypeAccount.SAVINGS ->
            bankProviders

        TypeAccount.EWALLET -> ewalletProviders
        TypeAccount.INVESTMENT -> investmentProviders

        // Belum ada katalog provider untuk kategori ini — form perlu
        // sembunyikan section "Pilih Provider" kalau hasilnya kosong.
        TypeAccount.CASH,
        TypeAccount.PREPAID_CARD,
        TypeAccount.LOAN,
        TypeAccount.INSURANCE,
        TypeAccount.OTHER,
            -> emptyList()
    }

    fun getById(id: String): AccountProviderUiModel? =
        allProviders.firstOrNull { it.id == id }
}