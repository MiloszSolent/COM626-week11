attribute vec4 aVertex;
uniform mat4 uViewMtx, uModelMtx, uProjMtx;

attribute vec2 aTexCoord;
varying vec2 vTextureValue;

void main (void) {
    gl_Position = uProjMtx * uViewMtx * uModelMtx * aVertex;
    vTextureValue = vec2(aTexCoord.s, 1.0 - aTexCoord.t);
}