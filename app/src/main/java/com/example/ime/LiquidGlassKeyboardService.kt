package com.example.ime

import android.content.Context
import android.content.Intent
import android.inputmethodservice.InputMethodService
import android.media.AudioManager
import android.os.VibrationEffect
import android.os.Vibrator
import android.view.View
import android.view.inputmethod.EditorInfo
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.example.MainActivity
import com.example.data.ClipboardRepository
import com.example.data.KeyboardPreferences
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

class LiquidGlassKeyboardService : InputMethodService(), LifecycleOwner, SavedStateRegistryOwner {

    private val lifecycleRegistry = LifecycleRegistry(this)
    private val savedStateRegistryController = SavedStateRegistryController.create(this)

    override val lifecycle: Lifecycle get() = lifecycleRegistry
    override val savedStateRegistry: SavedStateRegistry get() = savedStateRegistryController.savedStateRegistry

    private lateinit var prefs: KeyboardPreferences
    private lateinit var clipboardRepo: ClipboardRepository

    private var currentLang by mutableStateOf("en") // "en" or "ur"
    private var isShifted by mutableStateOf(false)
    private var keyboardMode by mutableStateOf(KeyboardMode.QWERTY) // QWERTY, URDU, SYMBOLS, EMOJI, TRANSLATE, CLIPBOARD
    private var currentSuggestions by mutableStateOf(listOf("hello", "the", "and", "glass", "keyboard"))
    
    // Translation state
    private var translateInput by mutableStateOf("")
    private var translateOutput by mutableStateOf("")
    private var isTranslating by mutableStateOf(false)

    enum class KeyboardMode { QWERTY, URDU, SYMBOLS, EMOJI, TRANSLATE, CLIPBOARD }

    override fun onCreate() {
        super.onCreate()
        savedStateRegistryController.performRestore(null)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_CREATE)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_START)
        prefs = KeyboardPreferences(this)
        clipboardRepo = ClipboardRepository(this)
        
        runBlocking {
            currentLang = prefs.currentLanguageFlow.first()
        }
    }

    override fun onCreateInputView(): View {
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_RESUME)
        val composeView = ComposeView(this).apply {
            setViewTreeLifecycleOwner(this@LiquidGlassKeyboardService)
            setViewTreeSavedStateRegistryOwner(this@LiquidGlassKeyboardService)
            setContent {
                GlassKeyboardThemeContainer(prefs = prefs) {
                    KeyboardMainView()
                }
            }
        }
        return composeView
    }

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        // Capture clipboard periodically or on start
        try {
            val cm = getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
            cm.primaryClip?.getItemAt(0)?.text?.let {
                clipboardRepo.addItem(it.toString())
            }
        } catch (_: Exception) {}
    }

    override fun onDestroy() {
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_DESTROY)
        super.onDestroy()
    }

    private fun playKeyFeedback() {
        runBlocking {
            if (prefs.soundEnabledFlow.first()) {
                try {
                    val am = getSystemService(Context.AUDIO_SERVICE) as AudioManager
                    am.playSoundEffect(AudioManager.FX_KEYPRESS_STANDARD, 0.5f)
                } catch (_: Exception) {}
            }
            if (prefs.vibrationEnabledFlow.first()) {
                try {
                    val vib = getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
                    if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                        vib.vibrate(VibrationEffect.createOneShot(25, VibrationEffect.DEFAULT_AMPLITUDE))
                    } else {
                        @Suppress("DEPRECATION")
                        vib.vibrate(25)
                    }
                } catch (_: Exception) {}
            }
        }
    }

    private fun commitText(text: String) {
        playKeyFeedback()
        val ic = currentInputConnection
        ic?.commitText(text, 1)
        updateSuggestions(text)
    }

    private fun handleDelete() {
        playKeyFeedback()
        val ic = currentInputConnection
        val selectedText = ic?.getSelectedText(0)
        if (!selectedText.isNullOrEmpty()) {
            ic.commitText("", 1)
        } else {
            ic?.deleteSurroundingText(1, 0)
        }
    }

    private fun handleSpace() {
        playKeyFeedback()
        val ic = currentInputConnection
        ic?.commitText(" ", 1)
    }

    private fun handleEnter() {
        playKeyFeedback()
        val ic = currentInputConnection
        ic?.performEditorAction(EditorInfo.IME_ACTION_DONE) ?: run {
            ic?.commitText("\n", 1)
        }
    }

    private fun updateSuggestions(lastTyped: String) {
        currentSuggestions = when (currentLang) {
            "ur" -> listOf("سلام", "شکریہ", "آپ", "کیوں", "گلاس", "کیبورڈ")
            else -> listOf("the", "and", "glass", "keyboard", "hello", "wonderful", "amazing")
        }
    }

    @Composable
    fun GlassKeyboardThemeContainer(prefs: KeyboardPreferences, content: @Composable () -> Unit) {
        val transparency by prefs.transparencyFlow.collectAsState(initial = 0.75f)
        val themeIndex by prefs.currentThemeFlow.collectAsState(initial = 0)
        val keyboardHeight by prefs.keyboardHeightFlow.collectAsState(initial = 250)

        val bgGradient = when (themeIndex) {
            1 -> listOf(Color(0xFF1A1A2E).copy(alpha = transparency), Color(0xFF16213E).copy(alpha = transparency)) // Obsidian Glass
            2 -> listOf(Color(0xFF2C1628).copy(alpha = transparency), Color(0xFF4A154B).copy(alpha = transparency)) // Rose Quartz
            3 -> listOf(Color(0xFF0F2027).copy(alpha = transparency), Color(0xFF203A43).copy(alpha = transparency)) // Emerald Glow
            else -> listOf(Color(0xFFFFFFFF).copy(alpha = transparency * 0.9f), Color(0xFFE0E5EC).copy(alpha = transparency)) // Frost Glass
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(keyboardHeight.dp)
                .background(Brush.verticalGradient(bgGradient))
                .border(1.dp, Color.White.copy(alpha = 0.4f), RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                .padding(4.dp)
        ) {
            content()
        }
    }

    @Composable
    fun KeyboardMainView() {
        val suggestionsEnabled by prefs.suggestionsEnabledFlow.collectAsState(initial = true)
        val clipboardItems by clipboardRepo.items.collectAsState(initial = emptyList())

        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Suggestions & Tools Bar
            if (suggestionsEnabled && keyboardMode == KeyboardMode.QWERTY || keyboardMode == KeyboardMode.URDU) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(38.dp)
                        .background(Color.Black.copy(alpha = 0.08f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    LazyRow(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        items(currentSuggestions) { sug ->
                            Surface(
                                color = Color.White.copy(alpha = 0.6f),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.clickable { commitText("$sug ") }
                            ) {
                                Text(
                                    text = sug,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color.DarkGray,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        IconButton(onClick = { keyboardMode = KeyboardMode.TRANSLATE }, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Default.Translate, contentDescription = "Translate", tint = Color.DarkGray, modifier = Modifier.size(18.dp))
                        }
                        IconButton(onClick = { keyboardMode = KeyboardMode.CLIPBOARD }, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Default.ContentPaste, contentDescription = "Clipboard", tint = Color.DarkGray, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }

            // Keyboard Body depending on mode
            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                when (keyboardMode) {
                    KeyboardMode.QWERTY -> QwertyLayout(isUrdu = false)
                    KeyboardMode.URDU -> QwertyLayout(isUrdu = true)
                    KeyboardMode.SYMBOLS -> SymbolsLayout()
                    KeyboardMode.EMOJI -> EmojiLayout()
                    KeyboardMode.TRANSLATE -> TranslatePanelView()
                    KeyboardMode.CLIPBOARD -> ClipboardPanelView(clipboardItems)
                }
            }
        }
    }

    @Composable
    fun QwertyLayout(isUrdu: Boolean) {
        val row1 = if (isUrdu) listOf("آ", "ب", "پ", "ت", "ٹ", "ث", "ج", "ح", "خ", "د")
        else if (isShifted) listOf("Q", "W", "E", "R", "T", "Y", "U", "I", "O", "P")
        else listOf("q", "w", "e", "r", "t", "y", "u", "i", "o", "p")

        val row2 = if (isUrdu) listOf("ڈ", "ذ", "ر", "ڑ", "ز", "ژ", "س", "ش", "ص", "ض")
        else if (isShifted) listOf("A", "S", "D", "F", "G", "H", "J", "K", "L")
        else listOf("a", "s", "d", "f", "g", "h", "j", "k", "l")

        val row3 = if (isUrdu) listOf("ط", "ظ", "ع", "غ", "ف", "ق", "ك", "گ", "ل")
        else if (isShifted) listOf("Z", "X", "C", "V", "B", "N", "M")
        else listOf("z", "x", "c", "v", "b", "n", "m")

        Column(
            modifier = Modifier.fillMaxSize().padding(vertical = 2.dp),
            verticalArrangement = Arrangement.SpaceEvenly
        ) {
            KeyRow(row1)
            KeyRow(row2)
            Row3WithModifiers(row3, isUrdu)
            BottomActionRow()
        }
    }

    @Composable
    fun KeyRow(keys: List<String>) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            keys.forEach { key ->
                GlassKey(
                    text = key,
                    onClick = { commitText(if (isShifted) key.uppercase() else key) },
                    modifier = Modifier.weight(1f).fillMaxHeight()
                )
            }
        }
    }

    @Composable
    fun Row3WithModifiers(keys: List<String>, isUrdu: Boolean) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            // Shift key
            GlassKeyIcon(
                icon = Icons.Default.ArrowUpward,
                onClick = { isShifted = !isShifted },
                modifier = Modifier.weight(1.2f).fillMaxHeight(),
                active = isShifted
            )

            keys.forEach { key ->
                GlassKey(
                    text = key,
                    onClick = { commitText(if (isShifted) key.uppercase() else key) },
                    modifier = Modifier.weight(1f).fillMaxHeight()
                )
            }

            // Backspace key
            GlassKeyIcon(
                icon = Icons.Default.Backspace,
                onClick = { handleDelete() },
                modifier = Modifier.weight(1.2f).fillMaxHeight()
            )
        }
    }

    @Composable
    fun BottomActionRow() {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            // Symbols switch
            GlassKey(
                text = "123",
                onClick = { keyboardMode = KeyboardMode.SYMBOLS },
                modifier = Modifier.weight(1f).fillMaxHeight()
            )
            // Language switch
            GlassKey(
                text = if (currentLang == "en") "اردو" else "EN",
                onClick = {
                    currentLang = if (currentLang == "en") "ur" else "en"
                    keyboardMode = if (currentLang == "ur") KeyboardMode.URDU else KeyboardMode.QWERTY
                },
                modifier = Modifier.weight(1f).fillMaxHeight()
            )
            // Emoji switch
            GlassKeyIcon(
                icon = Icons.Default.EmojiEmotions,
                onClick = { keyboardMode = KeyboardMode.EMOJI },
                modifier = Modifier.weight(1f).fillMaxHeight()
            )
            // Spacebar
            GlassKey(
                text = if (currentLang == "ur") "خالی جگہ" else "space",
                onClick = { handleSpace() },
                modifier = Modifier.weight(4f).fillMaxHeight()
            )
            // Enter / Action
            GlassKeyIcon(
                icon = Icons.Default.KeyboardReturn,
                onClick = { handleEnter() },
                modifier = Modifier.weight(1.2f).fillMaxHeight()
            )
        }
    }

    @Composable
    fun GlassKey(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
        val keyOpacity by prefs.keyOpacityFlow.collectAsState(initial = 0.85f)
        val fontSize by prefs.fontSizeFlow.collectAsState(initial = 18f)

        Surface(
            modifier = modifier.padding(2.dp).clickable { onClick() },
            shape = RoundedCornerShape(8.dp),
            color = Color.White.copy(alpha = keyOpacity),
            shadowElevation = 2.dp,
            border = BorderStroke(0.5f.dp, Color.White.copy(alpha = 0.8f))
        ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                Text(
                    text = text,
                    fontSize = fontSize.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.DarkGray
                )
            }
        }
    }

    @Composable
    fun GlassKeyIcon(icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit, modifier: Modifier = Modifier, active: Boolean = false) {
        val keyOpacity by prefs.keyOpacityFlow.collectAsState(initial = 0.85f)

        Surface(
            modifier = modifier.padding(2.dp).clickable { onClick() },
            shape = RoundedCornerShape(8.dp),
            color = if (active) Color.Cyan.copy(alpha = 0.5f) else Color.White.copy(alpha = keyOpacity),
            shadowElevation = 2.dp,
            border = BorderStroke(0.5f.dp, Color.White.copy(alpha = 0.8f))
        ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                Icon(icon, contentDescription = null, tint = Color.DarkGray, modifier = Modifier.size(20.dp))
            }
        }
    }

    @Composable
    fun SymbolsLayout() {
        val syms1 = listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0")
        val syms2 = listOf("@", "#", "$", "_", "&", "-", "+", "(", ")", "/")
        val syms3 = listOf("*", "\"", "'", ":", ";", "!", "?", ",", ".")

        Column(modifier = Modifier.fillMaxSize().padding(4.dp), verticalArrangement = Arrangement.SpaceEvenly) {
            KeyRow(syms1)
            KeyRow(syms2)
            Row3WithModifiers(syms3, false)
            BottomActionRow()
        }
    }

    @Composable
    fun EmojiLayout() {
        val emojis = listOf("😀", "😂", "😍", "🥳", "😎", "🤔", "👍", "❤️", "🔥", "✨", "👏", "🎉", "💯", "🙏", "⭐", "🌟")
        Column(modifier = Modifier.fillMaxSize().padding(8.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Select Emoji", fontWeight = FontWeight.Bold, color = Color.DarkGray)
                TextButton(onClick = { keyboardMode = KeyboardMode.QWERTY }) { Text("Back to Keyboard") }
            }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(emojis) { emoji ->
                    Surface(
                        modifier = Modifier.size(48.dp).clickable { commitText(emoji) },
                        shape = RoundedCornerShape(12.dp),
                        color = Color.White.copy(alpha = 0.8f)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(emoji, fontSize = 24.sp)
                        }
                    }
                }
            }
        }
    }

    @Composable
    fun TranslatePanelView() {
        Column(modifier = Modifier.fillMaxSize().padding(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Liquid Glass Translator", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.DarkGray)
                IconButton(onClick = { keyboardMode = KeyboardMode.QWERTY }) {
                    Icon(Icons.Default.Close, contentDescription = "Close")
                }
            }
            OutlinedTextField(
                value = translateInput,
                onValueChange = { translateInput = it },
                placeholder = { Text("Type text to translate...") },
                modifier = Modifier.fillMaxWidth().height(56.dp)
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = {
                    // Simple offline translation logic / dictionary
                    translateOutput = if (translateInput.contains("hello", true)) "سلام"
                    else if (translateInput.contains("سلام")) "Hello"
                    else "Translated: $translateInput"
                }) {
                    Text("Translate")
                }
                if (translateOutput.isNotEmpty()) {
                    Button(onClick = {
                        commitText(translateOutput)
                        keyboardMode = KeyboardMode.QWERTY
                    }, colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)) {
                        Text("Insert")
                    }
                }
            }
            if (translateOutput.isNotEmpty()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = Color.White.copy(alpha = 0.7f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(text = translateOutput, modifier = Modifier.padding(8.dp), fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                }
            }
        }
    }

    @Composable
    fun ClipboardPanelView(items: List<com.example.data.ClipboardItem>) {
        Column(modifier = Modifier.fillMaxSize().padding(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Clipboard Manager", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.DarkGray)
                TextButton(onClick = { keyboardMode = KeyboardMode.QWERTY }) { Text("Back") }
            }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(items) { item ->
                    Surface(
                        modifier = Modifier
                            .width(200.dp)
                            .height(60.dp)
                            .clickable {
                                commitText(item.text)
                                keyboardMode = KeyboardMode.QWERTY
                            },
                        shape = RoundedCornerShape(8.dp),
                        color = Color.White.copy(alpha = 0.8f),
                        shadowElevation = 2.dp
                    ) {
                        Box(modifier = Modifier.padding(8.dp), contentAlignment = Alignment.CenterStart) {
                            Text(item.text, fontSize = 14.sp, maxLines = 2, color = Color.DarkGray)
                        }
                    }
                }
            }
        }
    }
}
