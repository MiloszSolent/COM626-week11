attribute vec4 aVertex;
uniform mat4 uViewMtx, uModelMtx, uProjMtx;

void main (void) {
    gl_Position = uProjMtx * uViewMtx * uModelMtx * aVertex;
}