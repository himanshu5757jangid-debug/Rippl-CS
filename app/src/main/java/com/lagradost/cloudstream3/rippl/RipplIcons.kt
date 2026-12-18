package com.lagradost.cloudstream3.rippl

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Pure Compose Vector Icons (Lucide-style 24dp crisp strokes, zero external dependencies, zero emojis).
 */
object RipplIcons {
    private fun strokeIcon(
        name: String,
        strokeWidth: Float = 2f,
        block: PathBuilder.() -> Unit
    ): ImageVector = ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        path(
            fill = null,
            stroke = SolidColor(Color.White),
            strokeLineWidth = strokeWidth,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
            pathBuilder = block
        )
    }.build()

    private fun filledIcon(
        name: String,
        block: PathBuilder.() -> Unit
    ): ImageVector = ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        path(
            fill = SolidColor(Color.White),
            stroke = SolidColor(Color.White),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
            pathBuilder = block
        )
    }.build()

    val Home: ImageVector by lazy {
        strokeIcon("Home") {
            moveTo(3f, 10.5f)
            lineTo(12f, 3f)
            lineTo(21f, 10.5f)
            moveTo(5f, 9.5f)
            verticalLineTo(20f)
            horizontalLineTo(19f)
            verticalLineTo(9.5f)
            moveTo(9.5f, 20f)
            verticalLineTo(14f)
            horizontalLineTo(14.5f)
            verticalLineTo(20f)
        }
    }

    val Search: ImageVector by lazy {
        strokeIcon("Search") {
            moveTo(11f, 4f)
            arcTo(7f, 7f, 0f, true, true, 10.99f, 4f)
            moveTo(20.5f, 20.5f)
            lineTo(16.2f, 16.2f)
        }
    }

    val Library: ImageVector by lazy {
        strokeIcon("Library") {
            moveTo(6f, 4f)
            horizontalLineTo(18f)
            verticalLineTo(20f)
            lineTo(12f, 16f)
            lineTo(6f, 20f)
            close()
        }
    }

    val BookmarkFilled: ImageVector by lazy {
        filledIcon("BookmarkFilled") {
            moveTo(6f, 4f)
            horizontalLineTo(18f)
            verticalLineTo(20f)
            lineTo(12f, 16f)
            lineTo(6f, 20f)
            close()
        }
    }

    val Download: ImageVector by lazy {
        strokeIcon("Download") {
            moveTo(12f, 4f)
            verticalLineTo(15f)
            moveTo(7.5f, 10.5f)
            lineTo(12f, 15f)
            lineTo(16.5f, 10.5f)
            moveTo(4f, 19f)
            horizontalLineTo(20f)
        }
    }

    val Settings: ImageVector by lazy {
        strokeIcon("Settings") {
            moveTo(12f, 8.5f)
            arcTo(3.5f, 3.5f, 0f, true, true, 11.99f, 8.5f)
            moveTo(12f, 2.5f)
            verticalLineTo(5f)
            moveTo(12f, 19f)
            verticalLineTo(21.5f)
            moveTo(4.9f, 4.9f)
            lineTo(6.7f, 6.7f)
            moveTo(17.3f, 17.3f)
            lineTo(19.1f, 19.1f)
            moveTo(2.5f, 12f)
            horizontalLineTo(5f)
            moveTo(19f, 12f)
            horizontalLineTo(21.5f)
            moveTo(4.9f, 19.1f)
            lineTo(6.7f, 17.3f)
            moveTo(17.3f, 6.7f)
            lineTo(19.1f, 4.9f)
        }
    }

    val Play: ImageVector by lazy {
        filledIcon("Play") {
            moveTo(7f, 5f)
            lineTo(19f, 12f)
            lineTo(7f, 19f)
            close()
        }
    }

    val Info: ImageVector by lazy {
        strokeIcon("Info") {
            moveTo(12f, 3f)
            arcTo(9f, 9f, 0f, true, true, 11.99f, 3f)
            moveTo(12f, 11f)
            verticalLineTo(16f)
            moveTo(12f, 8f)
            verticalLineTo(8.1f)
        }
    }

    val Extensions: ImageVector by lazy {
        strokeIcon("Extensions") {
            moveTo(4f, 4f)
            horizontalLineTo(10f)
            verticalLineTo(10f)
            horizontalLineTo(4f)
            close()
            moveTo(14f, 4f)
            horizontalLineTo(20f)
            verticalLineTo(10f)
            horizontalLineTo(14f)
            close()
            moveTo(4f, 14f)
            horizontalLineTo(10f)
            verticalLineTo(20f)
            horizontalLineTo(4f)
            close()
            moveTo(14f, 17f)
            horizontalLineTo(20f)
            moveTo(17f, 14f)
            verticalLineTo(20f)
        }
    }

    val Refresh: ImageVector by lazy {
        strokeIcon("Refresh") {
            moveTo(20f, 11f)
            arcTo(8f, 8f, 0f, true, false, 18.2f, 17f)
            moveTo(20f, 4f)
            verticalLineTo(11f)
            horizontalLineTo(13f)
        }
    }

    val ArrowBack: ImageVector by lazy {
        strokeIcon("ArrowBack") {
            moveTo(15f, 6f)
            lineTo(9f, 12f)
            lineTo(15f, 18f)
        }
    }

    val ChevronRight: ImageVector by lazy {
        strokeIcon("ChevronRight") {
            moveTo(9f, 6f)
            lineTo(15f, 12f)
            lineTo(9f, 18f)
        }
    }

    val ChevronDown: ImageVector by lazy {
        strokeIcon("ChevronDown") {
            moveTo(6f, 9f)
            lineTo(12f, 15f)
            lineTo(18f, 9f)
        }
    }

    val Close: ImageVector by lazy {
        strokeIcon("Close") {
            moveTo(6f, 6f)
            lineTo(18f, 18f)
            moveTo(18f, 6f)
            lineTo(6f, 18f)
        }
    }

    val Clock: ImageVector by lazy {
        strokeIcon("Clock") {
            moveTo(12f, 3f)
            arcTo(9f, 9f, 0f, true, true, 11.99f, 3f)
            moveTo(12f, 7f)
            verticalLineTo(12f)
            lineTo(15.5f, 14f)
        }
    }

    val Grid: ImageVector by lazy {
        strokeIcon("Grid") {
            moveTo(4f, 4f)
            horizontalLineTo(10f)
            verticalLineTo(10f)
            horizontalLineTo(4f)
            close()
            moveTo(14f, 4f)
            horizontalLineTo(20f)
            verticalLineTo(10f)
            horizontalLineTo(14f)
            close()
            moveTo(4f, 14f)
            horizontalLineTo(10f)
            verticalLineTo(20f)
            horizontalLineTo(4f)
            close()
            moveTo(14f, 14f)
            horizontalLineTo(20f)
            verticalLineTo(20f)
            horizontalLineTo(14f)
            close()
        }
    }

    val ListRows: ImageVector by lazy {
        strokeIcon("ListRows") {
            moveTo(4f, 6f)
            horizontalLineTo(20f)
            moveTo(4f, 12f)
            horizontalLineTo(20f)
            moveTo(4f, 18f)
            horizontalLineTo(20f)
        }
    }

    val Heart: ImageVector by lazy {
        strokeIcon("Heart") {
            moveTo(12f, 20f)
            lineTo(4.5f, 12.6f)
            arcTo(4.6f, 4.6f, 0f, false, true, 11f, 6.2f)
            lineTo(12f, 7.3f)
            lineTo(13f, 6.2f)
            arcTo(4.6f, 4.6f, 0f, false, true, 19.5f, 12.6f)
            close()
        }
    }

    val HeartFilled: ImageVector by lazy {
        filledIcon("HeartFilled") {
            moveTo(12f, 20f)
            lineTo(4.5f, 12.6f)
            arcTo(4.6f, 4.6f, 0f, false, true, 11f, 6.2f)
            lineTo(12f, 7.3f)
            lineTo(13f, 6.2f)
            arcTo(4.6f, 4.6f, 0f, false, true, 19.5f, 12.6f)
            close()
        }
    }

    val Bell: ImageVector by lazy {
        strokeIcon("Bell") {
            moveTo(6f, 16f)
            horizontalLineTo(18f)
            lineTo(16.8f, 13.5f)
            verticalLineTo(10f)
            arcTo(4.8f, 4.8f, 0f, false, false, 7.2f, 10f)
            verticalLineTo(13.5f)
            close()
            moveTo(10f, 19f)
            arcTo(2f, 2f, 0f, false, false, 14f, 19f)
        }
    }

    val Share: ImageVector by lazy {
        strokeIcon("Share") {
            moveTo(18f, 5f)
            arcTo(2.5f, 2.5f, 0f, true, true, 17.99f, 5f)
            moveTo(6f, 12f)
            arcTo(2.5f, 2.5f, 0f, true, true, 5.99f, 12f)
            moveTo(18f, 19f)
            arcTo(2.5f, 2.5f, 0f, true, true, 17.99f, 19f)
            moveTo(8.3f, 10.8f)
            lineTo(15.7f, 6.2f)
            moveTo(8.3f, 13.2f)
            lineTo(15.7f, 17.8f)
        }
    }

    val MoreVertical: ImageVector by lazy {
        strokeIcon("MoreVertical", strokeWidth = 2.4f) {
            moveTo(12f, 5.5f)
            verticalLineTo(5.6f)
            moveTo(12f, 12f)
            verticalLineTo(12.1f)
            moveTo(12f, 18.5f)
            verticalLineTo(18.6f)
        }
    }

    val Star: ImageVector by lazy {
        filledIcon("Star") {
            moveTo(12f, 3.2f)
            lineTo(14.7f, 8.7f)
            lineTo(20.8f, 9.6f)
            lineTo(16.4f, 13.9f)
            lineTo(17.4f, 20f)
            lineTo(12f, 17.1f)
            lineTo(6.6f, 20f)
            lineTo(7.6f, 13.9f)
            lineTo(3.2f, 9.6f)
            lineTo(9.3f, 8.7f)
            close()
        }
    }

    val Check: ImageVector by lazy {
        strokeIcon("Check", strokeWidth = 2.2f) {
            moveTo(5f, 12.5f)
            lineTo(9.5f, 17f)
            lineTo(19f, 7.5f)
        }
    }

    val Globe: ImageVector by lazy {
        strokeIcon("Globe") {
            moveTo(12f, 3f)
            arcTo(9f, 9f, 0f, true, true, 11.99f, 3f)
            moveTo(3.5f, 12f)
            horizontalLineTo(20.5f)
            moveTo(12f, 3f)
            arcTo(13f, 13f, 0f, false, true, 15.5f, 12f)
            arcTo(13f, 13f, 0f, false, true, 12f, 21f)
            arcTo(13f, 13f, 0f, false, true, 8.5f, 12f)
            arcTo(13f, 13f, 0f, false, true, 12f, 3f)
        }
    }
}
