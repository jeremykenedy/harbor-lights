package com.jeremykenedy.harborlights;

import static android.opengl.GLES20.*;

import android.content.Context;
import android.opengl.GLSurfaceView;
import java.io.*;
import java.nio.*;
import java.util.Random;
import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

final class HarborRenderer implements GLSurfaceView.Renderer {
  private final Context context;
  private final HarborOptions options;
  volatile float seconds;
  private int program, width, height;
  private FloatBuffer vertices;

  HarborRenderer(Context context, HarborOptions options) {
    this.context = context;
    this.options = options;
  }

  private int shader(int type, String file) {
    try (InputStream stream = context.getAssets().open(file)) {
      ByteArrayOutputStream bytes = new ByteArrayOutputStream();
      byte[] chunk = new byte[4096];
      for (int n; (n = stream.read(chunk)) != -1; ) bytes.write(chunk, 0, n);
      int shader = glCreateShader(type);
      glShaderSource(shader, bytes.toString("UTF-8"));
      glCompileShader(shader);
      int[] status = new int[1];
      glGetShaderiv(shader, GL_COMPILE_STATUS, status, 0);
      if (status[0] == 0) throw new IllegalStateException(file + " " + glGetShaderInfoLog(shader));
      return shader;
    } catch (IOException e) {
      throw new IllegalStateException(file, e);
    }
  }

  private int link(String fragment) {
    int p = glCreateProgram();
    int vs = shader(GL_VERTEX_SHADER, "scene.vert"), fs = shader(GL_FRAGMENT_SHADER, fragment);
    glAttachShader(p, vs);
    glAttachShader(p, fs);
    glBindAttribLocation(p, 0, "grid");
    glLinkProgram(p);
    glDeleteShader(vs);
    glDeleteShader(fs);
    int[] status = new int[1];
    glGetProgramiv(p, GL_LINK_STATUS, status, 0);
    if (status[0] == 0) throw new IllegalStateException(glGetProgramInfoLog(p));
    glUseProgram(p);
    glUniform1f(glGetUniformLocation(p, "intensity"), options.brightness);
    glUniform1f(glGetUniformLocation(p, "density"), options.density);
    glUniform1f(glGetUniformLocation(p, "palette"), options.palette);
    return p;
  }

  @Override
  public void onSurfaceCreated(GL10 gl, EGLConfig config) {
    program = link("scene.frag");
    glEnableVertexAttribArray(0);
    glClearColor(.003f, .005f, .014f, 1);
    vertices = ByteBuffer.allocateDirect(32).order(ByteOrder.nativeOrder()).asFloatBuffer();
    vertices.put(new float[] {0, 0, 1, 0, 0, 1, 1, 1}).position(0);
    int[] texture = new int[1];
    glGenTextures(1, texture, 0);
    glActiveTexture(GL_TEXTURE0);
    glBindTexture(GL_TEXTURE_2D, texture[0]);
    byte[] noise = new byte[256 * 256 * 4];
    new Random(4137).nextBytes(noise);
    ByteBuffer data = ByteBuffer.allocateDirect(noise.length);
    data.put(noise).rewind();
    glTexImage2D(GL_TEXTURE_2D, 0, GL_RGBA, 256, 256, 0, GL_RGBA, GL_UNSIGNED_BYTE, data);
    glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, GL_LINEAR);
    glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MAG_FILTER, GL_LINEAR);
    createAtlas();
  }

  private void createAtlas() {
    int[] target = new int[1];
    int[] atlas = new int[1];
    glGenFramebuffers(1, target, 0);
    glBindFramebuffer(GL_FRAMEBUFFER, target[0]);
    glGenTextures(1, atlas, 0);
    glActiveTexture(GL_TEXTURE1);
    glBindTexture(GL_TEXTURE_2D, atlas[0]);
    glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, GL_LINEAR);
    glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MAG_FILTER, GL_LINEAR);
    glTexImage2D(GL_TEXTURE_2D, 0, GL_RGBA, 2048, 512, 0, GL_RGBA, GL_UNSIGNED_BYTE, null);
    glFramebufferTexture2D(GL_FRAMEBUFFER, GL_COLOR_ATTACHMENT0, GL_TEXTURE_2D, atlas[0], 0);
    if (glCheckFramebufferStatus(GL_FRAMEBUFFER) != GL_FRAMEBUFFER_COMPLETE)
      throw new IllegalStateException("Unable to render lighting texture");
    glViewport(0, 0, 2048, 512);
    int paint = link("atlas.frag");
    glVertexAttribPointer(0, 2, GL_FLOAT, false, 0, vertices);
    glDrawArrays(GL_TRIANGLE_STRIP, 0, 4);
    glBindFramebuffer(GL_FRAMEBUFFER, 0);
    glDeleteFramebuffers(1, target, 0);
    glDeleteProgram(paint);
    glGenerateMipmap(GL_TEXTURE_2D);
    glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, GL_LINEAR_MIPMAP_LINEAR);
    glUseProgram(program);
    glUniform1i(glGetUniformLocation(program, "atlas"), 1);
    glActiveTexture(GL_TEXTURE0);
  }

  @Override
  public void onSurfaceChanged(GL10 gl, int w, int h) {
    width = w;
    height = h;
    glViewport(0, 0, w, h);
    glUseProgram(program);
    glUniform1f(glGetUniformLocation(program, "aspect"), (float) w / h);
  }

  @Override
  public void onDrawFrame(GL10 gl) {
    float t = seconds * options.speed;
    glUseProgram(program);
    glUniform1f(glGetUniformLocation(program, "time"), t);
    glVertexAttribPointer(0, 2, GL_FLOAT, false, 0, vertices);
    glDrawArrays(GL_TRIANGLE_STRIP, 0, 4);
  }
}
