package it.vittorio.mirabilaspell

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.window.ComposeUIViewController
import android.content.Context
import platform.UIKit.*

fun MainViewController() = ComposeUIViewController {
    val context = remember { Context() }
    val store = remember { Store(context) }
    CompositionLocalProvider(LocalContext provides context) { App(store) }
}

private data class Entry(val screen: Screen, val key: Int)

sealed interface Screen {
    data object Main : Screen
    data class ClassPage(val name: String) : Screen
    data class RacePage(val name: String) : Screen
    data class FeaturePage(val title: String, val source: String, val text: String, val charId: String? = null, val stats: List<String> = emptyList()) : Screen
    data class Detail(val id: String, val charId: String? = null) : Screen
    data class Editor(val id: String?) : Screen
    data class CharScreen(val id: String) : Screen
    data class CharEdit(val id: String?) : Screen
}

@Composable
fun AppTheme(accent: Color, dark: Boolean, content: @Composable () -> Unit) {
    val scheme = expressiveScheme(accent, dark)
    MaterialTheme(colorScheme = scheme, shapes = ExpressiveShapes, typography = ExpressiveType) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = scheme.background,
            contentColor = scheme.onBackground,
            content = content,
        )
    }
}

@Composable
fun App(store: Store) {
    // barra di stato e tastiera seguono il tema scelto
    LaunchedEffect(store.dark) {
        compat.keyWindow()?.overrideUserInterfaceStyle =
            if (store.dark) UIUserInterfaceStyle.UIUserInterfaceStyleDark else UIUserInterfaceStyle.UIUserInterfaceStyleLight
    }
    AppTheme(Color(store.accent), store.dark) {
        val stack = remember { mutableStateListOf(Entry(Screen.Main, 0)) }
        var counter by remember { mutableIntStateOf(1) }
        val holder = rememberSaveableStateHolder()
        val push: (Screen) -> Unit = {
            stack.add(Entry(it, counter))
            counter += 1
        }
        val pop: () -> Unit = {
            if (stack.size > 1) {
                val e = stack.removeAt(stack.lastIndex)
                holder.removeState(e.key)
            }
        }
        BackHandler(enabled = stack.size > 1) { pop() }
        val top = stack.last()
        // ogni schermata conserva tab e posizione della lista mentre se ne apre un'altra sopra
        holder.SaveableStateProvider(top.key) {
            when (val s = top.screen) {
                Screen.Main -> MainScreen(store, push)
                is Screen.ClassPage -> ClassPage(s.name, push, pop)
                is Screen.RacePage -> RacePage(s.name, pop)
                is Screen.FeaturePage -> {
                    val pg = store.chars.firstOrNull { it.id == s.charId }
                    if (pg == null) FeaturePage(s.title, s.source, s.text, s.stats, pop)
                    else MaterialTheme(colorScheme = expressiveScheme(Color(pg.color), store.dark)) {
                        FeaturePage(s.title, s.source, s.text, s.stats, pop)
                    }
                }
                is Screen.Detail -> {
                    // aperta da un personaggio, la pagina prende il suo colore
                    val pg = store.chars.firstOrNull { it.id == s.charId }
                    if (pg == null) DetailScreen(store, s.id, push, pop)
                    else MaterialTheme(colorScheme = expressiveScheme(Color(pg.color), store.dark)) {
                        DetailScreen(store, s.id, push, pop)
                    }
                }
                is Screen.Editor -> EditorScreen(store, s.id, pop)
                is Screen.CharScreen -> CharacterScreen(store, s.id, push, pop)
                is Screen.CharEdit -> CharEditScreen(store, s.id, pop)
            }
        }
    }
}
