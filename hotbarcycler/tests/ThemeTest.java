package com.example.hotbarcycler;
import static com.example.hotbarcycler.HotbarCyclerConfig.*;
import static com.example.hotbarcycler.HudPart.*;
public class ThemeTest {
    public static void main(String[] args) {
        var c=new HotbarCyclerConfig();
        c.columnMode=Mode.HOLD;
        for(var t:Theme.values()){
            c.applyTheme(t);
            c=c.copy();
            assert c.theme()==t;
            if(t==Theme.VANILLA){
                for(var p:values()) assert c.mode(p)==Mode.OFF;
                assert c.hotbar==Bar.VANILLA;
                continue;
            }
            assert c.mode(COLUMN)==Mode.HOLD;
            assert c.rowDock==Dock.LEFT && c.dockGap==0;
            for(int width=320;width<2048;width++){
                var box=ROW.box(c,width,240);
                assert box.x()+box.w()==width/2-91 && box.y()==218 && box.h()==22;
            }
        }
        c.applyTheme(Theme.DARK);
        assert c.mode(COLUMN)==Mode.HOLD && c.hotbar==Bar.DARK;
        c.setStyle(INVENTORY,Style.TRANSPARENT);
        assert c.copy().theme()==null && c.style(ROW)==Style.DARK;
        c.rowDock=Dock.FREE;
        c.setStyle(ROW,Style.SILVER);
        assert !c.copy().docked();
        System.out.println("Theme, docking, visibility and persistence checks passed");
    }
}
