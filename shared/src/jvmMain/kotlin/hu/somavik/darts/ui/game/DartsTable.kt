package hu.somavik.darts.ui.game

import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.onPointerEvent
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import darts.shared.generated.resources.Res
import darts.shared.generated.resources.dart_board
import darts.shared.generated.resources.dart_board_desc
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.sqrt

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun DartsTable(
    onDartThrown: (Int, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    var scale by remember { mutableFloatStateOf(1f) }
    var offsetX by remember { mutableFloatStateOf(0f) }
    var offsetY by remember { mutableFloatStateOf(0f) }

    val state = rememberTransformableState { zoomChange, panChange, _ ->
        scale *= zoomChange
        scale = scale.coerceIn(1f, 5f)

        offsetX += panChange.x
        offsetY += panChange.y
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .clipToBounds()
            .onPointerEvent(PointerEventType.Scroll) { event ->
                // Görgetés felfelé: nagyítás, lefelé: kicsinyítés
                val scrollY = event.changes.first().scrollDelta.y
                scale = (scale * if (scrollY < 0) 1.1f else 0.9f).coerceIn(1f, 5f)
                if (scale == 1f) {
                    offsetX = 0f
                    offsetY = 0f
                }
            }
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    val width = size.width.toFloat()
                    val height = size.height.toFloat()
                    val centerX = width / 2f
                    val centerY = height / 2f

                    // Korrigáljuk a kattintást a zoommal (scale) és az eltolással (offset)
                    val xRelativeToCenter = (offset.x - centerX - offsetX) / scale
                    val yRelativeToCenter = (offset.y - centerY - offsetY) / scale

                    val (score, wasDouble) = handleBoardClick(x = xRelativeToCenter, y = yRelativeToCenter, width = width)
                    onDartThrown(score, wasDouble)
                }
            }
    ) {
        Image(
            painter = painterResource(Res.drawable.dart_board),
            contentDescription = stringResource(Res.string.dart_board_desc),
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer(
                    scaleX = scale,
                    scaleY = scale,
                    translationX = offsetX,
                    translationY = offsetY
                )
                .transformable(state = state)
        )
    }
}

private fun handleBoardClick(
    x: Float,
    y: Float,
    width: Float
): Pair<Int, Boolean>{
    val boardRadius = width / 2f
    val distanceFromCenter = sqrt(x * x + y * y)
    val radius = (distanceFromCenter / boardRadius) * 100f

    // Szög kiszámítása és eltolása úgy, hogy a 0 fok felül legyen (20-as szektor)
    var angle = atan2(y, x) * (180f / PI.toFloat())
    angle += 90f // Eltolás, hogy a teteje legyen a kiindulópont
    if (angle < 0f) {
        angle += 360f
    }
    if (angle >= 360f) {
        angle -= 360f
    }

    // Bull vizsgálatok (százalékos sugarak alapján)
    if (radius < 4.0f)return Pair(50, true) // Dupla bull
    if (radius < 11.2f) return Pair(25, false) // Sima bull
    if (radius > 99.0f) return Pair(0, false) // Külső Miss

    // A standard darts tábla szektorai óramutató járásával megegyezően a 20-astól:
    val scoreList = listOf(
        20, 1, 18, 4, 13, 6, 10, 15, 2, 17, 3, 19, 7, 16, 8, 11, 14, 9, 12, 5
    )

    val sectorIndex = ((angle + 9f) % 360f / 18f).toInt() % 20
    var scored = scoreList[sectorIndex]
    var wasDouble = false

    //  Gyűrűk vizsgálata sugár alapján
    when {
        radius in 50.0f..60.0f -> scored *= 3 // Tripla gyűrű
        radius in 86.0f..100.0f -> {
            scored *= 2
            wasDouble = true
        } // Dupla gyűrű
        radius > 99.0f -> scored = 0          // Kint van
        // Különben sima mező marad (szorzó nélkül)
    }
    return Pair(scored, wasDouble)
}
