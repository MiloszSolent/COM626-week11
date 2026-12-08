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
    lateinit var gpu2: GPUInterface
    var refUColour = -1
    var refUViewMtx = -1
    var refUViewMtx2 = -1
    var refUProjMtx = -1
    var refUProjMtx2 = -1
    var refUModelMtx = -1
    var refUModelMx2 = -1
    var refAVertex = -1
    var refAVertex2 = -1
    var refUTexture = -1

    val red = floatArrayOf(1.0f, 0.0f, 0.0f, 1.0f)
    val yellow = floatArrayOf(1.0f, 1.0f, 0.0f, 1.0f)
    val cyan = floatArrayOf(0.0f, 1.0f, 1.0f, 1.0f)

    var vertexBufferId = 0
    var vertexBufferId2 = 0
    var indexBufferId = 0
    var indexBufferId2 = 0

    val viewMatrix = GLMatrix()
    val viewMatrix2 = GLMatrix()
    val projMatrix = GLMatrix()
    val projMatrix2 = GLMatrix()
    val modelMatrix = GLMatrix()
    val modelMatrix2 = GLMatrix()

    var vbuf: FloatBuffer? = null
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
        gpu2 = GPUInterface("obj")

        gpu2.loadShaders(ctx.assets, "vertex2.glsl", "fragment2.glsl")

        try {
            if(!gpu.loadShaders(ctx.assets, "vertex.glsl", "fragment.glsl")) {
                Log.e("MODELS", gpu.lastShaderError)
            } else {
                val coords = floatArrayOf (
                    0f, 0f,-3f, 0f, 0f,
                    1f, 0f, -3f, 1f, 0f,
                    0.5f, 1f, -3f, 0.5f, 1f,
                    -0.5f, 0f, -6f, 0f, 1f,
                    0.5f, 0f, -6f, 1f, 1f,
                    0f, 1f, -6f, 0.5f, 0f,
                )

                val indeces = shortArrayOf(
                    0, 1, 2,
                    3, 4, 5
                )

                refUColour = gpu.getUniformLocation("uColour")
                refUViewMtx = gpu.getUniformLocation("uViewMtx")
                refUProjMtx = gpu.getUniformLocation("uProjMtx")
                refUModelMtx = gpu.getUniformLocation("uModelMtx")

                Log.d("MODELS", "Matrix locations : $refUViewMtx $refUProjMtx $refUModelMtx")

                val vertexBuffer = OpenGLUtils.makeFloatBuffer(coords)
                val indexBuffer = OpenGLUtils.makeShortBuffer(indeces)

                val textureId = OpenGLUtils.loadTextureFromFile(ctx.assets, "cats_small.jpg", GLES20.GL_TEXTURE0)
                Log.d("MODELS", "texture id $textureId")
                refAVertex = gpu.getAttribLocation("aVertex")
                refUTexture = gpu.getUniformLocation("uTexture")
                gpu.setUniformInt(refUTexture, 0)
                refATexCoord = gpu.getAttribLocation("aTexCoord")
                Log.d("MODELS", "Misc shader locations : $refAVertex $refATexCoord $refUTexture")

                val array = IntArray(2)
                GLES20.glGenBuffers(2, array, 0)

                vertexBufferId = array[0]
                indexBufferId = array[1]

                GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, vertexBufferId)
                GLES20.glBufferData(GLES20.GL_ARRAY_BUFFER, vertexBuffer.limit() * Float.SIZE_BYTES, vertexBuffer, GLES20.GL_STATIC_DRAW)

                GLES20.glBindBuffer(GLES20.GL_ELEMENT_ARRAY_BUFFER, indexBufferId)
                GLES20.glBufferData(GLES20.GL_ELEMENT_ARRAY_BUFFER, indexBuffer.limit() * Short.SIZE_BYTES, indexBuffer, GLES20.GL_STATIC_DRAW)

                val inputStream = ctx.assets.open("cow.obj")
                val obj = ObjReader.read(inputStream)
                val renderableObj = ObjUtils.convertToRenderable(obj)

                vbuf = ObjData.getVertices(renderableObj)
                ibuf = ObjData.getFaceVertexIndices(renderableObj)

                refAVertex2 = gpu2.getAttribLocation("aVertex")
                refUColour = gpu2.getUniformLocation("uColour")
                refUModelMx2 = gpu2.getUniformLocation("uModelMtx")
                refUViewMtx2 = gpu2.getUniformLocation("uViewMtx")
                refUProjMtx2 = gpu2.getUniformLocation("uProjMtx")

                val array2 = IntArray(2)
                GLES20.glGenBuffers(2, array2, 0)

                vertexBufferId2 = array2[0]
                indexBufferId2 = array2[1]

                GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, vertexBufferId2)
                GLES20.glBufferData(GLES20.GL_ARRAY_BUFFER, vertexBuffer.limit() * Float.SIZE_BYTES, vbuf, GLES20.GL_STATIC_DRAW)

                GLES20.glBindBuffer(GLES20.GL_ELEMENT_ARRAY_BUFFER, indexBufferId2)
                GLES20.glBufferData(GLES20.GL_ELEMENT_ARRAY_BUFFER, indexBuffer.limit() * Short.SIZE_BYTES, ibuf, GLES20.GL_STATIC_DRAW)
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

        modelMatrix.setAsIdentityMatrix()
        gpu.sendMatrix(refUModelMtx, modelMatrix)

        viewMatrix2.setAsIdentityMatrix()
        gpu.sendMatrix(refUViewMtx2, viewMatrix2)

        modelMatrix2.setAsIdentityMatrix()
        gpu.sendMatrix(refUModelMx2, modelMatrix2)

        //modelMatrix.applyRotationMatrix(45f, 0f, 1f, 0f)

      //  Log.d("MODELS", "buffer ids $vertexBufferId $indexBufferId")
//        GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, vertexBufferId)
//        GLES20.glVertexAttribPointer(refAVertex, 3, GLES20.GL_FLOAT, false, 20, 0)
//        GLES20.glVertexAttribPointer(refATexCoord, 2, GLES20.GL_FLOAT, false, 20, 3 * Float.SIZE_BYTES)
//
//        GLES20.glBindBuffer(GLES20.GL_ELEMENT_ARRAY_BUFFER, indexBufferId)
//
//        GLES20.glDrawElements(GLES20.GL_TRIANGLES, 6, GLES20.GL_UNSIGNED_SHORT, 0)


        GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, vertexBufferId2)
        GLES20.glVertexAttribPointer(refAVertex2, 3, GLES20.GL_FLOAT, false, 20, 0)
        GLES20.glVertexAttribPointer(refATexCoord, 2, GLES20.GL_FLOAT, false, 20, 3 * Float.SIZE_BYTES)

        GLES20.glBindBuffer(GLES20.GL_ELEMENT_ARRAY_BUFFER, indexBufferId2)

        GLES20.glDrawElements(GLES20.GL_TRIANGLES, 6, GLES20.GL_UNSIGNED_SHORT, 0)
    }

    // Used if the screen is resized
    override fun onSurfaceChanged(unused: GL10, w: Int, h: Int) {
        GLES20.glViewport(0, 0, w, h)
        val aspect = w.toFloat() / h
        projMatrix.setProjectionMatrix(60f, aspect, 0.001f, 1000f)
        if(refUProjMtx > -1) {
            gpu.sendMatrix(refUProjMtx, projMatrix)
        }
        if(refUProjMtx2 > -1) {
            gpu2.sendMatrix(refUProjMtx2, projMatrix2)
        }
    }
}