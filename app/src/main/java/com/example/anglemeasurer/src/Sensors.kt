package com.example.anglemeasurer.src

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlin.math.roundToInt

enum class MeasurementMode {
    SIDEWAYS,          // Steering wheel rotation
    FORWARD_BACKWARD   // Tilt away/towards user
}

enum class BaselineMode {
    HORIZONTAL,        // 0 degrees baseline
    VERTICAL           // 90 degrees baseline
}

data class AngleData(
    val angle: Int = 0,
    val pitch: Int = 0,
    val roll: Int = 0,
    val azimuth: Int = 0,
    val mode: MeasurementMode = MeasurementMode.SIDEWAYS,
    val baseline: BaselineMode = BaselineMode.HORIZONTAL
)

class AngleSensor(context: Context) {
    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val rotationVectorSensor = sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)

    fun getAngleData(
        mode: MeasurementMode = MeasurementMode.SIDEWAYS,
        baseline: BaselineMode = BaselineMode.HORIZONTAL
    ): Flow<AngleData> = callbackFlow {
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent?) {
                if (event?.sensor?.type == Sensor.TYPE_ROTATION_VECTOR) {
                    val rotationMatrix = FloatArray(9)
                    SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)

                    // Get gravity vector from rotation matrix (3rd row)
                    val gravityX = rotationMatrix[6]
                    val gravityY = rotationMatrix[7]
                    val gravityZ = rotationMatrix[8]

                    val pitchVal = Math.toDegrees(Math.atan2(gravityY.toDouble(), gravityZ.toDouble())).roundToInt()
                    val rollVal = Math.toDegrees(Math.atan2(gravityX.toDouble(), gravityZ.toDouble())).roundToInt()

                    // Sideways (steering wheel) rotation: atan2(X, Y)
                    var sidewaysAngle = Math.toDegrees(Math.atan2(gravityX.toDouble(), gravityY.toDouble())).roundToInt()

                    // Adjust based on baseline
                    if (baseline == BaselineMode.VERTICAL) {
                        sidewaysAngle -= 90
                    }

                    val activeAngle = when (mode) {
                        MeasurementMode.SIDEWAYS -> sidewaysAngle
                        MeasurementMode.FORWARD_BACKWARD -> pitchVal
                    }

                    val orientationValues = FloatArray(3)
                    SensorManager.getOrientation(rotationMatrix, orientationValues)
                    val azimuthVal = Math.toDegrees(orientationValues[0].toDouble()).roundToInt()

                    trySend(
                        AngleData(
                            angle = activeAngle,
                            pitch = pitchVal,
                            roll = rollVal,
                            azimuth = azimuthVal,
                            mode = mode,
                            baseline = baseline
                        )
                    )
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }

        if (rotationVectorSensor != null) {
            sensorManager.registerListener(listener, rotationVectorSensor, SensorManager.SENSOR_DELAY_UI)
        }

        awaitClose {
            sensorManager.unregisterListener(listener)
        }
    }
}
