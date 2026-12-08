precision mediump float;

uniform sampler2D uTexture;
varying vec2 vTextureValue;

void main (void) {
  gl_FragColor = texture2D(uTexture, vTextureValue);
}