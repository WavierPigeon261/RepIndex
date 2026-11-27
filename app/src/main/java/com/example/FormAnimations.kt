package com.example

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.CardBorderGray
import com.example.ui.theme.MutedGrayText
import com.example.ui.theme.OutlineGray
import com.example.ui.theme.PureBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SurfaceLow
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private data class RepPhase(
    val liftAmount: Float, // 0f = start/bottom, 1f = peak/top
    val phaseLabel: String,
)

/**
 * Computes realistic asymmetric rep tempo:
 * - 0.00..0.28: Concentric lift (0 -> 1)
 * - 0.28..0.44: Peak hold / squeeze (1)
 * - 0.44..0.88: 3-second controlled eccentric lower (1 -> 0)
 * - 0.88..1.00: Brief reset at start (0)
 */
private fun computeTempoPhase(cycle: Float, type: ExerciseAnimationType): RepPhase {
    val smooth = { x: Float ->
        val c = x.coerceIn(0f, 1f)
        (1f - cos(c * PI.toFloat())) * 0.5f
    }
    return when {
        cycle < 0.28f -> {
            val t = smooth(cycle / 0.28f)
            val label = when (type) {
                ExerciseAnimationType.LATERAL_RAISES -> "Raise to T-Pose"
                ExerciseAnimationType.DECLINE_PUSH_UPS -> "Press Up"
                ExerciseAnimationType.BACKPACK_ROWS -> "Pull to Ribs"
                ExerciseAnimationType.CLOSE_GRIP_PUSH_UPS -> "Drive Up"
                ExerciseAnimationType.HAMMER_CURLS -> "Curl Neutral Grip"
            }
            RepPhase(t, label)
        }
        cycle < 0.44f -> {
            val label = when (type) {
                ExerciseAnimationType.LATERAL_RAISES -> "Hold 1s at Top"
                ExerciseAnimationType.DECLINE_PUSH_UPS -> "Lockout Plank"
                ExerciseAnimationType.BACKPACK_ROWS -> "Squeeze Blades 1s"
                ExerciseAnimationType.CLOSE_GRIP_PUSH_UPS -> "Full Extension"
                ExerciseAnimationType.HAMMER_CURLS -> "Squeeze 1s"
            }
            RepPhase(1f, label)
        }
        cycle < 0.88f -> {
            val t = 1f - smooth((cycle - 0.44f) / 0.44f)
            val label = when (type) {
                ExerciseAnimationType.LATERAL_RAISES -> "Slow 3s Lower"
                ExerciseAnimationType.DECLINE_PUSH_UPS -> "Lower Elbows 45°"
                ExerciseAnimationType.BACKPACK_ROWS -> "Controlled Lower"
                ExerciseAnimationType.CLOSE_GRIP_PUSH_UPS -> "Tuck Elbows Tight"
                ExerciseAnimationType.HAMMER_CURLS -> "Slow 3s Lower"
            }
            RepPhase(t, label)
        }
        else -> {
            val label = when (type) {
                ExerciseAnimationType.DECLINE_PUSH_UPS,
                ExerciseAnimationType.CLOSE_GRIP_PUSH_UPS -> "Chest Near Floor"
                else -> "Start Position"
            }
            RepPhase(0f, label)
        }
    }
}

@Composable
fun ExerciseFormDiagram(
    animationType: ExerciseAnimationType,
    modifier: Modifier = Modifier,
    height: Dp = 220.dp,
    showPhaseHeader: Boolean = true,
) {
    val transition = rememberInfiniteTransition(label = "exercise_form_${animationType.name}")
    val cycle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "rep_cycle",
    )

    val phase = computeTempoPhase(cycle, animationType)

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = PureWhite,
        border = BorderStroke(1.dp, CardBorderGray),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            if (showPhaseHeader) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(SurfaceLow)
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = viewAngleLabel(animationType),
                        style = MaterialTheme.typography.labelSmall,
                        color = MutedGrayText,
                    )
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = PureBlack,
                    ) {
                        Text(
                            text = phase.phaseLabel,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = PureWhite,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(height)
                    .padding(12.dp),
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    when (animationType) {
                        ExerciseAnimationType.LATERAL_RAISES -> drawLateralRaises(phase.liftAmount)
                        ExerciseAnimationType.DECLINE_PUSH_UPS -> drawDeclinePushUps(phase.liftAmount)
                        ExerciseAnimationType.BACKPACK_ROWS -> drawBackpackRows(phase.liftAmount)
                        ExerciseAnimationType.CLOSE_GRIP_PUSH_UPS -> drawCloseGripPushUps(phase.liftAmount)
                        ExerciseAnimationType.HAMMER_CURLS -> drawHammerCurls(phase.liftAmount)
                    }
                }
            }
        }
    }
}

private fun viewAngleLabel(type: ExerciseAnimationType): String = when (type) {
    ExerciseAnimationType.LATERAL_RAISES -> "FRONT VIEW • T-POSE PATH"
    ExerciseAnimationType.DECLINE_PUSH_UPS -> "SIDE VIEW • FEET ELEVATED"
    ExerciseAnimationType.BACKPACK_ROWS -> "SIDE VIEW • HIP HINGE"
    ExerciseAnimationType.CLOSE_GRIP_PUSH_UPS -> "SIDE VIEW • ELBOWS TUCKED"
    ExerciseAnimationType.HAMMER_CURLS -> "SIDE/3Q VIEW • NEUTRAL GRIP"
}

private fun DrawScope.drawJoint(center: Offset, radius: Float = 4.5.dp.toPx(), color: Color = PureBlack) {
    drawCircle(color = color, radius = radius, center = center)
}

private fun DrawScope.drawLimb(start: Offset, end: Offset, strokePx: Float, color: Color = PureBlack) {
    drawLine(
        color = color,
        start = start,
        end = end,
        strokeWidth = strokePx,
        cap = StrokeCap.Round,
    )
}

/**
 * 1. Lateral Raises (Front View):
 * Stick figure standing tall, raising arms outward from hips to horizontal shoulder height (T-pose)
 * holding water bottles / light dumbbells.
 */
private fun DrawScope.drawLateralRaises(lift: Float) {
    val w = size.width
    val h = size.height
    val stroke = (minOf(w, h) * 0.026f).coerceIn(4f, 10f)
    val guideStroke = (stroke * 0.4f).coerceAtLeast(2f)

    val floorY = h * 0.90f
    val cx = w * 0.50f
    val hipY = h * 0.54f
    val shoulderY = h * 0.30f
    val headCenter = Offset(cx, h * 0.17f)
    val headRadius = h * 0.075f

    // Floor line
    drawLine(
        color = OutlineGray,
        start = Offset(w * 0.14f, floorY),
        end = Offset(w * 0.86f, floorY),
        strokeWidth = guideStroke,
        cap = StrokeCap.Round,
    )

    // Dashed target shoulder-height line
    drawLine(
        color = OutlineGray,
        start = Offset(w * 0.15f, shoulderY),
        end = Offset(w * 0.85f, shoulderY),
        strokeWidth = guideStroke * 0.8f,
        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f)),
    )

    // Legs
    val leftFoot = Offset(cx - w * 0.08f, floorY)
    val rightFoot = Offset(cx + w * 0.08f, floorY)
    val leftHip = Offset(cx - w * 0.035f, hipY)
    val rightHip = Offset(cx + w * 0.035f, hipY)
    drawLimb(leftHip, leftFoot, stroke)
    drawLimb(rightHip, rightFoot, stroke)

    // Torso & Shoulders
    val shoulderLeft = Offset(cx - w * 0.08f, shoulderY)
    val shoulderRight = Offset(cx + w * 0.08f, shoulderY)
    drawLimb(Offset(cx, hipY), Offset(cx, shoulderY), stroke * 1.15f)
    drawLimb(shoulderLeft, shoulderRight, stroke)
    drawLimb(leftHip, rightHip, stroke * 0.9f)

    // Head
    drawCircle(
        color = PureBlack,
        radius = headRadius,
        center = headCenter,
        style = Stroke(width = stroke),
    )

    // Animated Arms: angle from 78 deg downward (near sides) to 0 deg horizontal (T-pose)
    val armAngleRad = ((76f * (1f - lift)) * PI / 180.0).toFloat()
    val upperArmLen = h * 0.17f
    val forearmLen = h * 0.16f

    // Left arm
    val leftElbow = Offset(
        x = shoulderLeft.x - cos(armAngleRad) * upperArmLen,
        y = shoulderLeft.y + sin(armAngleRad) * upperArmLen,
    )
    val leftForearmAngle = (armAngleRad - 0.14f).coerceAtLeast(0f)
    val leftHand = Offset(
        x = leftElbow.x - cos(leftForearmAngle) * forearmLen,
        y = leftElbow.y + sin(leftForearmAngle) * forearmLen,
    )

    // Right arm
    val rightElbow = Offset(
        x = shoulderRight.x + cos(armAngleRad) * upperArmLen,
        y = shoulderRight.y + sin(armAngleRad) * upperArmLen,
    )
    val rightForearmAngle = (armAngleRad - 0.14f).coerceAtLeast(0f)
    val rightHand = Offset(
        x = rightElbow.x + cos(rightForearmAngle) * forearmLen,
        y = rightElbow.y + sin(rightForearmAngle) * forearmLen,
    )

    drawLimb(shoulderLeft, leftElbow, stroke)
    drawLimb(leftElbow, leftHand, stroke)
    drawLimb(shoulderRight, rightElbow, stroke)
    drawLimb(rightElbow, rightHand, stroke)

    // Water bottles / weights in hands
    val weightRadius = stroke * 1.35f
    drawCircle(color = MutedGrayText, radius = weightRadius, center = leftHand)
    drawCircle(color = MutedGrayText, radius = weightRadius, center = rightHand)

    drawJoint(shoulderLeft, stroke * 0.65f)
    drawJoint(shoulderRight, stroke * 0.65f)
    drawJoint(leftElbow, stroke * 0.55f)
    drawJoint(rightElbow, stroke * 0.55f)
}

/**
 * 2. Decline Push-Ups (Side View):
 * Feet elevated on a bed/chair block on the left; hands planted on floor on the right.
 * lift = 0 -> bottom (chest close to floor, elbows bent ~45°), lift = 1 -> top plank lockout.
 */
private fun DrawScope.drawDeclinePushUps(lift: Float) {
    val w = size.width
    val h = size.height
    val stroke = (minOf(w, h) * 0.026f).coerceIn(4f, 10f)
    val guideStroke = (stroke * 0.4f).coerceAtLeast(2f)

    val floorY = h * 0.86f
    val blockWidth = w * 0.18f
    val blockHeight = h * 0.24f
    val blockTopY = floorY - blockHeight
    val blockLeft = w * 0.10f

    // Floor line
    drawLine(
        color = OutlineGray,
        start = Offset(w * 0.06f, floorY),
        end = Offset(w * 0.94f, floorY),
        strokeWidth = guideStroke,
        cap = StrokeCap.Round,
    )

    // Elevated bed/chair block
    drawRoundRect(
        color = SurfaceLow,
        topLeft = Offset(blockLeft, blockTopY),
        size = Size(blockWidth, blockHeight),
        cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx()),
    )
    drawRoundRect(
        color = MutedGrayText,
        topLeft = Offset(blockLeft, blockTopY),
        size = Size(blockWidth, blockHeight),
        cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx()),
        style = Stroke(width = guideStroke),
    )

    // Fixed anchor points: foot on block, hand on floor
    val foot = Offset(blockLeft + blockWidth * 0.68f, blockTopY)
    val hand = Offset(w * 0.72f, floorY)

    // Shoulder rises smoothly from low (near floor) to high (plank lockout)
    val shoulderLow = Offset(w * 0.70f, floorY - h * 0.12f)
    val shoulderHigh = Offset(w * 0.68f, floorY - h * 0.34f)
    val shoulder = Offset(
        x = shoulderLow.x + (shoulderHigh.x - shoulderLow.x) * lift,
        y = shoulderLow.y + (shoulderHigh.y - shoulderLow.y) * lift,
    )

    // Straight plank line from foot -> hip -> shoulder
    val hip = Offset(
        x = foot.x + (shoulder.x - foot.x) * 0.48f,
        y = foot.y + (shoulder.y - foot.y) * 0.48f,
    )

    // Head aligned slightly ahead of shoulders
    val bodyDir = Offset(shoulder.x - foot.x, shoulder.y - foot.y)
    val bodyLen = kotlin.math.hypot(bodyDir.x.toDouble(), bodyDir.y.toDouble()).toFloat().coerceAtLeast(1f)
    val ux = bodyDir.x / bodyLen
    val uy = bodyDir.y / bodyLen
    val headCenter = Offset(
        x = shoulder.x + ux * (h * 0.105f) - uy * (h * 0.04f),
        y = shoulder.y + uy * (h * 0.105f) + ux * (h * 0.04f),
    )

    // Elbow bends back at ~45 deg when lowering
    val elbowBendBack = (1f - lift) * w * 0.08f
    val elbow = Offset(
        x = ((shoulder.x + hand.x) * 0.5f) - elbowBendBack,
        y = (shoulder.y + hand.y) * 0.5f,
    )

    // Body lines
    drawLimb(foot, hip, stroke)
    drawLimb(hip, shoulder, stroke * 1.1f)
    drawLimb(shoulder, elbow, stroke)
    drawLimb(elbow, hand, stroke)

    drawCircle(
        color = PureBlack,
        radius = h * 0.072f,
        center = headCenter,
        style = Stroke(width = stroke),
    )

    drawJoint(foot, stroke * 0.55f)
    drawJoint(hip, stroke * 0.55f)
    drawJoint(shoulder, stroke * 0.65f)
    drawJoint(elbow, stroke * 0.55f)
    drawJoint(hand, stroke * 0.55f)
}

/**
 * 3. Dumbbell / Backpack Rows (Side View):
 * Athlete hinges forward ~45°, pulls loaded backpack from hanging down up toward lower ribs.
 */
private fun DrawScope.drawBackpackRows(lift: Float) {
    val w = size.width
    val h = size.height
    val stroke = (minOf(w, h) * 0.026f).coerceIn(4f, 10f)
    val guideStroke = (stroke * 0.4f).coerceAtLeast(2f)

    val floorY = h * 0.90f
    drawLine(
        color = OutlineGray,
        start = Offset(w * 0.10f, floorY),
        end = Offset(w * 0.90f, floorY),
        strokeWidth = guideStroke,
        cap = StrokeCap.Round,
    )

    // Feet & slightly bent knees
    val foot = Offset(w * 0.36f, floorY)
    val knee = Offset(w * 0.41f, h * 0.70f)
    val hip = Offset(w * 0.34f, h * 0.50f)

    // Hinged flat back up to shoulder
    val shoulder = Offset(w * 0.57f, h * 0.32f)
    val headCenter = Offset(w * 0.67f, h * 0.23f)

    drawLimb(foot, knee, stroke)
    drawLimb(knee, hip, stroke)
    drawLimb(hip, shoulder, stroke * 1.15f)
    drawCircle(
        color = PureBlack,
        radius = h * 0.072f,
        center = headCenter,
        style = Stroke(width = stroke),
    )

    // Rowing arm: at lift=0 hangs vertically below shoulder; at lift=1 elbow drives back & hand reaches lower ribs
    val handBottom = Offset(shoulder.x + w * 0.01f, h * 0.68f)
    val handTop = Offset(hip.x + (shoulder.x - hip.x) * 0.42f, h * 0.52f)
    val hand = Offset(
        x = handBottom.x + (handTop.x - handBottom.x) * lift,
        y = handBottom.y + (handTop.y - handBottom.y) * lift,
    )

    val elbowBottom = Offset((shoulder.x + handBottom.x) * 0.5f, (shoulder.y + handBottom.y) * 0.5f)
    val elbowTop = Offset(w * 0.41f, h * 0.25f)
    val elbow = Offset(
        x = elbowBottom.x + (elbowTop.x - elbowBottom.x) * lift,
        y = elbowBottom.y + (elbowTop.y - elbowBottom.y) * lift,
    )

    // Loaded backpack drawn cleanly under hand
    val packW = w * 0.11f
    val packH = h * 0.14f
    drawRoundRect(
        color = SurfaceLow,
        topLeft = Offset(hand.x - packW * 0.5f, hand.y + 4.dp.toPx()),
        size = Size(packW, packH),
        cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
    )
    drawRoundRect(
        color = MutedGrayText,
        topLeft = Offset(hand.x - packW * 0.5f, hand.y + 4.dp.toPx()),
        size = Size(packW, packH),
        cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
        style = Stroke(width = guideStroke),
    )

    drawLimb(shoulder, elbow, stroke)
    drawLimb(elbow, hand, stroke)
    drawJoint(hip, stroke * 0.6f)
    drawJoint(shoulder, stroke * 0.65f)
    drawJoint(elbow, stroke * 0.55f)
}

/**
 * 4. Close-Grip Push-Ups (Side View):
 * Flat floor push-up with hands placed directly under shoulders and elbows tucked tightly past the ribs.
 */
private fun DrawScope.drawCloseGripPushUps(lift: Float) {
    val w = size.width
    val h = size.height
    val stroke = (minOf(w, h) * 0.026f).coerceIn(4f, 10f)
    val guideStroke = (stroke * 0.4f).coerceAtLeast(2f)

    val floorY = h * 0.84f
    drawLine(
        color = OutlineGray,
        start = Offset(w * 0.06f, floorY),
        end = Offset(w * 0.94f, floorY),
        strokeWidth = guideStroke,
        cap = StrokeCap.Round,
    )

    val foot = Offset(w * 0.18f, floorY)
    val hand = Offset(w * 0.68f, floorY)

    val shoulderLow = Offset(w * 0.68f, floorY - h * 0.11f)
    val shoulderHigh = Offset(w * 0.67f, floorY - h * 0.34f)
    val shoulder = Offset(
        x = shoulderLow.x + (shoulderHigh.x - shoulderLow.x) * lift,
        y = shoulderLow.y + (shoulderHigh.y - shoulderLow.y) * lift,
    )

    val hip = Offset(
        x = foot.x + (shoulder.x - foot.x) * 0.50f,
        y = foot.y + (shoulder.y - foot.y) * 0.50f,
    )

    val headCenter = Offset(shoulder.x + w * 0.095f, shoulder.y - h * 0.03f)

    // Elbows stay tucked tightly back along torso line
    val elbowBackShift = (1f - lift) * w * 0.10f
    val elbow = Offset(
        x = hand.x - elbowBackShift,
        y = (shoulder.y + hand.y) * 0.50f - (1f - lift) * h * 0.05f,
    )

    drawLimb(foot, hip, stroke)
    drawLimb(hip, shoulder, stroke * 1.1f)
    drawLimb(shoulder, elbow, stroke)
    drawLimb(elbow, hand, stroke)
    drawCircle(
        color = PureBlack,
        radius = h * 0.072f,
        center = headCenter,
        style = Stroke(width = stroke),
    )

    // Dashed alignment line showing elbows hugging torso
    if (lift < 0.7f) {
        drawLine(
            color = MutedGrayText,
            start = elbow,
            end = Offset(elbow.x - w * 0.07f, elbow.y),
            strokeWidth = guideStroke,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f)),
        )
    }

    drawJoint(foot, stroke * 0.55f)
    drawJoint(hip, stroke * 0.55f)
    drawJoint(shoulder, stroke * 0.65f)
    drawJoint(elbow, stroke * 0.55f)
    drawJoint(hand, stroke * 0.55f)
}

/**
 * 5. Hammer Curls (Standing Side/3-Quarter View):
 * Upper arm pinned vertical against ribs, forearm curling neutral-grip bottle/dumbbell from thigh up to shoulder.
 */
private fun DrawScope.drawHammerCurls(lift: Float) {
    val w = size.width
    val h = size.height
    val stroke = (minOf(w, h) * 0.026f).coerceIn(4f, 10f)
    val guideStroke = (stroke * 0.4f).coerceAtLeast(2f)

    val floorY = h * 0.90f
    drawLine(
        color = OutlineGray,
        start = Offset(w * 0.16f, floorY),
        end = Offset(w * 0.84f, floorY),
        strokeWidth = guideStroke,
        cap = StrokeCap.Round,
    )

    val cx = w * 0.44f
    val foot = Offset(cx, floorY)
    val hip = Offset(cx, h * 0.54f)
    val shoulder = Offset(cx, h * 0.29f)
    val headCenter = Offset(cx + w * 0.01f, h * 0.16f)

    // Torso & legs
    drawLimb(foot, hip, stroke)
    drawLimb(hip, shoulder, stroke * 1.15f)
    drawCircle(
        color = PureBlack,
        radius = h * 0.074f,
        center = headCenter,
        style = Stroke(width = stroke),
    )

    // Pinned upper arm: elbow remains anchored directly beneath shoulder!
    val elbow = Offset(cx + w * 0.015f, h * 0.48f)
    drawLimb(shoulder, elbow, stroke)

    // Forearm swings around fixed elbow from +82 deg (hanging down) to -45 deg (curled up)
    val forearmLen = h * 0.20f
    val angleDeg = 82f - (128f * lift)
    val angleRad = (angleDeg * PI / 180.0).toFloat()
    val hand = Offset(
        x = elbow.x + cos(angleRad) * forearmLen,
        y = elbow.y + sin(angleRad) * forearmLen,
    )

    // Arc guide showing strict elbow hinge path
    drawArc(
        color = OutlineGray,
        startAngle = -46f,
        sweepAngle = 128f,
        useCenter = false,
        topLeft = Offset(elbow.x - forearmLen, elbow.y - forearmLen),
        size = Size(forearmLen * 2f, forearmLen * 2f),
        style = Stroke(
            width = guideStroke * 0.8f,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f)),
        ),
    )

    drawLimb(elbow, hand, stroke)

    // Vertical hammer-grip weight (thumbs-up orientation)
    val weightW = stroke * 1.3f
    val weightH = stroke * 3.0f
    drawRoundRect(
        color = MutedGrayText,
        topLeft = Offset(hand.x - weightW * 0.5f, hand.y - weightH * 0.5f),
        size = Size(weightW, weightH),
        cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
    )

    drawJoint(shoulder, stroke * 0.65f)
    drawJoint(elbow, stroke * 0.65f)
}
