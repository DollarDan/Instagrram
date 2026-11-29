package com.instagrrm.app

import android.content.ComponentName
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.ListenableFuture

class MainActivity : ComponentActivity() {
    private var controller: ListenableFuture<MediaController>? = null
    private val perms = registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { }
    private val openLinks = mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Store.init(applicationContext)
        val need = neededPerms(this)
        if (need.isNotEmpty()) perms.launch(need)
        openLinks.value = intent?.getStringExtra("screen") == "links"
        // Connecting a controller starts the media service that shows the notification.
        controller = MediaController.Builder(this, SessionToken(this, ComponentName(this, PlaybackService::class.java))).buildAsync()
        setContent { InstagrrmTheme { Surface(Modifier.fillMaxSize()) { App(openLinks) } } }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        if (intent.getStringExtra("screen") == "links") openLinks.value = true
    }

    override fun onDestroy() {
        controller?.let { MediaController.releaseFuture(it) }
        controller = null
        super.onDestroy()
    }
}

@Composable
fun App(openLinks: MutableState<Boolean>) {
    val ctx = LocalContext.current
    var play by remember { mutableStateOf(PlayerHolder.session) }
    var gallery by remember { mutableStateOf<Folder?>(null) }
    var storage by remember { mutableStateOf(false) }
    var login by remember { mutableStateOf<String?>(null) }
    fun start(sess: Sess, minutes: Int) {
        PlayerHolder.start(ctx, sess, minutes)
        play = sess
    }
    val s = play
    if (s != null) {
        val leave = { PlayerHolder.stop(); play = null }
        BackHandler(onBack = leave)
        PlayerScreen(s, leave)
    } else {
        Box(Modifier.fillMaxSize().systemBarsPadding()) {
            val g = gallery
            val lg = login
            when {
                lg != null -> LoginScreen(lg) { login = null }
                g != null -> {
                    BackHandler { gallery = null }
                    GalleryScreen(g, { start(it, if (g.sleep) Store.sleepMinutes else 0) }, { gallery = null })
                }
                storage -> {
                    BackHandler { storage = false }
                    StorageScreen(Store.folders, { start(it, 0) }, { storage = false })
                }
                openLinks.value -> {
                    BackHandler { openLinks.value = false }
                    LinksScreen({ openLinks.value = false }, { start(it, 0) })
                }
                else -> HomeScreen({ sess, m -> start(sess, m) }, { gallery = it }, { storage = true }, { openLinks.value = true }, { login = it })
            }
        }
    }
}
