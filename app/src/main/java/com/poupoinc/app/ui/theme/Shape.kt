package com.poupoinc.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp

val PoupOincShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

private val OuterSegmentCorner = 24.dp
private val InnerSegmentCorner = 6.dp

/**
 * Returns a Material 3 Expressive segmented list item shape:
 * - Single item: 24.dp all around
 * - First item: 24.dp top, 6.dp bottom
 * - Middle items: 6.dp all around
 * - Last item: 6.dp top, 24.dp bottom
 */
fun segmentedItemShape(index: Int, count: Int): Shape {
    if (count <= 1) {
        return RoundedCornerShape(OuterSegmentCorner)
    }
    return when (index) {
        0 -> RoundedCornerShape(
            topStart = OuterSegmentCorner,
            topEnd = OuterSegmentCorner,
            bottomStart = InnerSegmentCorner,
            bottomEnd = InnerSegmentCorner,
        )
        count - 1 -> RoundedCornerShape(
            topStart = InnerSegmentCorner,
            topEnd = InnerSegmentCorner,
            bottomStart = OuterSegmentCorner,
            bottomEnd = OuterSegmentCorner,
        )
        else -> RoundedCornerShape(InnerSegmentCorner)
    }
}
