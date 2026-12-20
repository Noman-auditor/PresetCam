package com.example.presetcam.camera

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Matrix
import android.graphics.Paint
import android.view.TextureView
import android.view.View
import androidx.media3.common.Player
import androidx.media3.common.VideoSize
import androidx.media3.session.MediaController
import kotlin.math.max
import kotlin.math.min

interface VirtualVideoOutput {

    fun attach(
        controller: MediaController,
        target: TextureView
    )

    fun detach()

    fun captureFrame(): Bitmap?
}

class VirtualCameraManager : VirtualVideoOutput {

    private var controller: MediaController? = null

    private var target: TextureView? = null

    private var fillScreen = true

    private var mirror = false

    private var grayscale = false

    private val videoListener = object : Player.Listener {

        override fun onVideoSizeChanged(
            videoSize: VideoSize
        ) {
            updateTransform()
        }
    }

    private val layoutListener =
        View.OnLayoutChangeListener { _, _, _, _, _, _, _, _, _ ->

            updateTransform()
        }

    override fun attach(
        controller: MediaController,
        target: TextureView
    ) {

        if (
            this.controller === controller &&
            this.target === target
        ) return

        detach()

        if (!controller.isConnected) return

        this.controller = controller

        this.target = target

        target.addOnLayoutChangeListener(
            layoutListener
        )

        controller.addListener(videoListener)

        controller.setVideoTextureView(target)

        updateTransform()

        updateFilter()
    }

    fun configure(
        fillScreen: Boolean,
        mirror: Boolean,
        grayscale: Boolean
    ) {

        if (
            this.fillScreen == fillScreen &&
            this.mirror == mirror &&
            this.grayscale == grayscale
        ) return

        this.fillScreen = fillScreen

        this.mirror = mirror

        this.grayscale = grayscale

        updateTransform()

        updateFilter()
    }

    private fun updateTransform() {

        val view = target ?: return

        val size = controller?.videoSize ?: return

        val width = view.width.toFloat()

        val height = view.height.toFloat()

        if (
            width <= 0f ||
            height <= 0f ||
            size.width <= 0 ||
            size.height <= 0
        ) return

        val sourceWidth =
            size.width * size.pixelWidthHeightRatio

        val sourceHeight = size.height.toFloat()

        val scale = if (fillScreen) {

            max(
                width / sourceWidth,
                height / sourceHeight
            )

        } else {

            min(
                width / sourceWidth,
                height / sourceHeight
            )
        }

        val scaleX = sourceWidth * scale / width

        val scaleY = sourceHeight * scale / height

        val matrix = Matrix()

        matrix.setScale(
            if (mirror) -scaleX else scaleX,
            scaleY,
            width / 2f,
            height / 2f
        )

        view.setTransform(matrix)
    }

    private fun grayscalePaint(): Paint {

        val colorMatrix = ColorMatrix()

        colorMatrix.setSaturation(0f)

        return Paint(
            Paint.ANTI_ALIAS_FLAG or
                    Paint.FILTER_BITMAP_FLAG
        ).apply {

            colorFilter = ColorMatrixColorFilter(
                colorMatrix
            )
        }
    }

    private fun updateFilter() {

        val view = target ?: return

        if (grayscale) {

            view.setLayerType(
                View.LAYER_TYPE_HARDWARE,
                grayscalePaint()
            )

        } else {

            view.setLayerType(
                View.LAYER_TYPE_NONE,
                null
            )
        }
    }

    override fun captureFrame(): Bitmap? {

        val view = target ?: return null

        if (!view.isAvailable) return null

        val input = view.bitmap ?: return null

        if (!grayscale) return input

        val processed = Bitmap.createBitmap(
            input.width,
            input.height,
            Bitmap.Config.ARGB_8888
        )

        val canvas = Canvas(processed)

        canvas.drawBitmap(
            input,
            0f,
            0f,
            grayscalePaint()
        )

        input.recycle()

        return processed
    }

    override fun detach() {

        val oldView = target

        val oldController = controller

        oldView?.removeOnLayoutChangeListener(
            layoutListener
        )

        if (oldController != null) {

            oldController.removeListener(
                videoListener
            )

            if (
                oldView != null &&
                oldController.isConnected
            ) {

                oldController.clearVideoTextureView(
                    oldView
                )
            }
        }

        target = null

        controller = null
    }
}
