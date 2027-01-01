import com.example.hotbarcycler.*;
import com.example.hotbarcycler.HudPart.*;
import com.google.gson.Gson;

public class EditorTest {
    public static void main(String[] args) {
        var cfg = new Gson().fromJson("{\"columnScale\":1.25,\"columnPreviewOffsetX\":0}", HotbarCyclerConfig.class);
        assert HudPart.COLUMN.box(cfg,640,360).sy() == 1.25f;
        int count = 0;
        for (HudPart p : HudPart.values()) {
            for (int sw : new int[]{320,427,640,853,1920})
            for (int sh : new int[]{240,360,481,1080})
            for (float scale : new float[]{.5f,.75f,1,1.25f,2,4})
            for (Handle grip : Handle.values())
            for (int dx : new int[]{-2000,-15,0,10,2000})
            for (int dy : new int[]{-2000,-10,0,25,2000}) {
                p.place(cfg, sw, sh, 50, 60, scale, scale);
                Box a = p.box(cfg, sw, sh);
                assert a.handle(a.x()+a.w()/2., a.y()+a.h()/2.) == Handle.MOVE;
                p.drag(cfg, sw, sh, a, grip, dx, dy);
                Box b = p.box(cfg, sw, sh);
                assert b.x()>=0 && b.y()>=0 && b.x()+b.w()<=sw && b.y()+b.h()<=sh;
                if(grip==Handle.MOVE) {
                    assert a.w()==b.w() && a.h()==b.h();
                } else {
                    if(grip.dx==0) assert a.w()==b.w() && a.x()==b.x();
                    if(grip.dy==0) assert a.h()==b.h() && a.y()==b.y();
                    if(grip.dx<0) assert a.x()+a.w()==b.x()+b.w();
                    if(grip.dy<0) assert a.y()+a.h()==b.y()+b.h();
                    if(grip.dx>0) assert a.x()==b.x();
                    if(grip.dy>0) assert a.y()==b.y();
                    if(grip.dx*grip.dy!=0) assert Math.abs(a.sx()/a.sy()-b.sx()/b.sy())<.001;
                }
                count++;
            }
            p.place(cfg, 1000, 600, 100, 100, 1, 1);
            Box a=p.box(cfg,1000,600);
            p.drag(cfg,1000,600,a,Handle.RIGHT,10,30);
            Box b=p.box(cfg,1000,600);
            assert b.w()==a.w()+10 && b.h()==a.h();
            assert b.equals(p.box(cfg.copy(),1000,600));
            p.drag(cfg,1000,600,b,Handle.SE,12,40);
            Box z=p.box(cfg,1000,600);
            assert Math.abs(b.sx()/b.sy()-z.sx()/z.sy())<.001;
        }
        System.out.println(count+" editor checks passed");
    }
}
