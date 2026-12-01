package com.kevin.widgetstack;

import android.content.res.ColorStateList;
import android.graphics.BlendMode;
import android.graphics.Color;
import android.widget.RemoteViews;

/** Uses launcher-inflated drawables so all finishes work in RemoteViews. */
final class NavigationFinish {
    static void background(RemoteViews views,int id,StackState state){
        int drawable=switch(state.navFinish){
            case StackState.GLASS_FINISH -> R.drawable.rail_gloss;
            case StackState.FROSTED_FINISH -> R.drawable.rail_frost;
            default -> R.drawable.rail_background;
        };
        views.setInt(id,"setBackgroundResource",drawable);
        boolean classic=state.navFinish==StackState.DEFAULT_FINISH;
        boolean glass=state.navFinish>=StackState.GLASS_FINISH;
        views.setBlendMode(id,"setBackgroundTintBlendMode",glass?BlendMode.MODULATE:BlendMode.SRC_IN);
        views.setColorStateList(id,"setBackgroundTintList",classic?null:ColorStateList.valueOf(tint(state)));
    }

    private static int tint(StackState state){
        int color=state.navColor;
        if(state.navFinish<StackState.GLASS_FINISH)return color;
        // Mix in white to keep specular detail visible with very dark colours.
        return Color.rgb((Color.red(color)*3+255)/4,(Color.green(color)*3+255)/4,(Color.blue(color)*3+255)/4);
    }

    static void glyph(RemoteViews views,int id,StackState state){
        int color=tint(state);
        views.setTextColor(id,state.navFinish==StackState.DEFAULT_FINISH?0xff102c23:
            Color.luminance(color)>.24f?0xff10201b:Color.WHITE);
    }
}
