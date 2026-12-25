precision highp float;
varying vec2 uv;
uniform float time, aspect, intensity, palette, density;
uniform sampler2D noiseTex;

vec4 rnd(vec2 p) {
    return texture2D(noiseTex,(p+.5)/256.);
}

uniform sampler2D atlas;
void main() {
    vec2 p = vec2((uv.x-.5)*aspect,uv.y);
    float h = .46;
    float depth = max(h-p.y,0.);
    float y = abs(p.y-h);
    float t = time;
    vec2 q = vec2(p.x,y);
    float wave = 0.;
    if(depth>0.) {
        vec2 water = vec2(p.x*31.,depth*248.);
        wave = rnd(water+vec2(-t*1.6,t*3.)).r-.5;
        wave += .62*(rnd(water*.46-vec2(.38,t*1.7)).g-.5);
        wave += .26*sin(depth*122.+p.x*8.-t*1.52);
        q.x += wave*(.016+depth*.16);
        q.y *= .38+wave*.57;
    }
    vec3 col = mix(vec3(.002,.003,.014),vec3(.036,.065,.119),exp(-y*6.));
    q.x -= .013*t+.027*sin(t*.23);
    q.y += .006;
    vec3 lights = texture2D(atlas,q*vec2(.25,1.)).rgb;
    col += lights*lights*2.5;
    if(depth>0.) col *= (.52+wave*.41)*exp(-depth*2.);
    col += vec3(.048,.047,.073)*exp(-y*32.);
    col *= 1.-.62*dot(uv-.5,uv-.5);
    gl_FragColor = vec4(pow(1.-exp(-col*intensity*2.),vec3(.78)),1.);
}
