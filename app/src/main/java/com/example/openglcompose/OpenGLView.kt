package com.example.openglcompose

import android.opengl.GLSurfaceView
import android.content.Context
import javax.microedition.khronos.egl.EGLConfig
import android.opengl.GLES20
import android.util.Log
import de.javagl.obj.ObjData
import de.javagl.obj.ObjReader
import de.javagl.obj.ObjUtils
import freemap.openglwrapper.GLMatrix
import javax.microedition.khronos.opengles.GL10
import freemap.openglwrapper.GPUInterface
import freemap.openglwrapper.OpenGLUtils
import java.io.IOException
import java.nio.FloatBuffer
import java.nio.IntBuffer

class OpenGLView(val ctx: Context)  :GLSurfaceView(ctx), GLSurfaceView.Renderer {
    init {
        setEGLContextClientVersion(2) // specify OpenGL ES 2.0
        setRenderer(this) // set the renderer for this GLSurfaceView
    }

    lateinit var gpu: GPUInterface
    var refUColour = -1
    var refUViewMtx = -1
    var refUProjMtx = -1
    var refUModelMtx = -1
    var refAVertex = -1
    val red = floatArrayOf(1.0f, 0.0f, 0.0f, 1.0f)
    val yellow = floatArrayOf(1.0f, 1.0f, 0.0f, 1.0f)
    val cyan = floatArrayOf(0.0f, 1.0f, 1.0f, 1.0f)

    val viewMatrix = GLMatrix()
    val projMatrix = GLMatrix()
    val modelMatrix = GLMatrix()

    var fbuf: FloatBuffer? = null
    var ibuf: IntBuffer? = null
    var tbuf: FloatBuffer? = null
    var tibuf: IntBuffer? = null
    var refTextureUnit = -1
    var refATexCoord = -1

    // We initialise the rendering here
    override fun onSurfaceCreated(unused: GL10, config: EGLConfig) {
        // Set the background colour (red=0, green=0, blue=0, alpha=1)
        GLES20.glClearColor(0.0f, 0.0f, 0.0f, 1.0f)

        // Enable depth testing - will cause nearer 3D objects to automatically
        // be drawn over further objects
        GLES20.glClearDepthf(1.0f)
        GLES20.glEnable(GLES20.GL_DEPTH_TEST)
        GLES20.glEnable(GLES20.GL_CULL_FACE)


        gpu = GPUInterface("mainGpu")
        try {
            if(!gpu.loadShaders(ctx.assets, "vertex.glsl", "fragment.glsl")) {
                Log.e("MODELS", gpu.lastShaderError)
            } else {
                val coords = floatArrayOf (
                    0f, 0f,-3f,
                    1f, 0f, -3f,
                    0.5f, 1f, -3f,
                    -0.5f, 0f, -6f,
                    0.5f, 0f, -6f,
                    0f, 1f, -6f
                        )

                refUColour = gpu.getUniformLocation("uColour")
                refUViewMtx = gpu.getUniformLocation("uViewMtx")
                refUProjMtx = gpu.getUniformLocation("uProjMtx")
                refUModelMtx = gpu.getUniformLocation("uModelMtx")

                Log.d("MODELS", "Matrix locations : $refUViewMtx $refUProjMtx $refUModelMtx")


            }
        } catch (e: IOException) {
            Log.e("MODELS", e.stackTraceToString())
        }
    }

    // We draw our shapes here
    override fun onDrawFrame(unused: GL10) {
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT or GLES20.GL_DEPTH_BUFFER_BIT)

        viewMatrix.setAsIdentityMatrix()
        gpu.sendMatrix(refUViewMtx, viewMatrix)

        //modelMatrix.applyRotationMatrix(45f, 0f, 1f, 0f)

    }

    // Used if the screen is resized
    override fun onSurfaceChanged(unused: GL10, w: Int, h: Int) {
        GLES20.glViewport(0, 0, w, h)
        val aspect = w.toFloat() / h
        projMatrix.setProjectionMatrix(60f, aspect, 0.001f, 1000f)
        if(refUProjMtx > -1) {
            gpu.sendMatrix(refUProjMtx, projMatrix)
        }
    }
}