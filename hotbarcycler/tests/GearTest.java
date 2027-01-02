package com.example.hotbarcycler;
import static com.example.hotbarcycler.HudPart.*;
import static com.example.hotbarcycler.Gear.*;
public class GearTest {
 public static void main(String[] args) {
    var c=new HotbarCyclerConfig();
    c.equipment=true;
    int full=INVENTORY.baseWidth(c);
    for(var part:Gear.values()) {
        var b=part.box(c,480,270);
        part.place(c,480,270,b.x()-33,b.y()+9,b.sx());
        assert part.box(c,480,270).x()==b.x()-33;
        assert part.box(c,480,270).y()==b.y()+9;
        assert part.box(c,480,270).equals(part.box(c.copy(),480,270));
    }
    assert INVENTORY.baseWidth(c)<full;
    var saved=c.layout();
    ARMOR.set(c,null);
    assert INVENTORY.baseWidth(c)==full && OFFHAND.position(c)!=null;
    saved.restore(c);
    assert !c.attachedGear();
    for(int sw:new int[]{320,427,640,1920}) for(int sh:new int[]{240,360,1080})
    for(int size:new int[]{16,20,96}) for(float scale:new float[]{.5f,1,1.8f,4})
    for(var part:Gear.values()) {
        c.inventoryOverlaySlotSize=size;
        part.place(c,640,360,635,355,scale);
        var b=part.box(c,sw,sh);
        assert b.x()>=0 && b.y()>=0 && b.x()+b.w()<=sw && b.y()+b.h()<=sh : b;
    }
    System.out.println("Gear placement and persistence passed");
 }
}
