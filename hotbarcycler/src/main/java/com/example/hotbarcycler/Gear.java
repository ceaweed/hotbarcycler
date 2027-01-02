package com.example.hotbarcycler;

import com.example.hotbarcycler.HudPart.Box;
import static com.example.hotbarcycler.HudPart.INVENTORY;

/** Free positions use a fraction of the available space, so edges stay anchored. */
public enum Gear {
    ARMOR("Armor",4), OFFHAND("Offhand",1);
    public final String label;
    public final int count;
    Gear(String label,int count) { this.label=label; this.count=count; }

    public record Position(float x,float y,float scale) {}
    public Position position(HotbarCyclerConfig c) { return this==ARMOR ? c.armorPos : c.offhandPos; }
    public void set(HotbarCyclerConfig c, Position p) {
        if(this==ARMOR) c.armorPos=p; else c.offhandPos=p;
    }
    public void detach(HotbarCyclerConfig c) {
        set(c, new Position(this==ARMOR ? .10f : .90f,.5f,1));
    }
    public int cell(HotbarCyclerConfig c) {
        int h=INVENTORY.slotHeight(c);
        return c.armorPos==null && c.offhandPos==null
                ? Math.max(12,(4*h+2*c.gap+Math.max(0,c.inventoryOverlayHotbarPadding))/5) : h;
    }
    public int top(HotbarCyclerConfig c) {
        return this==OFFHAND && c.armorPos==null ? 6+4*cell(c) : 6;
    }
    private static float clamp(float n,float min,float max) { return Math.max(min,Math.min(n,max)); }
    private float scale(HotbarCyclerConfig c,int sw,int sh,float value) {
        int size=INVENTORY.slotWidth(c);
        return Math.min(Math.min((float)sw/size,(float)sh/(size*count)),clamp(value,.5f,4f));
    }
    public Box box(HotbarCyclerConfig c,int sw,int sh) {
        Position p=position(c);
        int size=INVENTORY.slotWidth(c);
        if(p==null){
            Box b=INVENTORY.box(c,sw,sh);
            return new Box(b.x()+Math.round((INVENTORY.baseWidth(c)-size-6)*b.sx()),
                    b.y()+Math.round(top(c)*b.sy()),Math.round(size*b.sx()),Math.round(cell(c)*count*b.sy()),b.sx(),b.sy());
        }
        float s=scale(c,sw,sh,p.scale);
        int w=Math.round(size*s), h=Math.round(size*count*s);
        return new Box(Math.round(clamp(p.x,0f,1f)*(sw-w)),Math.round(clamp(p.y,0f,1f)*(sh-h)),w,h,s,s);
    }
    public void place(HotbarCyclerConfig c,int sw,int sh,int x,int y,float desired) {
        float s=scale(c,sw,sh,desired);
        float size=INVENTORY.slotWidth(c)*s;
        set(c,new Position(clamp((float)x/Math.max(1,sw-Math.round(size)),0f,1f),
                clamp((float)y/Math.max(1,sh-Math.round(count*size)),0f,1f),s));
    }
}
