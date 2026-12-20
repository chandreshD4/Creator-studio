package com.aarambh.creatorstudio

import android.accounts.Account
import androidx.work.WorkerParameters
import androidx.work.Worker
import androidx.work.ForegroundInfo
import androidx.work.WorkManager
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkInfo
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.Constraints
import androidx.work.NetworkType
import java.util.concurrent.TimeUnit
import androidx.work.workDataOf
import androidx.lifecycle.Observer
import androidx.compose.runtime.DisposableEffect
import java.util.UUID
import androidx.work.Data
import androidx.core.app.NotificationCompat
import android.os.Build
import android.content.pm.ServiceInfo
import android.app.NotificationManager
import android.app.NotificationChannel
import android.content.Context
import android.content.Intent
import android.media.MediaMetadataRetriever
import java.io.File
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.OpenableColumns
import android.widget.MediaController
import android.widget.VideoView
import android.widget.FrameLayout
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.IntentSenderRequest
import com.google.android.gms.auth.api.identity.AuthorizationRequest
import com.google.android.gms.auth.api.identity.ClearTokenRequest
import com.google.android.gms.auth.api.identity.RevokeAccessRequest
import com.google.android.gms.auth.api.identity.Identity
import com.google.android.gms.tasks.Tasks
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.common.api.Scope
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.animation.core.*
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import coil.compose.AsyncImage
import java.net.HttpURLConnection
import java.net.URL
import org.json.JSONObject
import kotlinx.coroutines.launch
import com.google.firebase.Firebase
import com.google.firebase.appcheck.appCheck
import com.google.firebase.initialize
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        android.util.Log.i("AppCheckStatus", "MAIN_ACTIVITY_STARTED")
        Firebase.initialize(context = this)
        if (BuildConfig.DEBUG) {
            Firebase.appCheck.installAppCheckProviderFactory(
                DebugAppCheckProviderFactory.getInstance()
            )
            Firebase.appCheck.getAppCheckToken(false)
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        android.util.Log.i("AppCheckStatus", "TOKEN_REQUEST_SUCCESS")
                    } else {
                        android.util.Log.e(
                            "AppCheckStatus",
                            "TOKEN_REQUEST_FAILED: ${task.exception?.javaClass?.simpleName}"
                        )
                    }
                }
        }
        setContent {
            KhushalBlogSplash()
        }
    }
}

@Composable
fun KhushalBlogSplash() {
    var showHome by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(2500)
        showHome = true
    }

    val welcomeTransition = rememberInfiniteTransition(label = "welcome")
    val logoScale by welcomeTransition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1400),
            repeatMode = RepeatMode.Reverse
        ),
        label = "logoScale"
    )
    val textAlpha by welcomeTransition.animateFloat(
        initialValue = 0.72f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1100),
            repeatMode = RepeatMode.Reverse
        ),
        label = "textAlpha"
    )

    if (showHome) {
        KhushalBlogApp()
    } else {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFFFFFFFF),
                            Color(0xFFF7F7FA),
                            Color(0xFFF0E8EC)
                        )
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(270.dp)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                Color(0x33741D35),
                                Color.Transparent
                            )
                        ),
                        CircleShape
                    )
            )

            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    painter = painterResource(R.drawable.apps_logo),
                    contentDescription = "KHUSHAL BLOG Logo",
                    modifier = Modifier
                        .size(180.dp)
                        .graphicsLayer {
                            scaleX = logoScale
                            scaleY = logoScale
                        },
                    contentScale = ContentScale.Fit
                )

                Spacer(Modifier.height(25.dp))

                Text(
                    text = "WELCOME TO",
                    color = Color(0xFF741D35),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 3.sp,
                    modifier = Modifier.graphicsLayer {
                        alpha = textAlpha
                    }
                )

                Spacer(Modifier.height(8.dp))

                Text(
                    text = "KHUSHAL BLOG🌺",
                    color = Color(0xFF17171C),
                    fontSize = 27.sp,
                    fontWeight = FontWeight.ExtraBold
                )

                Spacer(Modifier.height(12.dp))

                Text(
                    text = "Create • Analyze • Grow",
                    color = Color(0xFFE53950),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(Modifier.height(28.dp))

                Text(
                    text = "Your Creator Journey Starts Here",
                    color = Color(0xFF777783),
                    fontSize = 12.sp
                )
            }
        }
    }
}

private val AppBackground = Color(0xFF101014)
private val CardBackground = Color(0xFF202027)
private val Pink = Color(0xFFE83E70)
private val Blue = Color(0xFF3478F6)
private val White = Color(0xFFFFFFFF)
private val Muted = Color(0xFFB8B8C2)
private val ProgressGreen = Color(0xFF39C979)

// KHUSHAL BLOG - Full App Design System
private val StudioBackground = Color(0xFFFFFFFF)
private val StudioSurface = Color(0xFFF7F7FA)
private val StudioSurfaceAlt = Color(0xFFF0F1F5)
private val StudioMaroon = Color(0xFF741D35)
private val HomeRed = Color(0xFFF41B17)
private val StudioRed = Color(0xFFE53950)
private val StudioText = Color(0xFF17171C)
private val StudioMuted = Color(0xFF777783)
private val StudioBorder = Color(0xFFE4E4EA)

private val AccountNavy = Color(0xFF0B1428)
private val AccountNavyLight = Color(0xFF172747)
private val AccountGlass = Color(0xFF203451)
private val AccountGlow = Color(0xFF345A91)
private val AccountPink = Color(0xFFFF527F)
private val StudioSuccess = Color(0xFF25A968)


@Composable
fun KhushalBlogApp() {
    val context = LocalContext.current
    val rootWorkPrefs = remember {
        context.getSharedPreferences("youtube_background_work", Context.MODE_PRIVATE)
    }

    var isGujarati by remember { mutableStateOf(false) }
    var videoType by remember {
        mutableStateOf(rootWorkPrefs.getString("screen_video_type", "long") ?: "long")
    }
    var videoUrl by remember {
        mutableStateOf(rootWorkPrefs.getString("screen_video_url", "") ?: "")
    }
    var selectedVideo by remember {
        mutableStateOf(
            rootWorkPrefs.getString("screen_video_uri", null)?.let {
                runCatching { Uri.parse(it) }.getOrNull()
            }
        )
    }
    var selectedVideoName by remember {
        mutableStateOf(rootWorkPrefs.getString("screen_video_name", "") ?: "")
    }
    var showAnalysis by remember { mutableStateOf(false) }
    var autoSeoRequestId by remember { mutableStateOf(0) }
    var showAccountDashboard by remember { mutableStateOf(false) }
    var showNotifications by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }

    var youtubeAccounts by remember { mutableStateOf<List<YouTubeAccountInfo>>(emptyList()) }
    var selectedChannelKey by remember { mutableStateOf<String?>(null) }
    var authMessage by remember { mutableStateOf("") }
    var authInProgress by remember { mutableStateOf(false) }

    val loadGoogleAccount: (String) -> Unit = { token ->
        authInProgress = true
        authMessage = if (isGujarati) {
            "એકાઉન્ટ અને ચેનલ લોડ થઈ રહ્યા છે..."
        } else {
            "Loading account and channels..."
        }

        fetchGoogleAccount(token) { account, error ->
            authInProgress = false

            if (account != null) {
                youtubeAccounts = listOf(account)

                account.channels.firstOrNull()?.let { channel ->
                    rootWorkPrefs.edit()
                        .putString("auto_account_email", account.email)
                        .putString("auto_channel_id", channel.id)
                        .putString("auto_uploads_playlist_id", channel.uploadsPlaylistId)
                        .apply()
                }

                selectedChannelKey = account.channels.firstOrNull()?.let {
                    "${account.email.lowercase()}|${it.id}"
                }

                authMessage = "Google account connected successfully."
            } else {
                authMessage = error ?: "Could not load Google account."
            }
        }
    }


    val refreshYouTubeAccessToken: (
        String,
        String,
        String,
        (String?) -> Unit
    ) -> Unit = { oldToken, expectedEmail, expectedChannelId, onResult ->
        Thread {
            try {
                val client = Identity.getAuthorizationClient(context)
                Tasks.await(
                    client.clearToken(
                        ClearTokenRequest.builder()
                            .setToken(oldToken)
                            .build()
                    )
                )

                val request = AuthorizationRequest.builder()
                    .setRequestedScopes(
                        listOf(
                            Scope("https://www.googleapis.com/auth/youtube.upload"),
                            Scope("https://www.googleapis.com/auth/youtube.force-ssl"),
                            Scope("https://www.googleapis.com/auth/youtube.readonly"),
                            Scope("https://www.googleapis.com/auth/userinfo.email")
                        )
                    )
                    .build()

                val result = Tasks.await(client.authorize(request))
                if (result.hasResolution()) {
                    Handler(Looper.getMainLooper()).post { onResult(null) }
                } else {
                    val newToken = result.accessToken
                    if (newToken.isNullOrBlank()) {
                        Handler(Looper.getMainLooper()).post { onResult(null) }
                    } else {
                        fetchGoogleAccount(newToken) { account, _ ->
                            val validAccount = account != null &&
                                account.email.equals(expectedEmail, ignoreCase = true) &&
                                account.channels.firstOrNull()?.id == expectedChannelId

                            Handler(Looper.getMainLooper()).post {
                                if (validAccount) {
                                    val verifiedAccount = account!!
                                    youtubeAccounts = listOf(verifiedAccount)
                                    selectedChannelKey = verifiedAccount.channels.firstOrNull()?.let {
                                        "${verifiedAccount.email.lowercase()}|${it.id}"
                                    }
                                    onResult(newToken)
                                } else {
                                    onResult(null)
                                }
                            }
                        }
                    }
                }
            } catch (_: Exception) {
                Handler(Looper.getMainLooper()).post { onResult(null) }
            }
        }.start()
    }

    val authorizationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartIntentSenderForResult()
    ) { result ->
        authInProgress = false
        try {
            val authorizationResult =
                Identity.getAuthorizationClient(context)
                    .getAuthorizationResultFromIntent(result.data)

            val accessToken = authorizationResult.accessToken
            if (!accessToken.isNullOrBlank()) {
                loadGoogleAccount(accessToken)
            } else {
                authMessage = if (isGujarati) {
                    "પરવાનગી મળી નથી. ફરી પ્રયાસ કરો."
                } else {
                    "Google did not provide an access token. Please try again."
                }
            }
        } catch (e: ApiException) {
            authMessage = "Google authorization failed (${e.statusCode}). Please try again."
        } catch (e: Exception) {
            authMessage = "Google authorization failed. Please try again."
        }
    }

    val videoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
                        try {
                            context.contentResolver.takePersistableUriPermission(
                                uri,
                                Intent.FLAG_GRANT_READ_URI_PERMISSION
                            )
                        } catch (_: SecurityException) {
                        }
            videoUrl = ""
            selectedVideo = uri
            selectedVideoName = getVideoName(context, uri)
            errorMessage = ""
            rootWorkPrefs.edit()
                .remove("screen_video_url")
                .putString("screen_video_uri", uri.toString())
                .putString("screen_video_name", selectedVideoName)
                .apply()
            Thread {
                val detectedType = detectLocalVideoType(context, uri)
                Handler(Looper.getMainLooper()).post {
                    videoType = detectedType
                    rootWorkPrefs.edit()
                        .putString("screen_video_type", detectedType)
                        .apply()
                }
            }.start()
        }
    }
    val connectGoogleAccount: () -> Unit = {
        authInProgress = true
        authMessage = ""

        val request = AuthorizationRequest.builder()
            .setRequestedScopes(
                listOf(
                    Scope("https://www.googleapis.com/auth/youtube.upload"),
                    Scope("https://www.googleapis.com/auth/youtube.force-ssl"),
                    Scope("https://www.googleapis.com/auth/youtube.readonly"),
            Scope("https://www.googleapis.com/auth/userinfo.email"),
                )
            )

            .setPrompt(AuthorizationRequest.Prompt.SELECT_ACCOUNT)
            .build()

        Identity.getAuthorizationClient(context)
            .authorize(request)
            .addOnSuccessListener { authorizationResult ->
                if (authorizationResult.hasResolution()) {
                    val pendingIntent = authorizationResult.pendingIntent
                    if (pendingIntent != null) {
                        authorizationLauncher.launch(
                            IntentSenderRequest.Builder(
                                pendingIntent.intentSender
                            ).build()
                        )
                    } else {
                        authInProgress = false
                        authMessage = "Google authorization could not be started."
                    }
                } else {
                    val accessToken = authorizationResult.accessToken
                    if (!accessToken.isNullOrBlank()) {
                        loadGoogleAccount(accessToken)
                    } else {
                        authInProgress = false
                        authMessage = "Google did not provide an access token."
                    }
                }
            }
            .addOnFailureListener {
                authInProgress = false
                authMessage = "Google authorization failed. Please try again."
            }
    }

    LaunchedEffect(Unit) {
        authInProgress = true
        val reconnectRequest = AuthorizationRequest.builder()
            .setRequestedScopes(
                listOf(
                    Scope("https://www.googleapis.com/auth/youtube.upload"),
                    Scope("https://www.googleapis.com/auth/youtube.force-ssl"),
                    Scope("https://www.googleapis.com/auth/youtube.readonly"),
                    Scope("https://www.googleapis.com/auth/userinfo.email")
                )
            )
            .build()

        Identity.getAuthorizationClient(context)
            .authorize(reconnectRequest)
            .addOnSuccessListener { result ->
                if (!result.hasResolution()) {
                    val token = result.accessToken
                    if (!token.isNullOrBlank()) {
                        loadGoogleAccount(token)
                    } else {
                        authInProgress = false
                    }
                } else {
                    authInProgress = false
                }
            }
            .addOnFailureListener {
                authInProgress = false
            }
    }

    val disconnectGoogleAccount: (String) -> Unit = { email ->
        val account = youtubeAccounts.firstOrNull {
            it.email.equals(email, ignoreCase = true)
        }

        if (account == null) {
            authMessage = "Google account not found."
        } else {
            authInProgress = true
            authMessage = "Disconnecting ${account.email}..."

            val revokeRequest = RevokeAccessRequest.builder()
                .setAccount(Account(account.email, "com.google"))
                .setScopes(
                    listOf(
                        Scope("https://www.googleapis.com/auth/youtube.upload"),
                        Scope("https://www.googleapis.com/auth/youtube.force-ssl"),
                        Scope("https://www.googleapis.com/auth/youtube.readonly"),
                        Scope("https://www.googleapis.com/auth/userinfo.email")
                    )
                )
                .build()

            Identity.getAuthorizationClient(context)
                .revokeAccess(revokeRequest)
                .addOnSuccessListener {
                    context.getSharedPreferences(
                        "youtube_background_work",
                        Context.MODE_PRIVATE
                    ).edit().putBoolean("auto_update_enabled", false)
                                .remove("auto_account_email")
                                .remove("auto_channel_id")
                                .remove("auto_uploads_playlist_id")
                                .apply()

                    val remainingAccounts = youtubeAccounts.filterNot {
                        it.email.equals(account.email, ignoreCase = true)
                    }
                    youtubeAccounts = remainingAccounts

                    val prefix = "${account.email.lowercase()}|"
                    if (selectedChannelKey?.startsWith(prefix) == true) {
                        selectedChannelKey = remainingAccounts.firstNotNullOfOrNull { next ->
                            next.channels.firstOrNull()?.let { channel ->
                                "${next.email.lowercase()}|${channel.id}"
                            }
                        }
                    }

                    authInProgress = false
                    authMessage = "Account disconnected successfully."
                }
                .addOnFailureListener { error ->
                    authInProgress = false
                    authMessage = "Could not disconnect account: ${error.message}"
                }
        }
    }

    MaterialTheme(
        colorScheme = darkColorScheme(
        primary = White,
        onPrimary = Color.Black,
        background = AppBackground,
        surface = CardBackground
    )
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = AppBackground
        ) {
            if (showAnalysis) {
                AnalysisPage(
                    isGujarati = isGujarati,
                    videoName = selectedVideoName,
                    videoUrl = videoUrl,
                    videoType = videoType,
                    videoUri = selectedVideo,
                    autoSeoRequestId = autoSeoRequestId,
                    accessToken = youtubeAccounts.firstOrNull()?.accessToken,
                                    expectedChannelId = youtubeAccounts.firstOrNull()?.channels?.firstOrNull()?.id,
                    expectedEmail = youtubeAccounts.firstOrNull()?.email,
                    onBack = {
                        if (rootWorkPrefs.getBoolean("work_finished", false)) {
                            rootWorkPrefs.edit()
                                .remove("work_id")
                                .remove("work_mode")
                                .remove("work_finished")
                                .apply()
                        }
                        showAnalysis = false
                    },
                    onReconnect = connectGoogleAccount,
                    onRefreshAccessToken = refreshYouTubeAccessToken,
                    onAutoSeoConsumed = { autoSeoRequestId = 0 }
                )
            } else if (showNotifications) {
                NotificationsPage(
                    isGujarati = isGujarati,
                    onBack = { showNotifications = false }
                )
            } else if (showAccountDashboard) {
                AccountDashboardPage(
                    isGujarati = isGujarati,
                    accounts = youtubeAccounts,
                    authInProgress = authInProgress,
                    authMessage = authMessage,
                    onConnect = connectGoogleAccount,

                    onDisconnect = disconnectGoogleAccount,
                    onRefreshAccount = loadGoogleAccount,
                    onLanguageChange = { isGujarati = it },
                    onBack = { showAccountDashboard = false }
                )
            } else {
                HomePage(
                    isGujarati = isGujarati,
                    isLoggedIn = youtubeAccounts.isNotEmpty(),
                    onLogoClick = { showAccountDashboard = true },
                    onNotificationsClick = { showNotifications = true },
                    videoType = videoType,
                    onVideoTypeChange = {
                        videoType = it
                        rootWorkPrefs.edit()
                            .putString("screen_video_type", it)
                            .apply()
                    },
                    videoUrl = videoUrl,
                    onUrlChange = {
                        videoUrl = it
                        selectedVideo = null
                        selectedVideoName = ""
                        errorMessage = ""

                        val normalizedUrl = it.trim().lowercase()
                        val detectedUrlType = when {
                            normalizedUrl.contains("/shorts/") -> "short"
                            normalizedUrl.contains("/watch") -> "long"
                            else -> null
                        }

                        if (detectedUrlType != null) {
                            videoType = detectedUrlType
                        }

                        rootWorkPrefs.edit()
                            .putString("screen_video_url", it)
                            .putString("screen_video_type", videoType)
                            .remove("screen_video_uri")
                            .remove("screen_video_name")
                            .apply()
                    },
                    selectedVideoUri = selectedVideo,
                    selectedVideoName = selectedVideoName,
                    onClearPreview = {
                            videoUrl = ""
                            selectedVideo = null
                            selectedVideoName = ""
                            errorMessage = ""
                            rootWorkPrefs.edit()
                                .remove("screen_video_url")
                                .remove("screen_video_uri")
                                .remove("screen_video_name")
                                .apply()
                        },
                    onChooseVideo = {
                        videoPicker.launch(arrayOf("video/*"))
                    },
                    errorMessage = errorMessage,
                    onProcess = {
                        val validUrl =
                            extractYoutubeVideoId(videoUrl) != null

                        if (selectedVideo == null && !validUrl) {
                            errorMessage = if (isGujarati) {
                                "કૃપા કરીને માન્ય YouTube લિંક દાખલ કરો અથવા વિડિયો પસંદ કરો."
                            } else {
                                "Please enter a valid YouTube link or choose a video."
                            }
                        } else {
                            rootWorkPrefs.edit()
                                .putString("screen_video_url", videoUrl)
                                .putString("screen_video_uri", selectedVideo?.toString())
                                .putString("screen_video_name", selectedVideoName)
                                .putString("screen_video_type", videoType)
                                .apply()
                            if (validUrl) autoSeoRequestId += 1
                            showAnalysis = true
                        }
                    }
                )
            }
        }
    }
}


@Composable
private fun rememberBackgroundWorkInfos(): List<WorkInfo> {
    val context = LocalContext.current
    val workManager = remember(context) { WorkManager.getInstance(context) }
    var workInfos by remember { mutableStateOf<List<WorkInfo>>(emptyList()) }

    DisposableEffect(workManager) {
        val liveData = workManager.getWorkInfosByTagLiveData("youtube_background_task")
        val observer = Observer<List<WorkInfo>> { infos ->
            workInfos = infos ?: emptyList()
        }
        liveData.observeForever(observer)
        onDispose {
            liveData.removeObserver(observer)
        }
    }
    return workInfos
}

@Composable
private fun NotificationsPage(
    isGujarati: Boolean,
    onBack: () -> Unit
) {
        BackHandler(onBack = onBack)
val context = LocalContext.current
    val workInfos = rememberBackgroundWorkInfos()
    val workPrefs = remember(context) {
        context.getSharedPreferences("youtube_background_work", Context.MODE_PRIVATE)
    }

    var dismissedIds by remember(workPrefs) {
        mutableStateOf(
            workPrefs.getStringSet("dismissed_work_ids", emptySet())?.toSet() ?: emptySet()
        )
    }

    val visibleInfos = workInfos
        .filterNot { it.id.toString() in dismissedIds }
        .asReversed()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(StudioBackground)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(
                onClick = onBack,
                colors = ButtonDefaults.textButtonColors(
                    containerColor = Color.Transparent,
                    contentColor = StudioRed
                )
            ) {
                Text("←", color = StudioRed, fontSize = 23.sp)
            }
            Text(
                if (isGujarati) "સૂચનાઓ" else "Notifications",
                color = StudioText,
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(Modifier.height(16.dp))

        if (visibleInfos.isEmpty()) {
            Text(
                if (isGujarati) "હાલમાં કોઈ સૂચના નથી." else "No notifications yet.",
                color = StudioMuted,
                fontSize = 14.sp
            )
        }

        visibleInfos.forEach { info ->
            val taskId = info.id.toString()
            val mode = workPrefs.getString("task_${taskId}_mode", "").orEmpty()
            val taskTitle = workPrefs.getString("task_${taskId}_title", "").orEmpty()
                .ifBlank {
                    workPrefs.getString("task_${taskId}_video_id", "").orEmpty()
                }
            val displayTitle = taskTitle.ifBlank {
                if (mode == "update") "Video Update" else "Video Upload"
            }
            val error = info.outputData
                .getString(YouTubeBackgroundWorker.KEY_ERROR).orEmpty()

            val progress = when (info.state) {
                WorkInfo.State.SUCCEEDED -> 100
                WorkInfo.State.RUNNING -> {
                    if (mode == "upload") {
                        info.progress.getInt(YouTubeBackgroundWorker.KEY_PROGRESS, 0)
                    } else 0
                }
                else -> info.progress.getInt(YouTubeBackgroundWorker.KEY_PROGRESS, 0)
            }.coerceIn(0, 100)

            val isIndeterminate =
                info.state == WorkInfo.State.ENQUEUED ||
                info.state == WorkInfo.State.BLOCKED ||
                (info.state == WorkInfo.State.RUNNING && mode == "update")

            val status = when (info.state) {
                WorkInfo.State.ENQUEUED, WorkInfo.State.BLOCKED ->
                    if (isGujarati) "પ્રતીક્ષામાં" else "Waiting"
                WorkInfo.State.RUNNING ->
                    if (isGujarati) "ચાલુ છે" else "In progress"
                WorkInfo.State.SUCCEEDED ->
                    if (error.isBlank()) {
                        if (isGujarati) "પૂર્ણ થયું" else "Completed"
                    } else {
                        if (isGujarati) "ચેતવણી સાથે પૂર્ણ" else "Completed with warning"
                    }
                WorkInfo.State.FAILED, WorkInfo.State.CANCELLED ->
                    if (isGujarati) "નિષ્ફળ" else "Failed"
                else -> if (isGujarati) "સ્થિતિ અજ્ઞાત" else "Unknown"
            }

            val modeName = if (mode == "update") {
                if (isGujarati) "વિડિયો અપડેટ" else "Video Update"
            } else {
                if (isGujarati) "વિડિયો અપલોડ" else "Video Upload"
            }

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                colors = CardDefaults.cardColors(containerColor = StudioSurface),
                     elevation = CardDefaults.cardElevation(defaultElevation = 5.dp)
            ) {
                Column(Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                modeName,
                                color = StudioRed,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                displayTitle,
                                color = StudioText,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        TextButton(
                            onClick = {
                                val updated = dismissedIds.toMutableSet()
                                updated.add(info.id.toString())
                                workPrefs.edit()
                                    .putStringSet("dismissed_work_ids", updated)
                                    .apply()
                                dismissedIds = updated
                            },
                            colors = ButtonDefaults.textButtonColors(
                                containerColor = Color.Transparent,
                                contentColor = StudioRed
                            )
                        ) {
                            Text(if (isGujarati) "બંધ કરો" else "Close", color = StudioRed)
                        }
                    }

                    Spacer(Modifier.height(8.dp))

                    Text(
                        status,
                        color = if (
                            info.state == WorkInfo.State.FAILED ||
                            info.state == WorkInfo.State.CANCELLED
                        ) StudioRed else ProgressGreen,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.height(8.dp))

                    if (isIndeterminate) {
                        LinearProgressIndicator(
                            modifier = Modifier.fillMaxWidth(),
                            color = ProgressGreen
                        )
                        Text(
                            if (info.state == WorkInfo.State.RUNNING) {
                                if (isGujarati) "પ્રક્રિયા ચાલુ છે" else "Processing..."
                            } else {
                                if (isGujarati) "શરૂ થવાની રાહમાં" else "Waiting to start..."
                            },
                            color = StudioMuted,
                            fontSize = 11.sp
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(CircleShape)
                                .background(StudioSurfaceAlt)
                        ) {
                            if (progress > 0) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(progress / 100f)
                                        .fillMaxHeight()
                                        .background(ProgressGreen)
                                )
                            }
                        }
                        Text(
                            "$progress%",
                            color = StudioRed,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    if (error.isNotBlank()) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            error,
                            color = if (info.state == WorkInfo.State.SUCCEEDED) StudioMuted
                                else StudioRed,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun HomePage(
    isGujarati: Boolean,
    isLoggedIn: Boolean,
    onNotificationsClick: () -> Unit,
    videoType: String,
    onVideoTypeChange: (String) -> Unit,
    videoUrl: String,
    onUrlChange: (String) -> Unit,
    selectedVideoUri: Uri?,
    selectedVideoName: String,
    onChooseVideo: () -> Unit,
    onClearPreview: () -> Unit,
    errorMessage: String,
    onProcess: () -> Unit,
    onLogoClick: () -> Unit
) {
    val context = LocalContext.current
    val workInfos = rememberBackgroundWorkInfos()
    val notificationPrefs = remember(context) {
        context.getSharedPreferences("youtube_background_work", Context.MODE_PRIVATE)
    }
    val dismissedWorkIds = remember(notificationPrefs) {
        notificationPrefs.getStringSet("dismissed_work_ids", emptySet())?.toSet() ?: emptySet()
    }
    val visibleNotificationCount = workInfos.count {
        it.id.toString() !in dismissedWorkIds
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(StudioBackground)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
    ) {
        Spacer(Modifier.height(22.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(R.drawable.apps_logo),
                contentDescription = "KHUSHAL BLOG Logo",
                modifier = Modifier
                    .size(58.dp)
                    .clip(CircleShape)
                    .clickable { onLogoClick() },
                contentScale = ContentScale.Crop
            )

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "KHUSHAL BLOG🌺",
                    color = HomeRed,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    if (isGujarati) "તમારું YouTube ક્રિએટર સ્ટુડિયો"
                    else "Your YouTube Creator Studio",
                    color = StudioMuted,
                    fontSize = 11.sp
                )

                Spacer(Modifier.height(5.dp))

                Button(
                    onClick = onLogoClick,
                    modifier = Modifier
                        .height(36.dp)
                        .shadow(4.dp, RoundedCornerShape(10.dp)),
                    contentPadding = PaddingValues(horizontal = 13.dp, vertical = 5.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White,
                        contentColor = HomeRed
                    ),
                    elevation = ButtonDefaults.buttonElevation(
                        defaultElevation = 3.dp,
                        pressedElevation = 1.dp
                    )
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_profile),
                        contentDescription = if (isLoggedIn) "Switch Account" else "Login",
                        tint = HomeRed,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        if (isLoggedIn) {
                            if (isGujarati) "એકાઉન્ટ બદલો" else "SWITCH ACCOUNT"
                        } else {
                            if (isGujarati) "લોગિન" else "LOGIN"
                        },
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
            Box(
                modifier = Modifier.size(46.dp),
                contentAlignment = Alignment.Center
            ) {
                IconButton(
                    onClick = onNotificationsClick,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(StudioSurfaceAlt)
                ) {
                    Icon(
                            painter = painterResource(R.drawable.ic_notification_bell),
                            contentDescription = "Notifications",
                            tint = HomeRed,
                            modifier = Modifier.size(22.dp)
                        )
                }

                if (visibleNotificationCount > 0) {
                    Text(
                        if (visibleNotificationCount > 99) "99+"
                        else visibleNotificationCount.toString(),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(top = 1.dp, end = 2.dp),
                        color = StudioRed,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }

        Spacer(Modifier.height(30.dp))

        Text(
            if (isGujarati) "વિડિયોનો પ્રકાર પસંદ કરો" else "SELECT VIDEO TYPE",
            color = HomeRed,
            fontSize = 13.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 1.sp
        )

        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            VideoTypeCard(
                title = if (isGujarati) "લાંબો વિડિયો" else "LONG VIDEO",
                icon = R.drawable.ic_long_video,
                selected = videoType == "long",
                modifier = Modifier.weight(1f)
            ) {
                onVideoTypeChange("long")
            }

            VideoTypeCard(
                title = if (isGujarati) "શોર્ટ વિડિયો" else "SHORT VIDEO",
                icon = R.drawable.ic_short_video,
                selectedIcon = R.drawable.ic_short_video_selected,
                selected = videoType == "short",
                modifier = Modifier.weight(1f)
            ) {
                onVideoTypeChange("short")
            }
        }

        Spacer(Modifier.height(27.dp))

        Text(
            if (isGujarati) "YouTube વિડિયો લિંક" else "YOUTUBE VIDEO URL",
            color = HomeRed,
            fontSize = 13.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 1.sp
        )

        Spacer(Modifier.height(10.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            OutlinedTextField(
                value = videoUrl,
                onValueChange = onUrlChange,
                modifier = Modifier.weight(1f),
                placeholder = {
                    Text(
                        if (isGujarati) "YouTube લિંક અહીં પેસ્ટ કરો"
                        else "Paste YouTube video link",
                        fontSize = 12.sp,
                        color = StudioMuted
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = StudioText,
                    unfocusedTextColor = StudioText,
                    focusedBorderColor = StudioRed,
                    unfocusedBorderColor = StudioBorder,
                    cursorColor = StudioRed,
                    focusedContainerColor = StudioSurface,
                    unfocusedContainerColor = StudioSurface
                )
            )

            FilledIconButton(
                onClick = onChooseVideo,
                modifier = Modifier
                    .size(54.dp)
                    .shadow(4.dp, RoundedCornerShape(15.dp)),
                shape = RoundedCornerShape(15.dp),
                colors = IconButtonDefaults.filledIconButtonColors(
                    containerColor = HomeRed,
                    contentColor = Color.White
                )
            ) {
                Text("+", fontSize = 30.sp, color = Color.White, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(Modifier.height(18.dp))

        VideoPreviewBox(
            isGujarati = isGujarati,
            videoType = videoType,
            videoUrl = videoUrl,
            selectedVideoUri = selectedVideoUri,
            selectedVideoName = selectedVideoName,
            onClearPreview = onClearPreview
        )

        if (errorMessage.isNotBlank()) {
            Spacer(Modifier.height(10.dp))
            Text(
                errorMessage,
                color = StudioRed,
                fontSize = 12.sp
            )
        }

        Spacer(Modifier.height(22.dp))

        Button(
            onClick = onProcess,
            modifier = Modifier
                .fillMaxWidth()
                .height(55.dp)
                .shadow(5.dp, RoundedCornerShape(15.dp)),
            shape = RoundedCornerShape(15.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = HomeRed,
                contentColor = Color.White
            ),
            elevation = ButtonDefaults.buttonElevation(
                defaultElevation = 4.dp,
                pressedElevation = 1.dp
            )
        ) {
            Text(
                if (isGujarati) "વિડિયો પ્રોસેસ કરો" else "PROCESS VIDEO",
                color = Color.White,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.sp
            )
        }

        Spacer(Modifier.height(25.dp))
    }
}

@Composable
private fun AccountDashboardPage(
    isGujarati: Boolean,
    accounts: List<YouTubeAccountInfo>,
    authInProgress: Boolean,
    authMessage: String,
    onConnect: () -> Unit,
    onDisconnect: (String) -> Unit,
    onRefreshAccount: (String) -> Unit,
    onLanguageChange: (Boolean) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    var channelSettingsOpen by remember { mutableStateOf(false) }
    var channelVisibilityDialogOpen by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val autoUpdatePrefs = remember {
        context.getSharedPreferences("youtube_background_work", Context.MODE_PRIVATE)
    }

    if (!autoUpdatePrefs.contains("channel_default_visibility")) {
        autoUpdatePrefs.edit()
            .putString(
                "channel_default_visibility",
                autoUpdatePrefs.getString("youtube_visibility", "public") ?: "public"
            )
            .putLong(
                "channel_default_schedule_publish_at",
                autoUpdatePrefs.getLong("youtube_schedule_publish_at", 0L)
            )
            .apply()
    }

    var channelDefaultVisibility by remember {
        mutableStateOf(
            autoUpdatePrefs.getString("channel_default_visibility", "public") ?: "public"
        )
    }
    var channelDefaultScheduleAt by remember {
        mutableStateOf(
            autoUpdatePrefs.getLong("channel_default_schedule_publish_at", 0L)
        )
    }
    var channelScheduleMessage by remember { mutableStateOf("") }

    fun saveChannelVisibility(value: String) {
        channelDefaultVisibility = value
        autoUpdatePrefs.edit()
            .putString("channel_default_visibility", value)
            .apply()
        channelScheduleMessage = ""
    }

    fun openChannelSchedulePicker() {
        val now = java.util.Calendar.getInstance()
        android.app.DatePickerDialog(
            context,
            { _, year, month, day ->
                val selected = java.util.Calendar.getInstance().apply {
                    set(java.util.Calendar.YEAR, year)
                    set(java.util.Calendar.MONTH, month)
                    set(java.util.Calendar.DAY_OF_MONTH, day)
                }
                android.app.TimePickerDialog(
                    context,
                    { _, hour, minute ->
                        selected.set(java.util.Calendar.HOUR_OF_DAY, hour)
                        selected.set(java.util.Calendar.MINUTE, minute)
                        selected.set(java.util.Calendar.SECOND, 0)
                        selected.set(java.util.Calendar.MILLISECOND, 0)
                        val millis = selected.timeInMillis
                        if (millis > System.currentTimeMillis()) {
                            channelDefaultScheduleAt = millis
                            autoUpdatePrefs.edit()
                                .putLong("channel_default_schedule_publish_at", millis)
                                .apply()
                            channelScheduleMessage = ""
                        } else {
                            channelScheduleMessage =
                                if (isGujarati) "ભવિષ્યનો સમય પસંદ કરો."
                                else "Please choose a future time."
                        }
                    },
                    now.get(java.util.Calendar.HOUR_OF_DAY),
                    now.get(java.util.Calendar.MINUTE),
                    false
                ).show()
            },
            now.get(java.util.Calendar.YEAR),
            now.get(java.util.Calendar.MONTH),
            now.get(java.util.Calendar.DAY_OF_MONTH)
        ).apply {
            datePicker.minDate = System.currentTimeMillis()
        }.show()
    }
    var autoUpdateEnabled by remember {
        mutableStateOf(autoUpdatePrefs.getBoolean("auto_update_enabled", false))
    }

    val account = accounts.firstOrNull()
    val channel = account?.channels?.firstOrNull()
    val green = Color(0xFF20A464)
    var bannerUploading by remember { mutableStateOf(false) }
    var bannerUploadMessage by remember { mutableStateOf("") }

    val bannerPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        val token = account?.accessToken
        if (uri != null && !token.isNullOrBlank()) {
            bannerUploading = true
            bannerUploadMessage = ""

            Thread {
                try {
                    uploadYouTubeChannelBanner(context, token, uri)
                    Handler(Looper.getMainLooper()).post {
                        bannerUploading = false
                        bannerUploadMessage = "YouTube banner updated successfully."
                        onRefreshAccount(token)
                    }
                } catch (e: Exception) {
                    Handler(Looper.getMainLooper()).post {
                        bannerUploading = false
                        bannerUploadMessage = e.message ?: "Banner upload failed."
                    }
                }
            }.start()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(StudioBackground)
            .verticalScroll(rememberScrollState())
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onBack) {
                Text("←", color = StudioMaroon, fontSize = 26.sp)
            }

            Text(
                if (isGujarati) "તમારી YouTube ચેનલ" else "Your YouTube Channel",
                modifier = Modifier.weight(1f),
                color = StudioText,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold
            )

            TextButton(
                onClick = onConnect,
                enabled = !authInProgress
            ) {
                Text(
                    if (authInProgress) "…" else if (account == null) "Connect" else "Change",
                    color = StudioRed,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        if (account == null) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 24.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(StudioSurface)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    if (isGujarati) "Google એકાઉન્ટ જોડો" else "Connect your Google account",
                    color = StudioText,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(10.dp))

                Text(
                    if (isGujarati)
                        "તમારી YouTube ચેનલ જોવા માટે Google એકાઉન્ટ પસંદ કરો."
                    else
                        "Choose your Google account to view your YouTube channel.",
                    color = StudioMuted,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center
                )

                Spacer(Modifier.height(18.dp))

                Button(
                    onClick = onConnect,
                    enabled = !authInProgress,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = StudioMaroon
                    )
                ) {
                    Text(
                        if (authInProgress) "Connecting…" else "Connect Google",
                        color = Color.White
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(StudioSurface)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp)
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    Color(0xFF741D35),
                                    Color(0xFFE53950),
                                    Color(0xFF9B5269)
                                )
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (!channel?.bannerUrl.isNullOrBlank()) {
                        AsyncImage(
                            model = channel?.bannerUrl,
                            contentDescription = "YouTube channel banner",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Fit
                        )
                    } else {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(43.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.22f))
                                    .clickable(enabled = !bannerUploading) {
                                        if (!bannerUploading) bannerPicker.launch("image/*")
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    if (bannerUploading) "…" else "+",
                                    color = Color.White,
                                    fontSize = 30.sp
                                )
                            }

                            Spacer(Modifier.height(7.dp))

                            Text(
                                if (bannerUploading) "UPLOADING BANNER..."
                                else if (isGujarati) "યુટ્યુબ બેનર અપડેટ કરો"
                                else "UPDATE YOUTUBE BANNER",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 17.dp)
                        .offset(y = (-34).dp),
                    verticalAlignment = Alignment.Bottom
                ) {
                    Box(
                        modifier = Modifier
                            .size(88.dp)
                            .shadow(4.dp, CircleShape)
                            .clip(CircleShape)
                            .background(Color.White)
                            .padding(3.dp)
                            .clip(CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        if (!channel?.thumbnailUrl.isNullOrBlank()) {
                            AsyncImage(
                                model = channel?.thumbnailUrl,
                                contentDescription = "YouTube channel profile",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Text(
                                "▶",
                                color = StudioRed,
                                fontSize = 30.sp
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 18.dp, end = 18.dp, bottom = 18.dp)
                        .offset(y = (-22).dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            channel?.title
                                ?: if (isGujarati) "ચેનલ મળી નથી" else "Channel not found",
                            modifier = Modifier.weight(1f),
                            color = StudioText,
                            fontSize = 21.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        TextButton(
                            onClick = { channelSettingsOpen = true },
                            contentPadding = PaddingValues(8.dp)
                        ) {
                            Text("⚙", color = StudioText, fontSize = 25.sp)
                        }
                    }

                    Spacer(Modifier.height(6.dp))

                    Text(
                        account.email,
                        color = StudioMuted,
                        fontSize = 13.sp
                    )

                    Spacer(Modifier.height(5.dp))

                    Text(
                        "Your YouTube Creator Studio",
                        color = StudioMuted,
                        fontSize = 13.sp
                    )

                    Spacer(Modifier.height(15.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(green)
                        )

                        Spacer(Modifier.width(8.dp))

                        Text(
                            if (isGujarati) "Google એકાઉન્ટ જોડાયેલ છે"
                            else "Google Account Connected",
                            color = green,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(Modifier.height(18.dp))

                    Divider(color = StudioBorder)

                    Spacer(Modifier.height(14.dp))

                    Text(
                        if (isGujarati) "Auto Update for YouTube"
                        else "Auto Update for YouTube",
                        color = StudioText,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            if (isGujarati) "ઓટો અપડેટ"
                            else "Enable automatic updates",
                            modifier = Modifier.weight(1f),
                            color = StudioMuted,
                            fontSize = 13.sp
                        )

                        Switch(
                            checked = autoUpdateEnabled,
                            onCheckedChange = {
                                autoUpdateEnabled = it
                                autoUpdatePrefs.edit()
                                    .putBoolean("auto_update_enabled", it)
                                    .apply()
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = StudioRed,
                                uncheckedThumbColor = Color.White,
                                uncheckedTrackColor = Color(0xFFBDBDBD)
                            )
                        )
                    }



                    TextButton(
                        onClick = { onDisconnect(account.email) },
                        enabled = !authInProgress
                    ) {
                        Text(
                            if (isGujarati) "Google એકાઉન્ટ ડિસ્કનેક્ટ કરો"
                            else "Disconnect Google account",
                            color = StudioRed,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        if (bannerUploadMessage.isNotBlank()) {
        Spacer(Modifier.height(10.dp))
        Text(
            bannerUploadMessage,
            modifier = Modifier.padding(horizontal = 20.dp),
            color = if (bannerUploadMessage.contains("successfully", ignoreCase = true))
                green else StudioRed,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold
        )
    }

    if (authMessage.isNotBlank()) {
            Spacer(Modifier.height(14.dp))

            Text(
                authMessage,
                modifier = Modifier.padding(horizontal = 20.dp),
                color = StudioMuted,
                fontSize = 12.sp
            )
        }

        if (account != null && channel != null) {
            Spacer(Modifier.height(16.dp))

            Text(
                if (isGujarati) "✓ તમારી YouTube ચેનલ સફળતાપૂર્વક જોડાઈ ગઈ છે"
                else "✓ Your YouTube channel is successfully connected",
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                color = green,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
        }


        if (channelSettingsOpen) {
            AlertDialog(
                onDismissRequest = { channelSettingsOpen = false },
                containerColor = Color.White,
                title = {
                    Text(
                        if (isGujarati) "સેટિંગ્સ" else "Settings",
                        color = StudioText,
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        TextButton(
                            onClick = {
                                channelSettingsOpen = false
                                channelVisibilityDialogOpen = true
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                if (isGujarati) "વિડિયો Visibility" else "Video Visibility",
                                color = StudioRed
                            )
                        }
                        Divider(color = Color(0xFFEAEAEA))
                        Text(
                            if (isGujarati) "ભાષા" else "Language",
                            color = StudioText,
                            fontWeight = FontWeight.SemiBold
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TextButton(onClick = {
                                onLanguageChange(false)
                                channelSettingsOpen = false
                            }) {
                                Text("English", color = if (!isGujarati) StudioRed else StudioText)
                            }
                            TextButton(onClick = {
                                onLanguageChange(true)
                                channelSettingsOpen = false
                            }) {
                                Text("ગુજરાતી", color = if (isGujarati) StudioRed else StudioText)
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { channelSettingsOpen = false }) {
                        Text(if (isGujarati) "બંધ કરો" else "Close", color = StudioRed)
                    }
                }
            )
        }

        if (channelVisibilityDialogOpen) {
            AlertDialog(
                onDismissRequest = { channelVisibilityDialogOpen = false },
                containerColor = Color.White,
                title = {
                    Text(
                        if (isGujarati) "ચેનલની Default Visibility"
                        else "Channel Default Visibility",
                        color = StudioText,
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        listOf(
                            "public" to "Public",
                            "private" to "Private",
                            "unlisted" to "Unlisted",
                            "schedule" to "Schedule"
                        ).forEach { (value, label) ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { saveChannelVisibility(value) }
                                    .padding(vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = channelDefaultVisibility == value,
                                    onClick = { saveChannelVisibility(value) },
                                    colors = RadioButtonDefaults.colors(
                                        selectedColor = StudioRed
                                    )
                                )
                                Text(label, color = StudioText)
                            }
                        }

                        if (channelDefaultVisibility == "schedule") {
                            Text(
                                if (channelDefaultScheduleAt > 0L) {
                                    java.text.SimpleDateFormat(
                                        "dd MMM yyyy, hh:mm a",
                                        java.util.Locale.getDefault()
                                    ).format(java.util.Date(channelDefaultScheduleAt))
                                } else {
                                    if (isGujarati) "તારીખ અને સમય પસંદ કરો"
                                    else "Choose date and time"
                                },
                                color = StudioMuted,
                                fontSize = 12.sp
                            )
                            TextButton(onClick = { openChannelSchedulePicker() }) {
                                Text(
                                    if (isGujarati) "તારીખ / સમય પસંદ કરો"
                                    else "Choose date / time",
                                    color = StudioRed
                                )
                            }
                            if (channelScheduleMessage.isNotBlank()) {
                                Text(
                                    channelScheduleMessage,
                                    color = Color(0xFF9A6500),
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(
                        onClick = { channelVisibilityDialogOpen = false },
                        enabled = channelDefaultVisibility != "schedule" ||
                            channelDefaultScheduleAt > System.currentTimeMillis()
                    ) {
                        Text(if (isGujarati) "પૂર્ણ" else "Done", color = StudioRed)
                    }
                }
            )
        }

        Spacer(Modifier.height(28.dp))
    }
}
private data class YouTubeChannelInfo(
    val id: String,
    val title: String,
    val thumbnailUrl: String?,
    val bannerUrl: String?,
    val uploadsPlaylistId: String
)

private data class YouTubeAccountInfo(
    val email: String,
    val accessToken: String,
    val channels: List<YouTubeChannelInfo>,
)

private fun fetchGoogleAccount(
    accessToken: String,
    onResult: (YouTubeAccountInfo?, String?) -> Unit
) {
    Thread {
        try {
            val connection = URL(
                "https://www.googleapis.com/oauth2/v2/userinfo"
            ).openConnection() as HttpURLConnection

            val email = try {
                connection.requestMethod = "GET"
                connection.setRequestProperty(
                    "Authorization",
                    "Bearer $accessToken"
                )
                connection.connectTimeout = 15000
                connection.readTimeout = 15000

                val code = connection.responseCode
                val stream = if (code in 200..299) {
                    connection.inputStream
                } else {
                    connection.errorStream
                }
                val body = stream?.bufferedReader()?.use { it.readText() } ?: ""
                val json = JSONObject(body)

                if (code !in 200..299) {
                    throw IllegalStateException(
                        json.optString("error_description")
                            .ifBlank { "Could not identify Google account ($code)." }
                    )
                }

                json.optString("email").takeIf { it.isNotBlank() }
                    ?: throw IllegalStateException("Google did not return an email address.")
            } finally {
                connection.disconnect()
            }

            fetchYouTubeChannels(accessToken) { channels, error ->
                if (channels != null) {
                    onResult(
                        YouTubeAccountInfo(
                            email = email,
                            accessToken = accessToken,
                            channels = channels
                        ),
                        null
                    )
                } else {
                    onResult(null, error)
                }
            }
        } catch (e: Exception) {
            Handler(Looper.getMainLooper()).post {
                onResult(
                    null,
                    e.message ?: "Could not load Google account."
                )
            }
        }
    }.start()
}

private fun fetchYouTubeChannels(
    accessToken: String,
    onResult: (List<YouTubeChannelInfo>?, String?) -> Unit
) {
    Thread {
        val allChannels = mutableListOf<YouTubeChannelInfo>()

        try {
            var pageToken: String? = null

            do {
                var connection: HttpURLConnection? = null

                try {
                    val pageQuery = pageToken?.let {
                        "&pageToken=${Uri.encode(it)}"
                    } ?: ""

                    val apiUrl =
                        "https://www.googleapis.com/youtube/v3/channels" +
                        "?part=snippet,brandingSettings,contentDetails&mine=true&maxResults=50$pageQuery"

                    connection = URL(apiUrl).openConnection() as HttpURLConnection
                    connection.requestMethod = "GET"
                    connection.setRequestProperty(
                        "Authorization",
                        "Bearer $accessToken"
                    )
                    connection.connectTimeout = 15000
                    connection.readTimeout = 15000

                    val responseCode = connection.responseCode
                    val stream = if (responseCode in 200..299) {
                        connection.inputStream
                    } else {
                        connection.errorStream
                    }

                    val body = stream?.bufferedReader()?.use { it.readText() } ?: ""
                    val json = JSONObject(body)

                    if (responseCode !in 200..299) {
                        val message = json.optJSONObject("error")
                            ?.optString("message")
                            ?.takeIf { it.isNotBlank() }

                        throw IllegalStateException(
                            message ?: "YouTube API error ($responseCode)"
                        )
                    }

                    val items = json.optJSONArray("items")

                    if (items != null) {
                        for (index in 0 until items.length()) {
                            val item = items.getJSONObject(index)
                            val snippet = item.optJSONObject("snippet") ?: JSONObject()
                            val thumbnails = snippet.optJSONObject("thumbnails")
                            val bannerUrl = item.optJSONObject("brandingSettings")
                                ?.optJSONObject("image")
                                ?.optString("bannerExternalUrl")
                                ?.takeIf { it.isNotBlank() }

                            val thumbnail =
                                thumbnails?.optJSONObject("high")?.optString("url")
                                    ?.takeIf { it.isNotBlank() }
                                    ?: thumbnails?.optJSONObject("medium")?.optString("url")
                                        ?.takeIf { it.isNotBlank() }
                                    ?: thumbnails?.optJSONObject("default")?.optString("url")
                                        ?.takeIf { it.isNotBlank() }

                                    val uploadsPlaylistId = item
                                        .optJSONObject("contentDetails")
                                        ?.optJSONObject("relatedPlaylists")
                                        ?.optString("uploads")
                                        .orEmpty()

                                    allChannels.add(
                                YouTubeChannelInfo(
                                    id = item.optString("id"),
                                    title = snippet.optString(
                                        "title",
                                        "YouTube Channel"
                                    ),
                                    thumbnailUrl = thumbnail,
                                    bannerUrl = bannerUrl,
                                        uploadsPlaylistId = uploadsPlaylistId
                                )
                            )
                        }
                    }

                    pageToken = json.optString("nextPageToken")
                        .takeIf { it.isNotBlank() }

                } finally {
                    connection?.disconnect()
                }
            } while (pageToken != null)

            if (allChannels.isEmpty()) {
                throw IllegalStateException(
                    "No YouTube channels found for this Google account."
                )
            }

            Handler(Looper.getMainLooper()).post {
                onResult(allChannels.toList(), null)
            }

        } catch (e: Exception) {
            Handler(Looper.getMainLooper()).post {
                onResult(
                    null,
                    e.message ?: "Could not load YouTube channels."
                )
            }
        }
    }.start()
}


private data class YouTubePlaylistVideo(
    val id: String,
    val title: String,
    val publishedAt: String
)

private fun fetchRecentUploadedVideos(
    accessToken: String,
    uploadsPlaylistId: String,
    maxResults: Int = 10
): List<YouTubePlaylistVideo> {
    require(uploadsPlaylistId.isNotBlank()) {
        "YouTube uploads playlist is unavailable."
    }

    val apiUrl = "https://www.googleapis.com/youtube/v3/playlistItems" +
        "?part=snippet,contentDetails" +
        "&playlistId=${Uri.encode(uploadsPlaylistId)}" +
        "&maxResults=${maxResults.coerceIn(1, 50)}"

    val connection = URL(apiUrl).openConnection() as HttpURLConnection

    try {
        connection.requestMethod = "GET"
        connection.setRequestProperty("Authorization", "Bearer $accessToken")
        connection.connectTimeout = 15000
        connection.readTimeout = 20000

        val responseCode = connection.responseCode
        val stream = if (responseCode in 200..299) {
            connection.inputStream
        } else {
            connection.errorStream
        }

        val body = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
        val json = JSONObject(body)

        if (responseCode !in 200..299) {
            val message = json.optJSONObject("error")
                ?.optString("message")
                ?.takeIf { it.isNotBlank() }

            throw IllegalStateException(
                message ?: "Could not fetch uploaded videos ($responseCode)."
            )
        }

        val result = mutableListOf<YouTubePlaylistVideo>()
        val items = json.optJSONArray("items") ?: return emptyList()

        for (index in 0 until items.length()) {
            val item = items.optJSONObject(index) ?: continue
            val snippet = item.optJSONObject("snippet") ?: continue
            val contentDetails = item.optJSONObject("contentDetails")
            val videoId = contentDetails?.optString("videoId")
                ?.takeIf { it.isNotBlank() }
                ?: continue

            result.add(
                YouTubePlaylistVideo(
                    id = videoId,
                    title = snippet.optString("title"),
                    publishedAt = snippet.optString("publishedAt")
                )
            )
        }

        return result
    } finally {
        connection.disconnect()
    }
}

private data class YouTubeCaptionTrack(
    val id: String,
    val language: String,
    val trackKind: String,
    val isDraft: Boolean
)

private fun fetchYouTubeCaptionTracks(
    accessToken: String,
    videoId: String
): List<YouTubeCaptionTrack> {
    val apiUrl = "https://www.googleapis.com/youtube/v3/captions" +
        "?part=snippet" +
        "&videoId=${Uri.encode(videoId)}"

    val connection = URL(apiUrl).openConnection() as HttpURLConnection

    try {
        connection.requestMethod = "GET"
        connection.setRequestProperty("Authorization", "Bearer $accessToken")
        connection.connectTimeout = 15000
        connection.readTimeout = 20000

        val responseCode = connection.responseCode
        val stream = if (responseCode in 200..299) {
            connection.inputStream
        } else {
            connection.errorStream
        }

        val body = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
        val json = JSONObject(body)

        if (responseCode !in 200..299) {
            val message = json.optJSONObject("error")
                ?.optString("message")
                ?.takeIf { it.isNotBlank() }

            throw IllegalStateException(
                message ?: "Could not fetch captions ($responseCode)."
            )
        }

        val tracks = mutableListOf<YouTubeCaptionTrack>()
        val items = json.optJSONArray("items") ?: return emptyList()

        for (index in 0 until items.length()) {
            val item = items.optJSONObject(index) ?: continue
            val snippet = item.optJSONObject("snippet") ?: continue
            val id = item.optString("id").takeIf { it.isNotBlank() }
                ?: continue

            tracks.add(
                YouTubeCaptionTrack(
                    id = id,
                    language = snippet.optString("language"),
                    trackKind = snippet.optString("trackKind"),
                    isDraft = snippet.optBoolean("isDraft", false)
                )
            )
        }

        return tracks.filterNot { it.isDraft }
    } finally {
        connection.disconnect()
    }
}

private fun downloadYouTubeCaption(
    accessToken: String,
    captionId: String
): String {
    val apiUrl = "https://www.googleapis.com/youtube/v3/captions/" +
        "${Uri.encode(captionId)}?tfmt=srt"

    val connection = URL(apiUrl).openConnection() as HttpURLConnection

    try {
        connection.requestMethod = "GET"
        connection.setRequestProperty("Authorization", "Bearer $accessToken")
        connection.connectTimeout = 15000
        connection.readTimeout = 30000

        val responseCode = connection.responseCode
        val stream = if (responseCode in 200..299) {
            connection.inputStream
        } else {
            connection.errorStream
        }

        val body = stream?.bufferedReader()?.use { it.readText() }.orEmpty()

        if (responseCode !in 200..299) {
            val message = runCatching {
                JSONObject(body).optJSONObject("error")
                    ?.optString("message")
            }.getOrNull()?.takeIf { it.isNotBlank() }

            throw IllegalStateException(
                message ?: "Could not download captions ($responseCode)."
            )
        }

        if (body.isBlank()) {
            throw IllegalStateException("Caption transcript is empty.")
        }

        return body
    } finally {
        connection.disconnect()
    }
}

private class YouTubeApiException(val statusCode: Int, message: String) : IllegalStateException(message)

private data class ExistingYouTubeVideo(
    val id: String,
    val channelId: String,
    val title: String,
    val description: String,
    val tags: List<String>,
    val categoryId: String,
    val thumbnailUrl: String?,
    val privacyStatus: String
)

private fun fetchExistingYouTubeVideo(
    accessToken: String,
    videoId: String,
    expectedChannelId: String
): ExistingYouTubeVideo {
    val apiUrl = "https://www.googleapis.com/youtube/v3/videos" +
        "?part=snippet,status&id=${Uri.encode(videoId)}"

    val connection = URL(apiUrl).openConnection() as HttpURLConnection

    try {
        connection.requestMethod = "GET"
        connection.setRequestProperty("Authorization", "Bearer $accessToken")
        connection.connectTimeout = 15000
        connection.readTimeout = 15000

        val responseCode = connection.responseCode
        val stream = if (responseCode in 200..299) {
            connection.inputStream
        } else {
            connection.errorStream
        }

        val body = stream?.bufferedReader()?.use { it.readText() } ?: ""
        val json = JSONObject(body)

        if (responseCode !in 200..299) {
            val message = json.optJSONObject("error")
                ?.optString("message")
                ?.takeIf { it.isNotBlank() }
            throw YouTubeApiException(
                responseCode,
                message ?: "Could not fetch YouTube video ($responseCode)."
            )
        }

        val items = json.optJSONArray("items")
        if (items == null || items.length() == 0) {
            throw IllegalStateException(
                "Video not found or it is not accessible to this account."
            )
        }

        val item = items.getJSONObject(0)
        val snippet = item.optJSONObject("snippet")
            ?: throw IllegalStateException("Video details are unavailable.")

        val channelId = snippet.optString("channelId")
        if (channelId.isBlank() || channelId != expectedChannelId) {
            throw IllegalStateException(
                "This video does not belong to your connected YouTube channel."
            )
        }

        val thumbnails = snippet.optJSONObject("thumbnails")
        val thumbnailUrl =
            thumbnails?.optJSONObject("maxres")?.optString("url")
                ?.takeIf { it.isNotBlank() }
                ?: thumbnails?.optJSONObject("high")?.optString("url")
                    ?.takeIf { it.isNotBlank() }
                ?: thumbnails?.optJSONObject("medium")?.optString("url")
                    ?.takeIf { it.isNotBlank() }
                ?: thumbnails?.optJSONObject("default")?.optString("url")
                    ?.takeIf { it.isNotBlank() }

        val tagArray = snippet.optJSONArray("tags")
        val videoTags = mutableListOf<String>()
        if (tagArray != null) {
            for (i in 0 until tagArray.length()) {
                videoTags.add(tagArray.optString(i))
            }
        }

        return ExistingYouTubeVideo(
            id = item.optString("id", videoId),
            channelId = channelId,
            title = snippet.optString("title"),
            description = snippet.optString("description"),
            tags = videoTags,
            categoryId = snippet.optString("categoryId"),
            thumbnailUrl = thumbnailUrl,
            privacyStatus = item.optJSONObject("status")
                ?.optString("privacyStatus")
                ?.takeIf { it in listOf("public", "private", "unlisted") }
                ?: "private"
        )
    } finally {
        connection.disconnect()
    }
}


private fun updateExistingYouTubeVideo(
    accessToken: String,
    existing: ExistingYouTubeVideo,
    title: String,
    description: String,
    tags: List<String>,
    updateSnippet: Boolean = true,
    visibility: String? = null,
    schedulePublishAt: Long = 0L
) {
    val requestBody = JSONObject().put("id", existing.id)
    val parts = mutableListOf<String>()

    if (updateSnippet) {
        if (existing.categoryId.isBlank()) {
            throw IllegalStateException("YouTube video category is unavailable.")
        }
        val snippet = JSONObject()
            .put("title", title)
            .put("description", description)
            .put("tags", org.json.JSONArray(tags))
            .put("categoryId", existing.categoryId)

        requestBody.put("snippet", snippet)
        parts.add("snippet")
    }

    if (visibility != null) {
        val status = JSONObject()
        when (visibility.lowercase()) {
            "public", "private", "unlisted" -> {
                status.put("privacyStatus", visibility.lowercase())
            }
            "schedule" -> {
                if (schedulePublishAt <= System.currentTimeMillis()) {
                    throw IllegalStateException(
                        "Please choose a future schedule date and time."
                    )
                }
                val publishAt = java.text.SimpleDateFormat(
                    "yyyy-MM-dd'T'HH:mm:ssXXX",
                    java.util.Locale.US
                ).format(java.util.Date(schedulePublishAt))

                status.put("privacyStatus", "private")
                    .put("publishAt", publishAt)
            }
            else -> throw IllegalStateException("Invalid video visibility setting.")
        }
        requestBody.put("status", status)
        parts.add("status")
    }

    if (parts.isEmpty()) return

    val apiUrl = "https://www.googleapis.com/youtube/v3/videos?part=${parts.joinToString(",")}"
    val connection = URL(apiUrl).openConnection() as HttpURLConnection

    try {
        connection.requestMethod = "PUT"
        connection.doOutput = true
        connection.setRequestProperty("Authorization", "Bearer $accessToken")
        connection.setRequestProperty("Content-Type", "application/json; charset=UTF-8")
        connection.connectTimeout = 15000
        connection.readTimeout = 30000

        connection.outputStream.use {
            it.write(requestBody.toString().toByteArray(Charsets.UTF_8))
        }

        val responseCode = connection.responseCode
        val stream = if (responseCode in 200..299) {
            connection.inputStream
        } else {
            connection.errorStream
        }
        val body = stream?.bufferedReader()?.use { it.readText() } ?: ""

        if (responseCode !in 200..299) {
            val message = try {
                JSONObject(body).optJSONObject("error")
                    ?.optString("message")?.takeIf { it.isNotBlank() }
            } catch (_: Exception) {
                null
            }
            throw YouTubeApiException(
                responseCode,
                message ?: "YouTube update failed ($responseCode)."
            )
        }
    } finally {
        connection.disconnect()
    }
}

private fun waitForYouTubeVideoProcessing(
    accessToken: String,
    videoId: String
) {
    val maxAttempts = 180

    repeat(maxAttempts) { attempt ->
        val apiUrl =
            "https://www.googleapis.com/youtube/v3/videos" +
                "?part=processingDetails&id=${Uri.encode(videoId)}"

        val connection = URL(apiUrl).openConnection() as HttpURLConnection

        val status = try {
            connection.requestMethod = "GET"
            connection.setRequestProperty("Authorization", "Bearer $accessToken")
            connection.connectTimeout = 15000
            connection.readTimeout = 30000

            val responseCode = connection.responseCode
            val stream = if (responseCode in 200..299) {
                connection.inputStream
            } else {
                connection.errorStream
            }
            val body = stream?.bufferedReader()?.use { it.readText() } ?: ""

            if (responseCode !in 200..299) {
                val message = try {
                    JSONObject(body).optJSONObject("error")
                        ?.optString("message")?.takeIf { it.isNotBlank() }
                } catch (_: Exception) {
                    null
                }
                throw IllegalStateException(
                    message ?: "Could not check YouTube processing status ($responseCode)."
                )
            }

            val items = JSONObject(body).optJSONArray("items")
            items?.optJSONObject(0)
                ?.optJSONObject("processingDetails")
                ?.optString("processingStatus")
                .orEmpty()
        } finally {
            connection.disconnect()
        }

        when (status) {
            "succeeded" -> return
            "failed", "terminated" -> throw IllegalStateException(
                "YouTube could not process this Short. Thumbnail was not applied."
            )
        }

        if (attempt < maxAttempts - 1) {
            Thread.sleep(10000)
        }
    }

    throw IllegalStateException(
        "YouTube processing is taking too long. Video uploaded, but thumbnail was not applied."
    )
}


private fun uploadYouTubeThumbnail(
    context: Context,
    accessToken: String,
    videoId: String,
    imageUri: Uri
) {
    val resolver = context.contentResolver
    val mimeType = if (imageUri.scheme == "file") {
        "image/jpeg"
    } else {
        resolver.getType(imageUri)
            ?: throw IllegalStateException("Could not identify the selected image.")
    }

    if (mimeType != "image/jpeg" && mimeType != "image/png") {
        throw IllegalStateException("Please select a JPG or PNG image.")
    }

    val imageBytes = if (imageUri.scheme == "file") {
        imageUri.path?.let { File(it).readBytes() }
    } else {
        resolver.openInputStream(imageUri)?.use { it.readBytes() }
    } ?: throw IllegalStateException("Could not read the selected image.")

    if (imageBytes.isEmpty() || imageBytes.size > 50 * 1024 * 1024) {
        throw IllegalStateException("Image must be non-empty and no larger than 50 MB.")
    }

    val apiUrl = "https://www.googleapis.com/upload/youtube/v3/thumbnails/set" +
        "?videoId=${Uri.encode(videoId)}&uploadType=media"

    val connection = URL(apiUrl).openConnection() as HttpURLConnection

    try {
        connection.requestMethod = "POST"
        connection.doOutput = true
        connection.setRequestProperty("Authorization", "Bearer $accessToken")
        connection.setRequestProperty("Content-Type", mimeType)
        connection.connectTimeout = 15000
        connection.readTimeout = 30000
        connection.setFixedLengthStreamingMode(imageBytes.size)

        connection.outputStream.use { it.write(imageBytes) }

        val responseCode = connection.responseCode
        val stream = if (responseCode in 200..299) {
            connection.inputStream
        } else {
            connection.errorStream
        }
        val body = stream?.bufferedReader()?.use { it.readText() } ?: ""

        if (responseCode !in 200..299) {
            val message = try {
                JSONObject(body).optJSONObject("error")
                    ?.optString("message")?.takeIf { it.isNotBlank() }
            } catch (_: Exception) {
                null
            }
            throw IllegalStateException(
                message ?: "YouTube thumbnail update failed ($responseCode)."
            )
        }
    } finally {
        connection.disconnect()
    }
}


private fun uploadYouTubeChannelBanner(
    context: Context,
    accessToken: String,
    imageUri: Uri
) {
    val resolver = context.contentResolver
    val mimeType = resolver.getType(imageUri)
        ?: throw IllegalStateException("Could not identify the selected image.")

    if (mimeType != "image/jpeg" && mimeType != "image/png") {
        throw IllegalStateException("Please select a JPG or PNG banner image.")
    }

    val imageBytes = resolver.openInputStream(imageUri)?.use {
        it.readBytes()
    } ?: throw IllegalStateException("Could not read the selected banner image.")

    if (imageBytes.isEmpty() || imageBytes.size > 6 * 1024 * 1024) {
        throw IllegalStateException("Banner image must be non-empty and no larger than 6 MB.")
    }

    val options = android.graphics.BitmapFactory.Options().apply {
        inJustDecodeBounds = true
    }
    android.graphics.BitmapFactory.decodeByteArray(
        imageBytes, 0, imageBytes.size, options
    )

    val width = options.outWidth
    val height = options.outHeight

    if (width < 2048 || height < 1152) {
        throw IllegalStateException(
            "Banner resolution must be at least 2048 x 1152 pixels."
        )
    }

    if (width <= 0 || height <= 0 || width * 9L != height * 16L) {
        throw IllegalStateException(
            "Banner image must have an exact 16:9 aspect ratio."
        )
    }

    val apiUrl =
        "https://www.googleapis.com/upload/youtube/v3/channelBanners/insert?uploadType=media"

    val connection = URL(apiUrl).openConnection() as HttpURLConnection

    try {
        connection.requestMethod = "POST"
        connection.doOutput = true
        connection.setRequestProperty("Authorization", "Bearer $accessToken")
        connection.setRequestProperty("Content-Type", mimeType)
        connection.connectTimeout = 20000
        connection.readTimeout = 60000
        connection.setFixedLengthStreamingMode(imageBytes.size)

        connection.outputStream.use {
            it.write(imageBytes)
        }

        val responseCode = connection.responseCode
        val stream = if (responseCode in 200..299) {
            connection.inputStream
        } else {
            connection.errorStream
        }
        val body = stream?.bufferedReader()?.use { it.readText() } ?: ""

        if (responseCode !in 200..299) {
            val message = try {
                JSONObject(body).optJSONObject("error")
                    ?.optString("message")
                    ?.takeIf { it.isNotBlank() }
            } catch (_: Exception) {
                null
            }

            throw IllegalStateException(
                message ?: "YouTube banner upload failed ($responseCode)."
            )
        }

        val bannerUrl = try {
            JSONObject(body).optString("url")
        } catch (_: Exception) {
            ""
        }

        if (bannerUrl.isBlank()) {
            throw IllegalStateException(
                "YouTube accepted the request but did not return a banner URL."
            )
        }
    } finally {
        connection.disconnect()
    }
}

@Composable
private fun VideoPreviewBox(
    isGujarati: Boolean,
    videoType: String,
    videoUrl: String,
    selectedVideoUri: Uri?,
    selectedVideoName: String,
    onClearPreview: () -> Unit
) {
    val videoId = remember(videoUrl) { extractYoutubeVideoId(videoUrl) }
    val thumbnailRefreshKey = remember(videoId) {
        System.currentTimeMillis().toString()
    }
    val thumbnailUrl = remember(videoId) {
        videoId?.let { "https://i.ytimg.com/vi/$it/hqdefault.jpg" }
    }
    var thumbnailFailed by remember(thumbnailUrl) {
        mutableStateOf(false)
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(190.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(StudioSurfaceAlt),
        contentAlignment = Alignment.Center
    ) {
        when {
            selectedVideoUri != null -> {
                AndroidView(
                    factory = { viewContext ->
                        val player = VideoView(viewContext).apply {
                            tag = selectedVideoUri

                            val controller = MediaController(viewContext)
                            controller.setAnchorView(this)
                            setMediaController(controller)

                            setVideoURI(selectedVideoUri)

                            setOnPreparedListener { mediaPlayer ->
                                mediaPlayer.isLooping = false
                                seekTo(1)
                                pause()
                            }
                        }

                        FrameLayout(viewContext).apply {
                            addView(
                                player,
                                FrameLayout.LayoutParams(
                                    FrameLayout.LayoutParams.WRAP_CONTENT,
                                    FrameLayout.LayoutParams.WRAP_CONTENT,
                                    android.view.Gravity.CENTER
                                )
                            )

    val density = viewContext.resources.displayMetrics.density
    val buttonSize = (48 * density).toInt()
    val margin = (8 * density).toInt()

    val closeButton = android.widget.TextView(viewContext).apply {
        text = "×"
        textSize = 27f
        setTextColor(android.graphics.Color.WHITE)
        gravity = android.view.Gravity.CENTER
        background = android.graphics.drawable.GradientDrawable().apply {
            shape = android.graphics.drawable.GradientDrawable.OVAL
            setColor(android.graphics.Color.argb(55, 244, 27, 23))
        }
        elevation = 8f
        setOnClickListener { onClearPreview() }
    }

    addView(
        closeButton,
        FrameLayout.LayoutParams(
            buttonSize,
            buttonSize,
            android.view.Gravity.TOP or android.view.Gravity.END
        ).apply {
            setMargins(0, margin, margin, 0)
        }
    )
}
                    },
                    modifier = Modifier.fillMaxSize(),
                    update = { frame ->
                        val player = frame.getChildAt(0) as? VideoView
                            frame.getChildAt(1)?.setOnClickListener {
                                onClearPreview()
                            }
                        if (player != null && player.tag != selectedVideoUri) {
                            player.tag = selectedVideoUri
                            player.setVideoURI(selectedVideoUri)
                            player.setOnPreparedListener { mediaPlayer ->
                                mediaPlayer.isLooping = false
                                player.seekTo(1)
                                player.pause()
                            }
                        }
                    }
                )
            }

            thumbnailUrl != null && !thumbnailFailed -> {
                AsyncImage(
                    model = Uri.parse(thumbnailUrl).buildUpon()
                        .appendQueryParameter("refresh", thumbnailRefreshKey)
                        .build(),
                    contentDescription = "YouTube video thumbnail",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                    onError = { thumbnailFailed = true }
                )

                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(Color(0xAA000000)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("▶", color = White, fontSize = 27.sp)
                }
            }

            videoUrl.isNotBlank() -> {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text("⚠️", fontSize = 30.sp)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        if (isGujarati) "થંબનેલ લોડ થઈ શક્યું નથી"
                        else "THUMBNAIL UNAVAILABLE",
                        color = HomeRed,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                    Text(
                        if (isGujarati) "લિંક તપાસો અથવા ઇન્ટરનેટ તપાસો"
                        else "Check the link or internet connection",
                        color = StudioMuted,
                        fontSize = 10.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }

            selectedVideoName.isNotBlank() -> {
                Text(
                    selectedVideoName,
                    color = StudioText,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(16.dp)
                )
            }

            else -> {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("＋", color = StudioMuted, fontSize = 40.sp)
                    Text(
                        if (isGujarati) "વિડિયો અહીં દેખાશે"
                        else "YOUR VIDEO WILL APPEAR HERE",
                        color = HomeRed,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        if (isGujarati) "લિંક પેસ્ટ કરો અથવા + દબાવો"
                        else "Paste a link or tap + to select",
                        color = StudioMuted,
                        fontSize = 10.sp
                    )
                }
            }
        }

        if (selectedVideoUri == null && (videoId != null || videoUrl.isNotBlank())) {
            IconButton(
                onClick = onClearPreview,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(5.dp)
                    .size(38.dp)
                    .shadow(3.dp, CircleShape)
                    .background(Color(0x37F41B17), CircleShape)
            ) {
                Icon(
                    painter = painterResource(
                        id = android.R.drawable.ic_menu_close_clear_cancel
                    ),
                    contentDescription = "Close video preview",
                    tint = Color.White,
                    modifier = Modifier.size(25.dp)
                )
            }
        }
    }
}

@Composable
private fun VideoTypeCard(
    title: String,
    icon: Int,
    selectedIcon: Int? = null,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = modifier
            .height(56.dp)
            .shadow(4.dp, RoundedCornerShape(13.dp)),
        shape = RoundedCornerShape(13.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (selected) HomeRed else Color.White,
            contentColor = if (selected) Color.White else HomeRed
        ),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = 3.dp,
            pressedElevation = 1.dp
        ),
        contentPadding = PaddingValues(horizontal = 8.dp)
    ) {
        Icon(
            painter = painterResource(
                if (selected && selectedIcon != null) selectedIcon else icon
            ),
            contentDescription = null,
            tint = if (selectedIcon != null) Color.Unspecified
                   else if (selected) Color.White else HomeRed,
            modifier = Modifier.size(19.dp)
        )
        Spacer(Modifier.width(6.dp))
        Text(
            title,
            color = if (selected) Color.White else HomeRed,
            fontSize = 12.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 0.3.sp
        )
    }
}

private fun detectLocalVideoType(context: Context, videoUri: Uri): String {
    val retriever = MediaMetadataRetriever()
    return try {
        retriever.setDataSource(context, videoUri)
        val duration = retriever.extractMetadata(
            MediaMetadataRetriever.METADATA_KEY_DURATION
        )?.toLongOrNull() ?: return "long"
        var width = retriever.extractMetadata(
            MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH
        )?.toIntOrNull() ?: return "long"
        var height = retriever.extractMetadata(
            MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT
        )?.toIntOrNull() ?: return "long"
        val rotation = retriever.extractMetadata(
            MediaMetadataRetriever.METADATA_KEY_VIDEO_ROTATION
        )?.toIntOrNull() ?: 0
        if (rotation == 90 || rotation == 270) {
            val temp = width
            width = height
            height = temp
        }
        if (duration <= 180_000L && height >= width) "short" else "long"
    } catch (_: Exception) {
        "long"
    } finally {
        try { retriever.release() } catch (_: Exception) {}
    }
}

private fun extractVideoFrame(context: Context, videoUri: Uri, frameNumber: Int): Uri? {
    val retriever = MediaMetadataRetriever()
    return try {
        retriever.setDataSource(context, videoUri)
        val duration = retriever.extractMetadata(
            MediaMetadataRetriever.METADATA_KEY_DURATION
        )?.toLongOrNull() ?: 0L
        if (duration <= 0L) return null

        val fractions = listOf(0.15, 0.38, 0.62, 0.85)
        val fraction = fractions[(frameNumber - 1).coerceIn(0, 3)]
        val timeUs = (duration * fraction).toLong() * 1000L
        val bitmap = retriever.getFrameAtTime(
            timeUs,
            MediaMetadataRetriever.OPTION_CLOSEST_SYNC
        ) ?: return null

        val file = File(context.cacheDir, "video_frame_${frameNumber}_${System.currentTimeMillis()}.jpg")
        file.outputStream().use { output ->
            bitmap.compress(android.graphics.Bitmap.CompressFormat.JPEG, 92, output)
        }
        bitmap.recycle()
        Uri.fromFile(file)
    } catch (_: Exception) {
        null
    } finally {
        try { retriever.release() } catch (_: Exception) {}
    }
}

@Composable
private fun AnalysisPage(
    isGujarati: Boolean,
    videoName: String,
    videoUrl: String,
    videoType: String,
    videoUri: Uri?,
    autoSeoRequestId: Int,
    accessToken: String?,
    expectedChannelId: String?,
    expectedEmail: String?,
    onBack: () -> Unit,
    onReconnect: () -> Unit,
    onRefreshAccessToken: (String, String, String, (String?) -> Unit) -> Unit,
    onAutoSeoConsumed: () -> Unit
) {
    val context = LocalContext.current

    val aiTestScope = rememberCoroutineScope()
    var aiTestLoading by remember { mutableStateOf(false) }
    var aiTestMessage by remember { mutableStateOf("") }
    var aiSeoLoading by remember { mutableStateOf(false) }
    var aiSeoMessage by remember { mutableStateOf("") }
    var aiSeoGeneratedForUrl by remember(videoUrl) { mutableStateOf("") }
    var aiSeoRequestInFlight by remember { mutableStateOf(false) }
    val aiSeoPrefs = remember {
        context.getSharedPreferences("youtube_background_work", Context.MODE_PRIVATE)
    }
    var aiSeoCooldownUntil by remember {
        mutableStateOf(aiSeoPrefs.getLong("ai_seo_cooldown_until", 0L))
    }
    var aiSeoQuotaBlocked by remember {
        mutableStateOf(aiSeoCooldownUntil > System.currentTimeMillis())
    }

    LaunchedEffect(aiSeoCooldownUntil) {
        val remaining = aiSeoCooldownUntil - System.currentTimeMillis()
        if (remaining > 0L) {
            kotlinx.coroutines.delay(remaining)
        }
        aiSeoQuotaBlocked = false
        aiSeoPrefs.edit().remove("ai_seo_cooldown_until").apply()
    }



    BackHandler(onBack = onBack)
    val loveRed = Color(0xFFE41B17)
    val whiteCheckboxColors = androidx.compose.material3.CheckboxDefaults.colors(
        checkedColor = Color(0xFF2E9D57),
        uncheckedColor = StudioBorder,
        checkmarkColor = Color.White
    )

    var uploadInProgress by remember { mutableStateOf(false) }
    var uploadProgress by remember { mutableStateOf(0) }
    var uploadMessage by remember { mutableStateOf("") }
    var uploadedVideoId by remember { mutableStateOf("") }

    val workPrefs = remember {
        context.getSharedPreferences("youtube_background_work", Context.MODE_PRIVATE)
    }

    val isExistingYouTubeVideo = extractYoutubeVideoId(videoUrl) != null
    var videoVisibilityDialogOpen by remember { mutableStateOf(false) }

    var videoVisibility by remember(videoName, videoUrl) {
        mutableStateOf(
            workPrefs.getString("channel_default_visibility", "public")
                ?.let { if (isExistingYouTubeVideo && it == "schedule") "public" else it }
                ?: "public"
        )
    }

    var originalVideoVisibility by remember(videoName, videoUrl) {
        mutableStateOf<String?>(null)
    }

    val updateVisibility = isExistingYouTubeVideo &&
        originalVideoVisibility != null &&
        videoVisibility != originalVideoVisibility

    var videoScheduleAt by remember(videoName, videoUrl) {
        mutableStateOf(workPrefs.getLong("channel_default_schedule_publish_at", 0L))
    }

    var videoScheduleMessage by remember { mutableStateOf("") }

    fun openVideoSchedulePicker() {
        val now = java.util.Calendar.getInstance()
        android.app.DatePickerDialog(
            context,
            { _, year, month, day ->
                val selected = java.util.Calendar.getInstance().apply {
                    set(java.util.Calendar.YEAR, year)
                    set(java.util.Calendar.MONTH, month)
                    set(java.util.Calendar.DAY_OF_MONTH, day)
                }
                android.app.TimePickerDialog(
                    context,
                    { _, hour, minute ->
                        selected.set(java.util.Calendar.HOUR_OF_DAY, hour)
                        selected.set(java.util.Calendar.MINUTE, minute)
                        selected.set(java.util.Calendar.SECOND, 0)
                        selected.set(java.util.Calendar.MILLISECOND, 0)
                        val millis = selected.timeInMillis
                        if (millis > System.currentTimeMillis()) {
                            videoScheduleAt = millis
                            videoScheduleMessage = ""
                        } else {
                            videoScheduleMessage =
                                if (isGujarati) "ભવિષ્યનો સમય પસંદ કરો."
                                else "Please choose a future time."
                        }
                    },
                    now.get(java.util.Calendar.HOUR_OF_DAY),
                    now.get(java.util.Calendar.MINUTE),
                    false
                ).show()
            },
            now.get(java.util.Calendar.YEAR),
            now.get(java.util.Calendar.MONTH),
            now.get(java.util.Calendar.DAY_OF_MONTH)
        ).apply {
            datePicker.minDate = System.currentTimeMillis()
        }.show()
    }
    var activeWorkId by remember {
        mutableStateOf(
            workPrefs.getString("work_id", null)?.let {
                runCatching { UUID.fromString(it) }.getOrNull()
            }
        )
    }
    var activeWorkMode by remember {
        mutableStateOf(workPrefs.getString("work_mode", "").orEmpty())
    }


    var title by remember(videoName, videoUrl) {
        mutableStateOf(videoName.ifBlank { "My YouTube Video" })
    }

    var description by remember(videoName, videoUrl) {
        mutableStateOf(
            "Welcome to my video!\n\n" +
            "Watch till the end and share your thoughts in the comments.\n\n" +
            "Like, Share and Subscribe for more videos!"
        )
    }

    var tags by remember(videoName, videoUrl) {
        mutableStateOf("youtube, video, creator, trending, shorts, entertainment")
    }

    fun generateAiSeo() {
        if (aiSeoRequestInFlight ||
            aiSeoGeneratedForUrl == videoUrl ||
            extractYoutubeVideoId(videoUrl) == null
        ) return

        if (System.currentTimeMillis() < aiSeoCooldownUntil) {
            aiSeoQuotaBlocked = true
            aiSeoMessage = "AI temporarily paused. Please wait before trying again."
            return
        } else if (aiSeoQuotaBlocked) {
            aiSeoQuotaBlocked = false
            aiSeoPrefs.edit().remove("ai_seo_cooldown_until").apply()
        }

        aiSeoRequestInFlight = true
        aiSeoLoading = true
        aiSeoMessage = "Analyzing video and generating SEO..."

        aiTestScope.launch {
            try {
                val result = FirebaseAiService.generateVideoSeo(videoUrl)
                val generatedTitle = Regex("(?is)TITLE:\\s*(.*?)\\s*DESCRIPTION:")
                    .find(result)?.groupValues?.get(1)?.trim()
                val generatedDescription = Regex("(?is)DESCRIPTION:\\s*(.*?)\\s*TAGS:")
                    .find(result)?.groupValues?.get(1)?.trim()
                val generatedTags = Regex("(?is)TAGS:\\s*(.*)$")
                    .find(result)?.groupValues?.get(1)?.trim()

                if (generatedTitle.isNullOrBlank() ||
                    generatedDescription.isNullOrBlank() ||
                    generatedTags.isNullOrBlank()
                ) {
                    throw IllegalStateException("AI जवाब का format सही नहीं है। दोबारा कोशिश करें।")
                }

                title = generatedTitle
                description = generatedDescription
                tags = generatedTags
                aiSeoGeneratedForUrl = videoUrl
                aiSeoMessage = "AI SEO generated successfully. Please review before updating."
            } catch (e: Exception) {
                val errorType = e.javaClass.simpleName
                if (errorType.contains("QuotaExceeded", ignoreCase = true) ||
                    (e.message ?: "").contains("quota", ignoreCase = true)
                ) {
                    aiSeoCooldownUntil = System.currentTimeMillis() + 45L * 60L * 1000L
                    aiSeoPrefs.edit()
                        .putLong("ai_seo_cooldown_until", aiSeoCooldownUntil)
                        .apply()
                    aiSeoQuotaBlocked = true
                    aiSeoMessage = "Free AI quota exhausted. Please wait before trying again."
                } else if (
                    errorType.contains("ServerException", ignoreCase = true) ||
                    errorType.contains("RequestTimeout", ignoreCase = true)
                ) {
                    aiSeoCooldownUntil = System.currentTimeMillis() + 2L * 60L * 1000L
                    aiSeoPrefs.edit()
                        .putLong("ai_seo_cooldown_until", aiSeoCooldownUntil)
                        .apply()
                    aiSeoQuotaBlocked = true
                    aiSeoMessage = "AI server is busy. Please wait 2 minutes before retrying."
                } else {
                    aiSeoMessage = "AI SEO failed [$errorType]: " +
                        (e.message ?: "Please try again later.").take(220)
                }
            } finally {
                aiSeoRequestInFlight = false
                aiSeoLoading = false
            }
        }
    }


    var existingVideo by remember { mutableStateOf<ExistingYouTubeVideo?>(null) }
    var existingVideoLoading by remember { mutableStateOf(false) }
    var existingVideoError by remember { mutableStateOf("") }

    var selectedThumbnailUri by remember { mutableStateOf<Uri?>(null) }
    var frameExtracting by remember { mutableStateOf(false) }
    var frameMessage by remember { mutableStateOf("") }
    var frameCycleIndex by remember(videoUri) { mutableStateOf(0) }
    var selectedFrameNumber by remember { mutableStateOf<Int?>(null) }
    var urlThumbnailLoading by remember { mutableStateOf(false) }
    var urlThumbnailMessage by remember { mutableStateOf("") }
    var thumbnailRequestId by remember { mutableStateOf(0) }
    val youtubeThumbnailOptions = remember(videoUrl) {
        extractYoutubeVideoId(videoUrl)?.let { getYoutubeThumbnailOptions(it) }.orEmpty()
    }
    var thumbnailRefreshKey by remember(videoUrl) {
        mutableStateOf(System.currentTimeMillis().toString())
    }
    var videoRefreshKey by remember(videoUrl) { mutableStateOf(0) }

    val thumbnailPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: SecurityException) {
            }
        }
        thumbnailRequestId += 1
        selectedThumbnailUri = uri
        selectedFrameNumber = null
    }
    var updateTitle by remember { mutableStateOf(true) }
    var updateDescription by remember { mutableStateOf(true) }
    var updateTags by remember { mutableStateOf(true) }

    var updateInProgress by remember { mutableStateOf(false) }
    var updateMessage by remember { mutableStateOf("") }

    DisposableEffect(activeWorkId) {
        val workId = activeWorkId
        if (workId == null) {
            onDispose { }
        } else {
            val observer = Observer<WorkInfo?> { info ->
                if (info != null) {
                    when (info.state) {
                        WorkInfo.State.ENQUEUED, WorkInfo.State.BLOCKED -> {
                            if (activeWorkMode == "upload") {
                                uploadInProgress = true
                                uploadMessage = "Waiting for background upload..."
                            } else if (activeWorkMode == "update") {
                                updateInProgress = true
                                updateMessage = "Waiting for background update..."
                            }
                        }
                        WorkInfo.State.RUNNING -> {
                            if (activeWorkMode == "upload") {
                                uploadInProgress = true
                                uploadProgress = info.progress.getInt(
                                    YouTubeBackgroundWorker.KEY_PROGRESS, uploadProgress
                                )
                                uploadMessage = "Uploading in background..."
                            } else if (activeWorkMode == "update") {
                                updateInProgress = true
                                updateMessage = "Updating in background..."
                            }
                        }
                        WorkInfo.State.SUCCEEDED -> {
                            val resultId = info.outputData.getString(
                                YouTubeBackgroundWorker.KEY_RESULT_VIDEO_ID
                            ).orEmpty()
                            val error = info.outputData.getString(
                                YouTubeBackgroundWorker.KEY_ERROR
                            ).orEmpty()
                            if (activeWorkMode == "upload") {
                                uploadInProgress = false
                                if (resultId.isNotBlank()) {
                                    uploadedVideoId = resultId
                                    uploadProgress = 100
                                }
                                uploadMessage = error.ifBlank {
                                    "Upload completed successfully!"
                                }
                            } else if (activeWorkMode == "update") {
                                updateInProgress = false
                                updateMessage = error.ifBlank {
                                    "Selected video details updated successfully!"
                                }
                                if (error.isBlank()) {
                                    videoRefreshKey += 1
                                }
                            }
                            workPrefs.edit().putBoolean("work_finished", true).apply()
                        }
                        WorkInfo.State.FAILED, WorkInfo.State.CANCELLED -> {
                            val error = info.outputData.getString(
                                YouTubeBackgroundWorker.KEY_ERROR
                            ) ?: "Background task failed. Please try again."
                            if (activeWorkMode == "upload") {
                                uploadInProgress = false
                                uploadMessage = error
                            } else if (activeWorkMode == "update") {
                                updateInProgress = false
                                updateMessage = error
                            }
                            workPrefs.edit().putBoolean("work_finished", true).apply()
                        }
                        else -> Unit
                    }
                }
            }
            WorkManager.getInstance(context)
                .getWorkInfoByIdLiveData(workId)
                .observeForever(observer)
            onDispose {
                WorkManager.getInstance(context)
                    .getWorkInfoByIdLiveData(workId)
                    .removeObserver(observer)
            }
        }
    }

    LaunchedEffect(videoUrl, accessToken, expectedChannelId) {
        updateMessage = ""
    }

    LaunchedEffect(videoUrl, accessToken, expectedChannelId, videoRefreshKey) {
        val videoId = extractYoutubeVideoId(videoUrl)
        val token = accessToken
        val channelId = expectedChannelId

        existingVideo = null
        existingVideoError = ""
        selectedThumbnailUri = null

        if (videoId != null && !token.isNullOrBlank() && !channelId.isNullOrBlank()) {
            existingVideoLoading = true

            Thread {
                try {
                    val result = fetchExistingYouTubeVideo(
                        accessToken = token,
                        videoId = videoId,
                        expectedChannelId = channelId
                    )

                    Handler(Looper.getMainLooper()).post {
                        existingVideo = result
                        originalVideoVisibility = result.privacyStatus
                        videoVisibility = result.privacyStatus
                        if (aiSeoGeneratedForUrl != videoUrl) {
                            title = result.title
                            description = result.description
                            tags = result.tags.joinToString(", ")
                        }
                        existingVideoLoading = false
                    }
                } catch (e: Exception) {
                    if (e is YouTubeApiException &&
                        e.statusCode == 401 &&
                        !expectedEmail.isNullOrBlank()
                    ) {
                        onRefreshAccessToken(token, expectedEmail, channelId) { refreshedToken ->
                            if (refreshedToken.isNullOrBlank()) {
                                existingVideoError = "Google authorization expired. Please reconnect your YouTube account and try again."
                                existingVideoLoading = false
                            } else {
                                existingVideoError = ""
                                Thread {
                                    try {
                                        val refreshedResult = fetchExistingYouTubeVideo(
                                            accessToken = refreshedToken,
                                            videoId = videoId,
                                            expectedChannelId = channelId
                                        )
                                        Handler(Looper.getMainLooper()).post {
                                            existingVideo = refreshedResult
                                            originalVideoVisibility = refreshedResult.privacyStatus
                                            videoVisibility = refreshedResult.privacyStatus
                                            if (aiSeoGeneratedForUrl != videoUrl) {
                                                title = refreshedResult.title
                                                description = refreshedResult.description
                                                tags = refreshedResult.tags.joinToString(", ")
                                            }
                                            existingVideoLoading = false
                                        }
                                    } catch (retryException: Exception) {
                                        Handler(Looper.getMainLooper()).post {
                                            existingVideoError = retryException.message
                                                ?: "Could not load existing YouTube video after refreshing authorization."
                                            existingVideoLoading = false
                                        }
                                    }
                                }.start()
                            }
                        }
                    } else {
                        Handler(Looper.getMainLooper()).post {
                            existingVideoError = e.message
                                ?: "Could not load existing YouTube video."
                            existingVideoLoading = false
                        }
                    }
                }
            }.start()
        } else {
            existingVideoLoading = false
        }
    }

    LaunchedEffect(autoSeoRequestId) {
        if (autoSeoRequestId > 0) {
            onAutoSeoConsumed()
            generateAiSeo()
        }
    }

    LaunchedEffect(videoUrl) {
        thumbnailRequestId += 1
        val requestId = thumbnailRequestId
        val imageUrl = youtubeThumbnailOptions.firstOrNull()?.second

        selectedThumbnailUri = null
        selectedFrameNumber = null
        urlThumbnailMessage = ""

        if (imageUrl != null) {
            urlThumbnailLoading = true
            urlThumbnailMessage = "Loading Standard thumbnail..."
            Thread {
                val result = downloadThumbnailToCache(context, imageUrl)
                Handler(Looper.getMainLooper()).post {
                    if (requestId == thumbnailRequestId) {
                        urlThumbnailLoading = false
                        if (result != null) {
                            selectedThumbnailUri = result
                            selectedFrameNumber = null
                            urlThumbnailMessage = "Standard thumbnail selected"
                        } else {
                            urlThumbnailMessage = "Could not download the thumbnail"
                        }
                    }
                }
            }.start()
        } else {
            urlThumbnailLoading = false
        }
    }

    fun copyText(label: String, value: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE)
                as android.content.ClipboardManager
        clipboard.setPrimaryClip(
            android.content.ClipData.newPlainText(label, value)
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
                .background(StudioBackground)
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        TextButton(colors = ButtonDefaults.textButtonColors(containerColor = White, contentColor = loveRed), onClick = onBack) {
            Text(
                if (isGujarati) "← પાછા જાઓ" else "← BACK",
                color = loveRed
            )
        }

        Spacer(Modifier.height(10.dp))

        Text(
            if (isGujarati) "ક્રિએટર ડેશબોર્ડ" else "CREATOR DASHBOARD",
            color = StudioText,
            fontSize = 25.sp,
            fontWeight = FontWeight.ExtraBold
        )

        Spacer(Modifier.height(6.dp))

        Text(
            if (isGujarati) "તમારા વિડિયો માટે કન્ટેન્ટ તૈયાર કરો"
            else "Prepare your YouTube content",
            color = StudioMuted,
            fontSize = 13.sp
        )

        Spacer(Modifier.height(20.dp))

        InfoPanel(
            if (isGujarati) "વિડિયોનો પ્રકાર" else "VIDEO TYPE",
            if (videoType == "short") "YouTube Shorts" else "Long Video"
        )

        Spacer(Modifier.height(10.dp))

        InfoPanel(
            if (isGujarati) "પસંદ કરેલો વિડિયો" else "SELECTED VIDEO",
            videoName.ifBlank { videoUrl }
        )

        Spacer(Modifier.height(22.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                if (isGujarati) "થંબનેલ આઇડિયા" else "THUMBNAIL IDEAS",
                color = StudioText,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                colors = whiteCheckboxColors,
                checked = updateTitle && updateDescription && updateTags,
                onCheckedChange = { checked ->
                    updateTitle = checked
                    updateDescription = checked
                    updateTags = checked
                }
            )
            Text(
                "All",
                color = StudioText,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
        }



        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(190.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(Color(0xFFE41B17), Color(0xFFE41B17))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        if (selectedThumbnailUri != null) {
                            AsyncImage(
                                model = selectedThumbnailUri,
                                contentDescription = "Selected thumbnail preview",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(110.dp)
                            )
                            if (selectedFrameNumber != null) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopStart)
                                        .padding(6.dp)
                                        .background(Color.White, RoundedCornerShape(6.dp))
                                        .padding(horizontal = 8.dp, vertical = 3.dp)
                                ) {
                                    Text(
                                        "$selectedFrameNumber",
                                        color = Color.Black,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            Text(
                                "+",
                                color = White,
                                fontSize = 32.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .clickable(
                                        enabled = !updateInProgress && !uploadInProgress
                                    ) {
                                        thumbnailPicker.launch(arrayOf("image/*"))
                                    }
                            )
                        } else {
                            Text(
                                "+",
                                color = White,
                                fontSize = 46.sp,
                                modifier = Modifier.clickable(
                                    enabled = !updateInProgress && !uploadInProgress
                                ) {
                                    thumbnailPicker.launch(arrayOf("image/*"))
                                }
                            )
                        }
                    }
                }
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(190.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(Color(0xFF741D35), Color(0xFF741D35))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(12.dp)
                ) {
                    Text(
                        "THUMBNAIL",
                        color = White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(12.dp))
                    Button(
                        enabled = videoUri != null && !frameExtracting &&
                            !updateInProgress && !uploadInProgress,
                        onClick = {
                            val sourceUri = videoUri
                            if (sourceUri != null) {
                                val nextFrameNumber = (frameCycleIndex % 4) + 1
                                frameExtracting = true
                                frameMessage = ""
                                Thread {
                                    val result = extractVideoFrame(context, sourceUri, nextFrameNumber)
                                    Handler(Looper.getMainLooper()).post {
                                        frameExtracting = false
                                        if (result != null) {
                                            thumbnailRequestId += 1
                                            frameCycleIndex = nextFrameNumber
                                            selectedFrameNumber = nextFrameNumber
                                            selectedThumbnailUri = result
                                            frameMessage = "Thumbnail $nextFrameNumber ready"
                                        } else {
                                            frameMessage = "Could not extract video frame"
                                        }
                                    }
                                }.start()
                            }
                        }
                    ) {
                        Text(if (frameExtracting) "EXTRACTING..." else "GET THUMBNAIL")
                    }
                    if (frameMessage.isNotBlank()) {
                        Spacer(Modifier.height(8.dp))
                        Text(frameMessage, color = White, fontSize = 11.sp)
                    }
                }
            }
        }

        if (urlThumbnailMessage.isNotBlank()) {
            Text(urlThumbnailMessage, color = StudioMuted, fontSize = 11.sp)
            Spacer(Modifier.height(16.dp))
        }

            Spacer(Modifier.height(24.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                colors = whiteCheckboxColors,
                checked = updateTitle, onCheckedChange = { updateTitle = it })
            Text(
                if (isGujarati) "વિડિયો ટાઇટલ" else "VIDEO TITLE",
                color = loveRed,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )

            TextButton(
                colors = ButtonDefaults.textButtonColors(containerColor = loveRed, contentColor = Color.White),onClick = { copyText("Video Title", title) }) {
                Text("COPY", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }

        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            modifier = Modifier.fillMaxWidth(),
        colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
            focusedBorderColor = loveRed,
            unfocusedBorderColor = StudioBorder,
            focusedLabelColor = loveRed,
            unfocusedLabelColor = StudioMuted,
            focusedTextColor = StudioText,
            unfocusedTextColor = StudioText,
            cursorColor = loveRed
        ),
            label = { Text("Edit your title") },
            singleLine = true
        )

        Spacer(Modifier.height(22.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                colors = whiteCheckboxColors,
                checked = updateDescription, onCheckedChange = { updateDescription = it })
            Text(
                if (isGujarati) "વિડિયો વર્ણન" else "DESCRIPTION",
                color = loveRed,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )

            TextButton(
                colors = ButtonDefaults.textButtonColors(containerColor = loveRed, contentColor = Color.White),
                onClick = { copyText("Video Description", description) }
            ) {
                Text("COPY", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }

        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            modifier = Modifier.fillMaxWidth().height(180.dp),
        colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
            focusedBorderColor = loveRed,
            unfocusedBorderColor = StudioBorder,
            focusedLabelColor = loveRed,
            unfocusedLabelColor = StudioMuted,
            focusedTextColor = StudioText,
            unfocusedTextColor = StudioText,
            cursorColor = loveRed
        ),
            label = { Text("Edit your description") },
            minLines = 4
        )

        Spacer(Modifier.height(22.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                colors = whiteCheckboxColors,
                checked = updateTags, onCheckedChange = { updateTags = it })
            Text(
                if (isGujarati) "કીવર્ડ્સ અને ટેગ્સ" else "SEO KEYWORDS & TAGS",
                color = loveRed,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )

            TextButton(
                colors = ButtonDefaults.textButtonColors(containerColor = loveRed, contentColor = Color.White),onClick = { copyText("YouTube Tags", tags) }) {
                Text("COPY", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }

        OutlinedTextField(
            value = tags,
            onValueChange = { tags = it },
            modifier = Modifier.fillMaxWidth(),
        colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
            focusedBorderColor = loveRed,
            unfocusedBorderColor = StudioBorder,
            focusedLabelColor = loveRed,
            unfocusedLabelColor = StudioMuted,
            focusedTextColor = StudioText,
            unfocusedTextColor = StudioText,
            cursorColor = loveRed
        ),
            label = { Text("Edit your tags") },
            minLines = 2
        )

        Spacer(Modifier.height(18.dp))


        Spacer(Modifier.height(24.dp))


            Spacer(Modifier.height(16.dp))

                    Button(
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !aiSeoLoading && !aiSeoRequestInFlight &&
                            !aiSeoQuotaBlocked && aiSeoGeneratedForUrl != videoUrl &&
                            videoUrl.isNotBlank() &&
                            extractYoutubeVideoId(videoUrl) != null,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = loveRed,
                            contentColor = Color.White,
                            disabledContainerColor = Color(0xFFFFB3B0),
                            disabledContentColor = Color.White
                        ),
                        onClick = { generateAiSeo() }
                    ) {
                        Text(
                            if (aiSeoLoading) "ANALYZING VIDEO..."
                            else "GENERATE AI SEO",
                            fontWeight = FontWeight.Bold
                        )
                    }

                    if (aiSeoMessage.isNotBlank()) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            aiSeoMessage,
                            color = if (
                                aiSeoMessage.startsWith("AI SEO failed") ||
                                aiSeoMessage.contains("quota", ignoreCase = true)
                            ) Color(0xFFB3261E) else loveRed,
                            fontSize = 12.sp
                        )
                    }

                    Spacer(Modifier.height(16.dp))

                    Button(
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !aiTestLoading,

                    colors = ButtonDefaults.buttonColors(
                         containerColor = loveRed,
                         contentColor = Color.White,
                         disabledContainerColor = Color(0xFFFFB3B0),
                         disabledContentColor = Color.White
                    ),
                    onClick = {
                        aiTestScope.launch {
                            aiTestLoading = true
                            aiTestMessage = "Connecting to Firebase AI Logic..."
                            try {
                                aiTestMessage =
                                    FirebaseAiService.generateConnectionTest()
                            } catch (e: Exception) {
                                aiTestMessage = "AI test failed: " +
                                    (e.message ?: e.javaClass.simpleName).take(220)
                            } finally {
                                aiTestLoading = false
                            }
                        }
                    }
                    ) {
                        Text(
                            if (aiTestLoading) "TESTING AI..."
                            else "TEST AI CONNECTION",
                            fontWeight = FontWeight.Bold
                        )
                    }

                    if (aiTestMessage.isNotBlank()) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            aiTestMessage,
                            color = if (aiTestMessage.startsWith("AI test failed"))
                                Color(0xFFB3261E) else loveRed,
                            fontSize = 12.sp
                        )
                    }

                    Spacer(Modifier.height(20.dp))

                    Text("EDIT EXISTING YOUTUBE VIDEO", color = StudioText, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Text(
                "Paste your own YouTube video link above to load its current details. This edits the existing video; it does not upload the video again.",
                color = StudioMuted,
                fontSize = 12.sp
            )
            Spacer(Modifier.height(10.dp))

            when {
                videoUrl.isBlank() -> Text("Enter a YouTube video URL on the previous screen.", color = StudioMuted, fontSize = 12.sp)
                extractYoutubeVideoId(videoUrl) == null -> Text("Please enter a valid YouTube video URL.", color = Color(0xFF9A6500), fontSize = 12.sp)
                existingVideoLoading -> Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(color = ProgressGreen, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                    Spacer(Modifier.width(10.dp))
                    Text("Loading your existing video details...", color = StudioMuted, fontSize = 12.sp)
                }
                existingVideoError.isNotBlank() -> Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(existingVideoError, color = Color(0xFFB3261E), fontSize = 12.sp)
                    Button(onClick = onReconnect) {
                        Text("RECONNECT GOOGLE")
                    }
                }
                existingVideo != null -> Text("Existing video loaded: ${existingVideo!!.title}", color = Color(0xFF218447), fontSize = 12.sp)
                accessToken.isNullOrBlank() || expectedChannelId.isNullOrBlank() -> Text("Connect your Google account to load your channel video.", color = Color(0xFF9A6500), fontSize = 12.sp)
            }

            existingVideo?.thumbnailUrl?.let { thumbnail ->
                Spacer(Modifier.height(10.dp))
                AsyncImage(
                    model = Uri.parse(thumbnail).buildUpon()
                        .appendQueryParameter("refresh", thumbnailRefreshKey)
                        .build(),
                    contentDescription = "Current YouTube thumbnail",
                    modifier = Modifier.fillMaxWidth().height(180.dp)
                )
            }

            if (existingVideo != null) {
                Spacer(Modifier.height(14.dp))

                  Button(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(50),
        colors = ButtonDefaults.buttonColors(
            containerColor = loveRed,
            contentColor = Color.White,
            disabledContainerColor = StudioSurfaceAlt,
            disabledContentColor = StudioMuted
        ),
                      enabled = !updateInProgress &&
                            !uploadInProgress &&
                            activeWorkId == null &&
                          !accessToken.isNullOrBlank() &&
            (!updateTitle || title.isNotBlank()) &&
            (updateTitle || updateDescription || updateTags || updateVisibility || selectedThumbnailUri != null),
                      onClick = {
                          val video = existingVideo
                          val token = accessToken
                          val selectedImage = selectedThumbnailUri

                          if (video == null || token.isNullOrBlank()) {
                              updateMessage =
                                  "Load your existing video and connect your account first."
                          } else if (updateTitle && title.isBlank()) {
                              updateMessage = "Please enter a video title."
                          } else if (
                        updateVisibility &&
                        videoVisibility == "schedule" &&
                        videoScheduleAt <= System.currentTimeMillis()
                    ) {
                        updateMessage = "Please choose a future schedule date and time."
                    } else {
                              val newTitle =
                                  if (updateTitle) title.trim() else video.title
                              val newDescription =
                                  if (updateDescription) description
                                  else video.description
                              val newTags =
                                  if (updateTags) {
                                      tags.split(",")
                                          .map { it.trim() }
                                          .filter { it.isNotBlank() }
                                  } else {
                                      video.tags
                                  }

                              updateMessage = "Preparing background update..."

                                val requestData = workDataOf(
                                    YouTubeBackgroundWorker.KEY_MODE to "update",
                                    YouTubeBackgroundWorker.KEY_TOKEN to token,
                                    YouTubeBackgroundWorker.KEY_VIDEO_ID to video.id,
                                    YouTubeBackgroundWorker.KEY_CHANNEL_ID to video.channelId,
                                    YouTubeBackgroundWorker.KEY_UPDATE_TITLE to updateTitle,
                                    YouTubeBackgroundWorker.KEY_UPDATE_DESCRIPTION to updateDescription,
                                    YouTubeBackgroundWorker.KEY_UPDATE_TAGS to updateTags,
                                    YouTubeBackgroundWorker.KEY_UPDATE_VISIBILITY to updateVisibility,
                                    YouTubeBackgroundWorker.KEY_VISIBILITY to (videoVisibility),
                                    YouTubeBackgroundWorker.KEY_SCHEDULE_PUBLISH_AT to videoScheduleAt,
                                    YouTubeBackgroundWorker.KEY_TITLE to newTitle,
                                    YouTubeBackgroundWorker.KEY_DESCRIPTION to newDescription,
                                    YouTubeBackgroundWorker.KEY_TAGS to org.json.JSONArray(newTags).toString(),
                                    YouTubeBackgroundWorker.KEY_THUMBNAIL_URI to selectedImage?.toString()
                                )

                                val request = OneTimeWorkRequestBuilder<YouTubeBackgroundWorker>()
                                    .setInputData(requestData)
                                    .addTag("youtube_background_task")
                                    .build()
                                workPrefs.edit()
                                    .putString("task_${request.id}_mode", "update")
                                    .putString("task_${request.id}_title", newTitle)
                                    .putString("task_${request.id}_video_id", video.id)
                                    .apply()
                                activeWorkMode = "update"
                                workPrefs.edit()
                                    .putString("work_id", request.id.toString())
                                    .putString("work_mode", "update")
                                    .putBoolean("work_finished", false)
                                    .apply()
                                updateInProgress = true
                                activeWorkId = request.id
                                WorkManager.getInstance(context).enqueue(request)
                          }
                      }
                  ) {
                      if (updateInProgress) {
                          CircularProgressIndicator(
                                color = ProgressGreen,
                              modifier = Modifier.size(18.dp),
                              strokeWidth = 2.dp
                          )
                      } else {
                          Text("UPDATE SELECTED DETAILS ON YOUTUBE")
                      }
                  }

                if (updateMessage.isNotBlank()) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        updateMessage,
                        color = if (updateMessage.contains("successfully", ignoreCase = true))
                            Color(0xFF218447) else Color(0xFF9A6500),
                        fontSize = 12.sp
                    )
                }
            }

        TextButton(
            onClick = { videoVisibilityDialogOpen = true },
            enabled = !isExistingYouTubeVideo || (!existingVideoLoading && existingVideo != null),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Text(
                "Visibility: " + videoVisibility.replaceFirstChar { it.uppercase() },
                color = StudioRed,
                fontWeight = FontWeight.Bold
            )
        }

        if (videoVisibilityDialogOpen) {
            AlertDialog(
                onDismissRequest = { videoVisibilityDialogOpen = false },
                containerColor = Color.White,
                title = {
                    Text(
                        if (isGujarati) "વિડિયો Visibility" else "Video Visibility",
                        color = StudioText,
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        val options = buildList {
                            add("public" to "Public")
                            add("private" to "Private")
                            add("unlisted" to "Unlisted")
                            if (!isExistingYouTubeVideo) add("schedule" to "Schedule")
                        }

                        options.forEach { (value, label) ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        videoVisibility = value
                                        videoScheduleMessage = ""
                                        if (value == "schedule" &&
                                            videoScheduleAt <= System.currentTimeMillis()
                                        ) openVideoSchedulePicker()
                                    }
                                    .padding(vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = videoVisibility == value,
                                    onClick = {
                                        videoVisibility = value
                                        videoScheduleMessage = ""
                                        if (value == "schedule" &&
                                            videoScheduleAt <= System.currentTimeMillis()
                                        ) openVideoSchedulePicker()
                                    },
                                    colors = RadioButtonDefaults.colors(
                                        selectedColor = StudioRed
                                    )
                                )
                                Text(label, color = StudioText)
                            }
                        }

                        if (videoVisibility == "schedule" && !isExistingYouTubeVideo) {
                            Text(
                                if (videoScheduleAt > 0L) {
                                    java.text.SimpleDateFormat(
                                        "dd MMM yyyy, hh:mm a",
                                        java.util.Locale.getDefault()
                                    ).format(java.util.Date(videoScheduleAt))
                                } else {
                                    if (isGujarati) "તારીખ અને સમય પસંદ કરો"
                                    else "Choose date and time"
                                },
                                color = StudioMuted,
                                fontSize = 12.sp
                            )
                            TextButton(onClick = { openVideoSchedulePicker() }) {
                                Text(
                                    if (isGujarati) "તારીખ / સમય પસંદ કરો"
                                    else "Choose date / time",
                                    color = StudioRed
                                )
                            }
                            if (videoScheduleMessage.isNotBlank()) {
                                Text(
                                    videoScheduleMessage,
                                    color = Color(0xFF9A6500),
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(
                        onClick = { videoVisibilityDialogOpen = false },
                        enabled = videoVisibility != "schedule" ||
                            videoScheduleAt > System.currentTimeMillis()
                    ) {
                        Text(
                            if (isGujarati) "પૂર્ણ" else "Done",
                            color = StudioRed
                        )
                    }
                }
            )
        }
        Spacer(Modifier.height(16.dp))
        if (videoUri != null && extractYoutubeVideoId(videoUrl) == null) {
            Spacer(Modifier.height(24.dp))

Text(
            if (isGujarati) "યુટ્યુબ પર વિડિયો અપલોડ કરો"
            else "UPLOAD VIDEO TO YOUTUBE",
            color = StudioText,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(8.dp))

        Text(
            if (videoUri == null) {
                "Upload માટે તમારા ફોનમાંથી વિડિયો પસંદ કરો."
            } else if (accessToken.isNullOrBlank()) {
                "Upload કરવા માટે પહેલાં Google account connect કરો."
            } else {
                val visibilityLabel = when (videoVisibility) {
                    "public" -> if (isGujarati) "જાહેર" else "Public"
                    "private" -> if (isGujarati) "ખાનગી" else "Private"
                    "unlisted" -> if (isGujarati) "અસૂચિબદ્ધ" else "Unlisted"
                    "schedule" -> if (isGujarati) "શેડ્યૂલ" else "Scheduled"
                    else -> videoVisibility
                }
                if (isGujarati) {
                    "આ વિડિયો $visibilityLabel તરીકે અપલોડ થશે."
                } else {
                    "This video will be uploaded as $visibilityLabel."
                }
            },
            color = StudioMuted,
            fontSize = 12.sp
        )

        Spacer(Modifier.height(12.dp))

        Button(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(0.dp),
            shape = RoundedCornerShape(50),
    colors = ButtonDefaults.buttonColors(
        containerColor = loveRed,
        contentColor = Color.White,
        disabledContainerColor = StudioSurfaceAlt,
        disabledContentColor = StudioMuted
    ),
            enabled = !uploadInProgress &&
                            !updateInProgress &&
                            activeWorkId == null &&
                            videoUri != null &&
                !accessToken.isNullOrBlank() &&
        title.isNotBlank(),
    onClick = {
                val uri = videoUri
                val token = accessToken
                val uploadTitle = title.trim()
                val uploadDescription = description
                val uploadTags = tags.split(",")
                        .map { it.trim() }
                        .filter { it.isNotBlank() }
                    val thumbnailUri = selectedThumbnailUri
                    val selectedVideoType = videoType

                if (uri != null && !token.isNullOrBlank()) {
                    if (uploadTitle.isBlank()) {
                        uploadMessage = "Please enter a video title."
                    } else if (
                        videoVisibility == "schedule" &&
                        videoScheduleAt <= System.currentTimeMillis()
                    ) {
                        uploadMessage = "Please choose a future schedule date and time."
                    } else {
                        uploadInProgress = true
                        uploadProgress = 0
                        uploadMessage = "Preparing upload..."
                        uploadedVideoId = ""

                        val requestData = workDataOf(
                                    YouTubeBackgroundWorker.KEY_MODE to "upload",
                                    YouTubeBackgroundWorker.KEY_VIDEO_URI to uri.toString(),
                                    YouTubeBackgroundWorker.KEY_TOKEN to token,
                                    YouTubeBackgroundWorker.KEY_TITLE to uploadTitle,
                                    YouTubeBackgroundWorker.KEY_DESCRIPTION to uploadDescription,
                                    YouTubeBackgroundWorker.KEY_TAGS to org.json.JSONArray(uploadTags).toString(),
                                    YouTubeBackgroundWorker.KEY_VIDEO_TYPE to selectedVideoType,
                                    YouTubeBackgroundWorker.KEY_VISIBILITY to (videoVisibility),
                                    YouTubeBackgroundWorker.KEY_SCHEDULE_PUBLISH_AT to videoScheduleAt,
                                    YouTubeBackgroundWorker.KEY_THUMBNAIL_URI to thumbnailUri?.toString()
                                )

                                val request = OneTimeWorkRequestBuilder<YouTubeBackgroundWorker>()
                                    .setInputData(requestData)
                                    .addTag("youtube_background_task")
                                    .build()
                                workPrefs.edit()
                                    .putString("task_${request.id}_mode", "upload")
                                    .putString("task_${request.id}_title", uploadTitle)
                                    .apply()
                                uploadProgress = 0
                                uploadMessage = "Preparing background upload..."
                                activeWorkMode = "upload"
                                workPrefs.edit()
                                    .putString("work_id", request.id.toString())
                                    .putString("work_mode", "upload")
                                    .putBoolean("work_finished", false)
                                    .apply()
                                uploadInProgress = true
                                activeWorkId = request.id
                                WorkManager.getInstance(context).enqueue(request)
                    }
                }
            }
        ) {
            val showProgress = uploadInProgress || uploadedVideoId.isNotBlank()
            val progressFraction = (uploadProgress / 100f).coerceIn(0f, 1f)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .clip(RoundedCornerShape(50))
                    .background(if (showProgress) Color(0xFF26352D) else loveRed),
                contentAlignment = Alignment.Center
            ) {
                if (showProgress) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progressFraction)
                            .fillMaxHeight()
                            .background(ProgressGreen)
                            .align(Alignment.CenterStart)
                    )
                }
                Text(
                    when {
                        uploadInProgress -> "UPLOADING $uploadProgress%"
                        uploadedVideoId.isNotBlank() -> "UPLOAD COMPLETE 100%"
                        else -> "UPLOAD TO YOUTUBE"
                    },
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        if (uploadMessage.isNotBlank()) {
            Spacer(Modifier.height(10.dp))
            Text(
                uploadMessage,
                color = if (uploadedVideoId.isNotBlank()) Color(0xFF218447)
                    else Color(0xFF9A6500),
                fontSize = 13.sp
            )
        }

        if (uploadedVideoId.isNotBlank()) {
            val uploadedUrl =
                "https://www.youtube.com/watch?v=$uploadedVideoId"

            Spacer(Modifier.height(8.dp))
            Button(
                onClick = { copyText("YouTube video URL", uploadedUrl) },
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 6.dp)
            ) {
                Text("COPY", color = Color.Black, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(Modifier.height(20.dp))
Text(
            if (isGujarati) "નોંધ: આ નમૂનાનું કન્ટેન્ટ છે. AI વિશ્લેષણ પછી ઉમેરાશે."
            else "Note: This is sample content. AI analysis will be added later.",
            color = Color(0xFF9A6500),
            fontSize = 12.sp
        )

        Spacer(Modifier.height(20.dp))
        }

    }
}

@Composable
private fun InfoPanel(
    title: String,
    value: String
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
            StudioSurface,
                RoundedCornerShape(14.dp)
            )
            .padding(16.dp)
    ) {
        Text(
            title,
            color = StudioMuted,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(7.dp))

        Text(
            value,
            color = StudioText,
            fontSize = 14.sp
        )
    }
}


private fun uploadVideoToYouTube(
    context: Context,
    videoUri: Uri,
    accessToken: String,
    title: String,
    description: String,
    tags: List<String>,
    visibility: String,
    schedulePublishAt: Long,
    onProgress: (Int) -> Unit
): String {
    var totalSize = -1L

    context.contentResolver.query(
        videoUri,
        arrayOf(OpenableColumns.SIZE),
        null,
        null,
        null
    )?.use { cursor ->
        if (cursor.moveToFirst()) {
            val sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE)
            if (sizeIndex >= 0 && !cursor.isNull(sizeIndex)) {
                totalSize = cursor.getLong(sizeIndex)
            }
        }
    }

    if (totalSize <= 0L) {
        throw IllegalStateException("Could not read video file size.")
    }

    val mimeType = context.contentResolver.getType(videoUri)
        ?: "video/mp4"

    val normalizedVisibility = visibility.lowercase()
    val status = JSONObject()
    when (normalizedVisibility) {
        "public", "private", "unlisted" -> {
            status.put("privacyStatus", normalizedVisibility)
        }
        "schedule" -> {
            if (schedulePublishAt <= System.currentTimeMillis()) {
                throw IllegalStateException("Please choose a future schedule date and time.")
            }
            val publishAt = java.text.SimpleDateFormat(
                "yyyy-MM-dd'T'HH:mm:ssXXX",
                java.util.Locale.US
            ).format(java.util.Date(schedulePublishAt))
            status.put("privacyStatus", "private")
                .put("publishAt", publishAt)
        }
        else -> throw IllegalStateException("Invalid video visibility setting.")
    }

    val metadata = JSONObject()
        .put(
            "snippet",
            JSONObject()
                .put("title", title)
                .put("description", description)
                .put("tags", org.json.JSONArray(tags))
                .put("categoryId", "22")
        )
        .put("status", status)

    val initConnection = (
        URL("https://www.googleapis.com/upload/youtube/v3/videos?uploadType=resumable&part=snippet,status")
            .openConnection() as HttpURLConnection
        )

    val sessionUrl: String

    try {
        initConnection.requestMethod = "POST"
        initConnection.connectTimeout = 30000
        initConnection.readTimeout = 30000
        initConnection.doOutput = true
        initConnection.setRequestProperty(
            "Authorization",
            "Bearer $accessToken"
        )
        initConnection.setRequestProperty(
            "Content-Type",
            "application/json; charset=UTF-8"
        )
        initConnection.setRequestProperty(
            "X-Upload-Content-Type",
            mimeType
        )
        initConnection.setRequestProperty(
            "X-Upload-Content-Length",
            totalSize.toString()
        )

        val body = metadata.toString().toByteArray(Charsets.UTF_8)
        initConnection.setFixedLengthStreamingMode(body.size)

        initConnection.outputStream.use { output ->
            output.write(body)
        }

        val responseCode = initConnection.responseCode
        if (responseCode !in 200..299) {
            val error = initConnection.errorStream
                ?.bufferedReader()
                ?.use { it.readText() }
                .orEmpty()

            throw IllegalStateException(
                "YouTube upload setup failed ($responseCode): $error"
            )
        }

        sessionUrl = initConnection.getHeaderField("Location")
            ?: throw IllegalStateException(
                "YouTube did not provide an upload session."
            )
    } finally {
        initConnection.disconnect()
    }

    val input = context.contentResolver.openInputStream(videoUri)
        ?: throw IllegalStateException("Could not open selected video.")

    input.use { stream ->
        var offset = 0L
        val chunkSize = 1024 * 1024

        while (offset < totalSize) {
            val length = minOf(
                chunkSize.toLong(),
                totalSize - offset
            ).toInt()

            val chunk = ByteArray(length)
            var bytesRead = 0

            while (bytesRead < length) {
                val count = stream.read(
                    chunk,
                    bytesRead,
                    length - bytesRead
                )

                if (count < 0) {
                    throw IllegalStateException(
                        "Video file ended unexpectedly."
                    )
                }

                bytesRead += count
            }

            val end = offset + length - 1
            val connection = (
                URL(sessionUrl).openConnection()
                    as HttpURLConnection
                )

            try {
                connection.requestMethod = "PUT"
                connection.connectTimeout = 30000
                connection.readTimeout = 120000
                connection.doOutput = true
                connection.setRequestProperty(
                    "Content-Type",
                    mimeType
                )
                connection.setRequestProperty(
                    "Content-Range",
                    "bytes $offset-$end/$totalSize"
                )
                connection.setFixedLengthStreamingMode(length)

                connection.outputStream.use { output ->
                    output.write(chunk)
                }

                val responseCode = connection.responseCode

                if (responseCode == 308) {
    val rangeHeader = connection.getHeaderField("Range")
    val acknowledgedEnd = rangeHeader
        ?.substringAfterLast("-")
        ?.toLongOrNull()

    if (acknowledgedEnd == null) {
        throw IllegalStateException(
            "YouTube did not confirm the uploaded video chunk."
        )
    }

    val acknowledgedOffset = acknowledgedEnd + 1
    val expectedOffset = offset + length

    if (acknowledgedOffset != expectedOffset) {
        throw IllegalStateException(
            "YouTube confirmed an incomplete chunk. Please retry the upload."
        )
    }

    offset = acknowledgedOffset
    onProgress(
        ((offset * 100) / totalSize).toInt()
            .coerceIn(0, 99)
    )
} else if (responseCode in 200..299) {
                    val response = connection.inputStream
                        .bufferedReader()
                        .use { it.readText() }

                    val videoId = JSONObject(response)
                        .optString("id")

                    if (videoId.isBlank()) {
                        throw IllegalStateException(
                            "Upload finished but YouTube returned no video ID."
                        )
                    }

                    onProgress(100)
                    return videoId
                } else {
                    val error = connection.errorStream
                        ?.bufferedReader()
                        ?.use { it.readText() }
                        .orEmpty()

                    throw IllegalStateException(
                        "YouTube upload failed ($responseCode): $error"
                    )
                }
            } finally {
                connection.disconnect()
            }
        }
    }

    throw IllegalStateException(
        "Upload ended without a YouTube video ID."
    )
}

private fun getYoutubeThumbnailOptions(videoId: String): List<Pair<String, String>> {
    return listOf(
        "Standard quality" to "https://img.youtube.com/vi/$videoId/hqdefault.jpg"
    )
}

private fun downloadThumbnailToCache(context: Context, imageUrl: String): Uri? {
    return try {
        val connection = URL(imageUrl).openConnection() as HttpURLConnection
        connection.connectTimeout = 15000
        connection.readTimeout = 15000
        connection.requestMethod = "GET"

        try {
            if (connection.responseCode !in 200..299) return null
            val file = File(context.cacheDir, "youtube_thumbnail_${System.currentTimeMillis()}.jpg")
            connection.inputStream.use { input ->
                file.outputStream().use { output -> input.copyTo(output) }
            }
            Uri.fromFile(file)
        } finally {
            connection.disconnect()
        }
    } catch (_: Exception) {
        null
    }
}


class YouTubeBackgroundWorker(
    context: Context,
    params: WorkerParameters
) : Worker(context, params) {

    companion object {
        const val KEY_MODE = "mode"
        const val KEY_VIDEO_URI = "video_uri"
        const val KEY_THUMBNAIL_URI = "thumbnail_uri"
        const val KEY_TOKEN = "access_token"
        const val KEY_TITLE = "title"
        const val KEY_DESCRIPTION = "description"
        const val KEY_TAGS = "tags"
        const val KEY_VIDEO_TYPE = "video_type"
        const val KEY_VIDEO_ID = "video_id"
        const val KEY_CHANNEL_ID = "channel_id"
        const val KEY_UPDATE_TITLE = "update_title"
        const val KEY_UPDATE_DESCRIPTION = "update_description"
        const val KEY_UPDATE_TAGS = "update_tags"
        const val KEY_UPDATE_VISIBILITY = "update_visibility"
        const val KEY_VISIBILITY = "visibility"
        const val KEY_SCHEDULE_PUBLISH_AT = "schedule_publish_at"
        const val KEY_PROGRESS = "progress"
        const val KEY_RESULT_VIDEO_ID = "result_video_id"
        const val KEY_ERROR = "error"

        private const val CHANNEL_ID = "youtube_background_tasks"
        private const val NOTIFICATION_ID = 7314
    }

    private fun foregroundInfo(message: String, progress: Int? = null): ForegroundInfo {
        val manager = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE)
            as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            manager.createNotificationChannel(
                NotificationChannel(
                    CHANNEL_ID,
                    "YouTube uploads and updates",
                    NotificationManager.IMPORTANCE_LOW
                )
            )
        }

        val builder = NotificationCompat.Builder(applicationContext, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.stat_sys_upload)
            .setContentTitle("KHUSHAL BLOG")
            .setContentText(message)
            .setOngoing(true)
            .setOnlyAlertOnce(true)

        if (progress == null) {
            builder.setProgress(0, 0, true)
        } else {
            builder.setProgress(100, progress.coerceIn(0, 100), false)
        }

        val notification = builder.build()

        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ForegroundInfo(
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
            )
        } else {
            ForegroundInfo(NOTIFICATION_ID, notification)
        }
    }

    private fun requestBackgroundAccessToken(invalidToken: String? = null): String? {
        val client = Identity.getAuthorizationClient(applicationContext)

        if (!invalidToken.isNullOrBlank()) {
            Tasks.await(
                client.clearToken(
                    ClearTokenRequest.builder()
                        .setToken(invalidToken)
                        .build()
                )
            )
        }

        val request = AuthorizationRequest.builder()
            .setRequestedScopes(listOf(
                Scope("https://www.googleapis.com/auth/youtube.upload"),
                Scope("https://www.googleapis.com/auth/youtube.force-ssl"),
                Scope("https://www.googleapis.com/auth/youtube.readonly"),
                Scope("https://www.googleapis.com/auth/userinfo.email")
            ))
            .build()

        val result = Tasks.await(client.authorize(request))
        if (result.hasResolution()) return null
        return result.accessToken?.takeIf { it.isNotBlank() }
    }

    override fun doWork(): Result {
        val inputToken = inputData.getString(KEY_TOKEN)
            ?: return Result.failure(errorData("Google access token is missing."))

        return try {
            setForegroundAsync(foregroundInfo("Preparing YouTube task...")).get()

            when (inputData.getString(KEY_MODE)) {
                "upload" -> performUpload(inputToken)

                "update" -> {
                    var token = try {
                        requestBackgroundAccessToken()
                    } catch (_: Exception) {
                        null
                    } ?: inputToken

                    try {
                        performUpdate(token)
                    } catch (e: YouTubeApiException) {
                        if (e.statusCode != 401) throw e

                        token = requestBackgroundAccessToken(token)
                            ?: return Result.failure(
                                errorData("Google authorization needs attention. Open the app, reconnect your YouTube account, and try UPDATE again.")
                            )

                        performUpdate(token)
                    }
                }

                else -> Result.failure(errorData("Unknown YouTube task."))
            }
        } catch (e: Exception) {
            Result.failure(errorData(e.message ?: "YouTube task failed."))
        }
    }

    private fun performUpload(token: String): Result {
        val uri = inputData.getString(KEY_VIDEO_URI)?.let(Uri::parse)
            ?: return Result.failure(errorData("Selected video is unavailable."))

        val title = inputData.getString(KEY_TITLE).orEmpty()
        if (title.isBlank()) return Result.failure(errorData("Please enter a video title."))

        val description = inputData.getString(KEY_DESCRIPTION).orEmpty()
        val tags = try {
            val array = org.json.JSONArray(inputData.getString(KEY_TAGS).orEmpty())
            List(array.length()) { array.optString(it) }
        } catch (_: Exception) {
            emptyList()
        }

        val videoType = inputData.getString(KEY_VIDEO_TYPE).orEmpty()
        val thumbnailUri = inputData.getString(KEY_THUMBNAIL_URI)?.let(Uri::parse)

        val videoId = uploadVideoToYouTube(
            context = applicationContext,
            videoUri = uri,
            accessToken = token,
            title = title,
            description = description,
            tags = tags,
            visibility = inputData.getString(KEY_VISIBILITY) ?: "public",
            schedulePublishAt = inputData.getLong(KEY_SCHEDULE_PUBLISH_AT, 0L)
        ) { percent ->
            setProgressAsync(Data.Builder().putInt(KEY_PROGRESS, percent).build())
            setForegroundAsync(foregroundInfo("Uploading video: $percent%", percent))
        }

        if (thumbnailUri != null) {
            try {
                if (videoType == "short") {
                    setForegroundAsync(foregroundInfo("Waiting for YouTube Shorts processing...")).get()
                    waitForYouTubeVideoProcessing(token, videoId)
                }

                setForegroundAsync(foregroundInfo("Uploading thumbnail...")).get()
                uploadYouTubeThumbnail(
                    applicationContext,
                    token,
                    videoId,
                    thumbnailUri
                )
            } catch (e: Exception) {
                return Result.success(
                    Data.Builder()
                        .putString(KEY_RESULT_VIDEO_ID, videoId)
                        .putString(KEY_ERROR, "Video uploaded, but thumbnail failed: ${e.message}")
                        .build()
                )
            }
        }

        return Result.success(
            Data.Builder()
                .putString(KEY_RESULT_VIDEO_ID, videoId)
                .putString(KEY_ERROR, "")
                .build()
        )
    }

    private fun performUpdate(token: String): Result {
        val videoId = inputData.getString(KEY_VIDEO_ID).orEmpty()
        val channelId = inputData.getString(KEY_CHANNEL_ID).orEmpty()
        if (videoId.isBlank() || channelId.isBlank()) {
            return Result.failure(errorData("Existing YouTube video information is missing."))
        }

        setForegroundAsync(foregroundInfo("Updating YouTube video...")).get()

        val existing = fetchExistingYouTubeVideo(
            accessToken = token,
            videoId = videoId,
            expectedChannelId = channelId
        ) ?: return Result.failure(errorData("Could not load the existing YouTube video."))

        val updateTitle = inputData.getBoolean(KEY_UPDATE_TITLE, true)
        val updateDescription = inputData.getBoolean(KEY_UPDATE_DESCRIPTION, true)
        val updateTags = inputData.getBoolean(KEY_UPDATE_TAGS, true)
        val updateVisibility = inputData.getBoolean(KEY_UPDATE_VISIBILITY, false)

        val visibility = if (updateVisibility) {
            inputData.getString(KEY_VISIBILITY) ?: "public"
        } else {
            null
        }
        val schedulePublishAt = inputData.getLong(KEY_SCHEDULE_PUBLISH_AT, 0L)

        if (updateTitle || updateDescription || updateTags || updateVisibility) {
            val tags = try {
                val array = org.json.JSONArray(inputData.getString(KEY_TAGS).orEmpty())
                List(array.length()) { array.optString(it) }
            } catch (_: Exception) {
                emptyList()
            }

            updateExistingYouTubeVideo(
                accessToken = token,
                existing = existing,
                title = if (updateTitle) inputData.getString(KEY_TITLE).orEmpty() else existing.title,
                description = if (updateDescription) inputData.getString(KEY_DESCRIPTION).orEmpty() else existing.description,
                tags = if (updateTags) tags else existing.tags,
                updateSnippet = updateTitle || updateDescription || updateTags,
                visibility = visibility,
                schedulePublishAt = schedulePublishAt
            )
        }

        val thumbnailUri = inputData.getString(KEY_THUMBNAIL_URI)?.let(Uri::parse)
        if (thumbnailUri != null) {
            setForegroundAsync(foregroundInfo("Updating YouTube thumbnail...")).get()
            uploadYouTubeThumbnail(applicationContext, token, videoId, thumbnailUri)
        }

        return Result.success(
            Data.Builder()
                .putString(KEY_RESULT_VIDEO_ID, videoId)
                .putString(KEY_ERROR, "")
                .build()
        )
    }

    private fun errorData(message: String): Data =
        Data.Builder().putString(KEY_ERROR, message).build()
}

private fun extractYoutubeVideoId(rawUrl: String): String? {
    return try {
        val uri = Uri.parse(rawUrl.trim())
        val host = uri.host?.lowercase() ?: return null

        val allowedHosts = setOf(
            "youtube.com",
            "www.youtube.com",
            "m.youtube.com",
            "youtu.be",
            "www.youtu.be"
        )

        if (host !in allowedHosts) return null

        if (uri.scheme != "https" && uri.scheme != "http") {
            return null
        }

        val id = if (host == "youtu.be" || host == "www.youtu.be") {
            uri.pathSegments.firstOrNull()
        } else {
            uri.getQueryParameter("v")
                ?: run {
                    val segments = uri.pathSegments
                    val index = segments.indexOfFirst {
                        it == "shorts" || it == "embed" || it == "live"
                    }

                    if (index >= 0 && index + 1 < segments.size) {
                        segments[index + 1]
                    } else {
                        null
                    }
                }
        }

        id?.takeIf {
            Regex("^[A-Za-z0-9_-]{11}$").matches(it)
        }
    } catch (e: Exception) {
        null
    }
}

private fun getVideoName(
    context: Context,
    uri: Uri
): String {
    var name = "Selected video"

    context.contentResolver.query(
        uri,
        arrayOf(OpenableColumns.DISPLAY_NAME),
        null,
        null,
        null
    )?.use { cursor ->
        if (cursor.moveToFirst()) {
            val index = cursor.getColumnIndex(
                OpenableColumns.DISPLAY_NAME
            )

            if (index >= 0) {
                name = cursor.getString(index) ?: name
            }
        }
    }

    return name
}
