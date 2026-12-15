package id.co.depotku.data
enum class UserRole { OWNER, ADMIN, KURIR }
data class AppUser(
    val uid: String = "", val name: String = "", val email: String = "",
    val role: String = "ADMIN", val active: Boolean = true
) {
    fun parsedRole(): UserRole? = runCatching { UserRole.valueOf(role.uppercase()) }.getOrNull()
}
