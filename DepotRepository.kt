package id.co.depotku.data
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class DepotRepository(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    suspend fun signIn(email: String, password: String): Result<AppUser> = runCatching {
        val result = auth.signInWithEmailAndPassword(email.trim(), password).await()
        val uid = result.user?.uid ?: error("Akun tidak ditemukan")
        val profile = db.collection("users").document(uid).get().await().toObject(AppUser::class.java)
            ?: error("Profil pengguna belum dibuat")
        require(profile.active) { "Akun dinonaktifkan" }
        profile.copy(uid = uid)
    }
    fun signOut() = auth.signOut()
    suspend fun createOrder(order: DepotOrder): Result<String> = runCatching {
        val ref = db.collection("orders").document()
        ref.set(order.copy(id = ref.id)).await()
        ref.id
    }
}
