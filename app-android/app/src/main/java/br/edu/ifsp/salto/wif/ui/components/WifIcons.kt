package br.edu.ifsp.salto.wif.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Ícones vetoriais personalizados compatíveis com o protótipo W-IF sem dependências externas extras.
 */
object WifIcons {

    val Bell: ImageVector by lazy {
        vectorIcon("Bell") {
            path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(18f, 8f)
                curveTo(18f, 4.69f, 15.31f, 2f, 12f, 2f)
                curveTo(8.69f, 2f, 6f, 4.69f, 6f, 8f)
                curveTo(6f, 15f, 3f, 17f, 3f, 17f)
                horizontalLineTo(21f)
                curveTo(21f, 17f, 18f, 15f, 18f, 8f)
                close()
                moveTo(13.73f, 21f)
                curveTo(13.38f, 21.62f, 12.71f, 22f, 12f, 22f)
                curveTo(11.29f, 22f, 10.62f, 21.62f, 10.27f, 21f)
            }
        }
    }

    val Calendar: ImageVector by lazy {
        vectorIcon("Calendar") {
            path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(19f, 4f)
                horizontalLineTo(5f)
                curveTo(3.9f, 4f, 3f, 4.9f, 3f, 6f)
                verticalLineTo(20f)
                curveTo(3f, 21.1f, 3.9f, 22f, 5f, 22f)
                horizontalLineTo(19f)
                curveTo(20.1f, 22f, 21f, 21.1f, 21f, 20f)
                verticalLineTo(6f)
                curveTo(21f, 4.9f, 20.1f, 4f, 19f, 4f)
                close()
                moveTo(16f, 2f)
                verticalLineTo(6f)
                moveTo(8f, 2f)
                verticalLineTo(6f)
                moveTo(3f, 10f)
                horizontalLineTo(21f)
            }
        }
    }

    val ShieldCheck: ImageVector by lazy {
        vectorIcon("ShieldCheck") {
            path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 2f)
                lineTo(4f, 5f)
                verticalLineTo(11f)
                curveTo(4f, 16.55f, 7.42f, 21.74f, 12f, 23f)
                curveTo(16.58f, 21.74f, 20f, 16.55f, 20f, 11f)
                verticalLineTo(5f)
                lineTo(12f, 2f)
                close()
                moveTo(9f, 12f)
                lineTo(11f, 14f)
                lineTo(15f, 10f)
            }
        }
    }

    val School: ImageVector by lazy {
        vectorIcon("School") {
            path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(22f, 10f)
                lineTo(12f, 5f)
                lineTo(2f, 10f)
                lineTo(12f, 15f)
                lineTo(22f, 10f)
                close()
                moveTo(6f, 12f)
                verticalLineTo(17f)
                curveTo(6f, 18.66f, 8.69f, 20f, 12f, 20f)
                curveTo(15.31f, 20f, 18f, 18.66f, 18f, 17f)
                verticalLineTo(12f)
            }
        }
    }

    val Group: ImageVector by lazy {
        vectorIcon("Group") {
            path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(17f, 21f)
                verticalLineTo(19f)
                curveTo(17f, 16.79f, 15.21f, 15f, 13f, 15f)
                horizontalLineTo(5f)
                curveTo(2.79f, 15f, 1f, 16.79f, 1f, 19f)
                verticalLineTo(21f)
                moveTo(9f, 11f)
                curveTo(11.21f, 11f, 13f, 9.21f, 13f, 7f)
                curveTo(13f, 4.79f, 11.21f, 3f, 9f, 3f)
                curveTo(6.79f, 3f, 5f, 4.79f, 5f, 7f)
                curveTo(5f, 9.21f, 6.79f, 11f, 9f, 11f)
                close()
                moveTo(23f, 21f)
                verticalLineTo(19f)
                curveTo(23f, 17.14f, 21.73f, 15.57f, 20f, 15.13f)
                moveTo(16f, 3.13f)
                curveTo(17.73f, 3.57f, 19f, 5.14f, 19f, 7f)
                curveTo(19f, 8.86f, 17.73f, 10.43f, 16f, 10.87f)
            }
        }
    }

    val Document: ImageVector by lazy {
        vectorIcon("Document") {
            path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(14f, 2f)
                horizontalLineTo(6f)
                curveTo(4.9f, 2f, 4f, 2.9f, 4f, 4f)
                verticalLineTo(20f)
                curveTo(4f, 21.1f, 4.9f, 22f, 6f, 22f)
                horizontalLineTo(18f)
                curveTo(19.1f, 22f, 20f, 21.1f, 20f, 20f)
                verticalLineTo(8f)
                lineTo(14f, 2f)
                close()
                moveTo(14f, 2f)
                verticalLineTo(8f)
                horizontalLineTo(20f)
                moveTo(8f, 13f)
                horizontalLineTo(16f)
                moveTo(8f, 17f)
                horizontalLineTo(14f)
            }
        }
    }

    val AttachFile: ImageVector by lazy {
        vectorIcon("AttachFile") {
            path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(21.44f, 11.05f)
                lineTo(12.25f, 20.24f)
                curveTo(9.91f, 22.58f, 6.11f, 22.58f, 3.77f, 20.24f)
                curveTo(1.43f, 17.9f, 1.43f, 14.1f, 3.77f, 11.76f)
                lineTo(12.96f, 2.57f)
                curveTo(14.52f, 1.01f, 17.05f, 1.01f, 18.61f, 2.57f)
                curveTo(20.17f, 4.13f, 20.17f, 6.66f, 18.61f, 8.22f)
                lineTo(9.41f, 17.41f)
                curveTo(8.63f, 18.19f, 7.37f, 18.19f, 6.59f, 17.41f)
                curveTo(5.81f, 16.63f, 5.81f, 15.37f, 6.59f, 14.59f)
                lineTo(15.07f, 6.1f)
            }
        }
    }

    val Eye: ImageVector by lazy {
        vectorIcon("Eye") {
            path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(1f, 12f)
                curveTo(1f, 12f, 5f, 5f, 12f, 5f)
                curveTo(19f, 5f, 23f, 12f, 23f, 12f)
                curveTo(23f, 12f, 19f, 19f, 12f, 19f)
                curveTo(5f, 19f, 1f, 12f, 1f, 12f)
                close()
            }
            path(
                fill = SolidColor(Color.Black),
                pathFillType = PathFillType.NonZero
            ) {
                moveTo(12f, 9f)
                curveTo(13.66f, 9f, 15f, 10.34f, 15f, 12f)
                curveTo(15f, 13.66f, 13.66f, 15f, 12f, 15f)
                curveTo(10.34f, 15f, 9f, 13.66f, 9f, 12f)
                curveTo(9f, 10.34f, 10.34f, 9f, 12f, 9f)
                close()
            }
        }
    }

    val EyeOff: ImageVector by lazy {
        vectorIcon("EyeOff") {
            path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(17.94f, 17.94f)
                curveTo(16.23f, 19.24f, 14.15f, 19.96f, 12f, 20f)
                curveTo(5f, 20f, 1f, 12f, 1f, 12f)
                curveTo(2.24f, 9.68f, 3.97f, 7.66f, 6.06f, 6.06f)
                moveTo(9.9f, 4.24f)
                curveTo(10.59f, 4.08f, 11.29f, 4f, 12f, 4f)
                curveTo(19f, 4f, 23f, 12f, 23f, 12f)
                curveTo(22.39f, 13.14f, 21.67f, 14.2f, 20.84f, 15.19f)
                moveTo(1f, 1f)
                lineTo(23f, 23f)
            }
        }
    }

    val Sync: ImageVector by lazy {
        vectorIcon("Sync") {
            path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(23f, 4f)
                verticalLineTo(10f)
                horizontalLineTo(17f)
                moveTo(1f, 20f)
                verticalLineTo(14f)
                horizontalLineTo(7f)
                moveTo(3.51f, 9f)
                curveTo(4.53f, 6.13f, 7.25f, 4f, 10.5f, 4f)
                curveTo(13.23f, 4f, 15.65f, 5.44f, 17f, 7.62f)
                lineTo(23f, 10f)
                moveTo(1f, 14f)
                lineTo(7f, 16.38f)
                curveTo(8.35f, 18.56f, 10.77f, 20f, 13.5f, 20f)
                curveTo(16.75f, 20f, 19.47f, 17.87f, 20.49f, 15f)
            }
        }
    }

    val Logout: ImageVector by lazy {
        vectorIcon("Logout") {
            path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(9f, 21f)
                horizontalLineTo(5f)
                curveTo(3.9f, 21f, 3f, 20.1f, 3f, 19f)
                verticalLineTo(5f)
                curveTo(3f, 3.9f, 3.9f, 3f, 5f, 3f)
                horizontalLineTo(9f)
                moveTo(16f, 17f)
                lineTo(21f, 12f)
                lineTo(16f, 7f)
                moveTo(21f, 12f)
                horizontalLineTo(9f)
            }
        }
    }

    private fun vectorIcon(name: String, block: ImageVector.Builder.() -> Unit): ImageVector {
        return ImageVector.Builder(
            name = name,
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply(block).build()
    }
}
