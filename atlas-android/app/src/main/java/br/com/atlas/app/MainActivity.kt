    package br.com.atlas.app

    import android.os.Bundle
    import androidx.activity.ComponentActivity
    import androidx.activity.compose.setContent
    import androidx.activity.enableEdgeToEdge
    import br.com.atlas.app.ui.screens.HomeScreen
    import br.com.atlas.app.ui.theme.AtlasTheme

    class MainActivity : ComponentActivity() {
        override fun onCreate(savedInstanceState: Bundle?) {
            super.onCreate(savedInstanceState)
            enableEdgeToEdge()

            setContent {
                AtlasTheme {
                    HomeScreen()
                }
            }
        }
    }