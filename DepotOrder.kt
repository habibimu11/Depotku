package id.co.depotku.data
data class DepotOrder(
    val id: String = "", val customerName: String = "", val customerPhone: String = "",
    val address: String = "", val productType: String = "ISI_ULANG",
    val quantity: Int = 1, val unitPrice: Long = 7000, val deliveryFee: Long = 0,
    val paymentMethod: String = "TUNAI", val status: String = "MENUNGGU",
    val courierUid: String? = null, val createdAt: Long = System.currentTimeMillis()
) { fun total(): Long = quantity * unitPrice + deliveryFee }
