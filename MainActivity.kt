package id.co.depotku
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import id.co.depotku.ui.DepotKuApp
import id.co.depotku.ui.DepotKuTheme
import androidx.compose.material3.Surface

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { DepotKuTheme { Surface { DepotKuApp() } } }
    }
}
