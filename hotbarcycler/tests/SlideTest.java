package com.example.hotbarcycler;

public class SlideTest {
    public static void main(String[] args) {
        var gson=new com.google.gson.Gson();
        for (boolean old : new boolean[]{false,true}) {
            var cfg=gson.fromJson("{\"animate\":"+old+"}",HotbarCyclerConfig.class);
            cfg.migrateMotion();
            assert cfg.slideHotbar==old;
            for (HudPart p:HudPart.values()) assert cfg.slides(p)==old;
            assert !gson.toJson(cfg).contains("\"animate\"");
        }
        for(int mask=0;mask<16;mask++){
            var c=new HotbarCyclerConfig();
            c.slideHotbar=(mask&8)!=0;
            c.slideColumn=(mask&1)!=0;
            c.slideRow=(mask&2)!=0;
            c.slideInventory=(mask&4)!=0;
            var copy=c.copy();
            assert copy.slideHotbar==((mask&8)!=0);
            for (HudPart p:HudPart.values()) assert copy.slides(p)==((mask&(1<<p.ordinal()))!=0);
        }
        Slide s=new Slide();
        for (int duration : new int[]{75,180,500}) {
            for (int turns : new int[]{-2,-1,1,2}) for(int page=0;page<4;page++) {
                int target=Math.floorMod(page+turns,4);
                s.start(-1,1<<5,turns,1000);
                assert s.incoming(5,1000,duration)==0;
                assert s.incoming(0,1000,duration)==20*Integer.signum(turns);
                assert s.incoming(8,1000+duration,duration)==0;
                assert s.incoming(3,1000+duration/2,duration)==10*Integer.signum(turns);
                for(boolean horizontal:new boolean[]{false,true}){
                    int prev=Slide.offset(page,horizontal,5);
                    for(int t=0;t<=duration;t++){
                        int cur=Slide.offset(s.page(target,1000+t,duration),horizontal,5);
                        int change=Math.floorMod(cur-prev+10,20)-10;
                        assert Math.abs(change)<=1;
                        assert change*turns*(horizontal?1:-1)>=0;
                        prev=cur;
                    }
                    assert prev==Slide.offset(target,horizontal,5);
                }
                float mid=s.page(target,1040,duration);
                s.start(2,0,-1,1040);
                assert s.page(target,1040,duration)==mid;
                assert s.incoming(2,1040,duration)==-20;
                assert s.incoming(1,1040,duration)!=0;
                s.reset();
                assert s.page(target,1040,duration)==target;
                for(int i=-1;i<=9;i++) assert s.incoming(i,1040,duration)==0;
            }
        }
        System.out.println("Slide direction, wrap, locks, independent clocks and reset passed");
    }
}
