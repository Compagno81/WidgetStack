package com.kevin.widgetstack;

import android.app.Application;
import android.content.Context;
import android.graphics.Color;
import android.os.Parcel;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.RemoteViews;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk={31,35},application=Application.class)
public class NavigationFinishTest {
    @Test public void glassTintAndClassicResetSurviveParcelAndReapply(){
        Context context=RuntimeEnvironment.getApplication();
        StackState stack=new StackState(-2);
        stack.pairedBars=true;
        stack.autoContract=true;
        stack.hiddenOpacity=15;
        stack.navColor=Color.BLUE;
        stack.navFinish=StackState.GLASS_FINISH;
        stack=StackStore.copy(stack);
        assertEquals(StackState.GLASS_FINISH,stack.navFinish);
        assertEquals(Color.BLUE,stack.navColor);
        View root=roundTrip(StackRenderer.shell(context,stack,0,true)).apply(context,new FrameLayout(context));
        View next=root.findViewById(R.id.next);
        assertEquals(.15f,next.getAlpha(),.001f);
        assertNotNull(next.getBackgroundTintList());
        assertTrue(next.hasOnClickListeners());
        stack.navFinish=StackState.DEFAULT_FINISH;
        roundTrip(StackRenderer.shell(context,stack,0,true)).reapply(context,root);
        assertNull(next.getBackgroundTintList());
    }

    private static RemoteViews roundTrip(RemoteViews views){
        Parcel parcel=Parcel.obtain();
        try{
            views.writeToParcel(parcel,0);
            parcel.setDataPosition(0);
            return RemoteViews.CREATOR.createFromParcel(parcel);
        }finally{parcel.recycle();}
    }
}
