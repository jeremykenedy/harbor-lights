precision highp float;
varying vec2 uv;
uniform float time, aspect, intensity, palette, density;
uniform sampler2D noiseTex;

vec4 rnd(vec2 p) {
    return texture2D(noiseTex,(p+.5)/256.);
}

vec3 lightColor(float k) {
    vec3 warm = mix(vec3(1.,.28,.044),vec3(1.,.8,.47),k);
    vec3 blue = mix(vec3(.08,.35,1.),vec3(.66,.91,1.),k);
    if(palette>.5 && palette<1.5) return warm;
    if(palette>1.5) return mix(vec3(.08,.69,1.),vec3(1.,.08,.38),k);
    return k>.46 ? warm : blue;
}

void main() {
    vec2 q = uv*vec2(4.,1.);
    float depth = 0., t = 0.;
    vec3 col = vec3(0.);
    for(int layer=0;layer<3;layer++) {
        float z = float(layer);
        vec2 scale = vec2(37.-z*15.,32.-z*13.);
        vec2 v = (q-vec2(t*(.003+.003*z),0.))*scale;
        v.y += .18;
        vec2 cell = floor(v);
        vec3 lights = vec3(0.);
        for(int ix=-1;ix<=1;ix++) {
            for(int iy=-1;iy<=1;iy++) {
                vec2 id = cell+vec2(float(ix),float(iy));
                vec4 r = rnd(vec2(mod(id.x,scale.x*4.),id.y)+vec2(z*91.,43.));
                vec2 delta = v-id-.13-.74*r.xy;
                float tower = rnd(vec2(mod(id.x,scale.x*4.),10.+z)).g;
                float high = (1.+5.*tower)*(1.-z*.34);
                float mask = step(0.,id.y)*step(id.y,high)*step(.56-density*.15,r.a);
                float radius = (.08+.057*z)*(.6+.94*r.x)+depth*.33;
                float d = length(delta)/radius;
                float core = 1.-smoothstep(.71,1.16,d);
                float rim = exp(-abs(d-.88)*10.);
                float haze = .092*exp(-d*d*.22);
                lights += lightColor(r.b)*(.47*core+.31*rim+haze)*mask*(.34+1.2*r.g);
            }
        }
        col += lights*(.98-.26*z);
    }
    gl_FragColor = vec4(sqrt(col*.4),1.);
}
