package com.kevin.widgetstack;

import android.app.Activity;
import android.app.AlertDialog;
import android.graphics.Color;
import android.text.Editable;
import android.text.InputFilter;
import android.text.InputType;
import android.text.TextWatcher;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;
import java.util.function.IntConsumer;

final class NavigationColorPicker {
    private final EditText[] fields=new EditText[3];
    private final SeekBar[] sliders=new SeekBar[3];
    private final TextView swatch;

    static void show(Activity activity,int color,IntConsumer apply){
        new NavigationColorPicker(activity,color,apply);
    }

    private NavigationColorPicker(Activity activity,int color,IntConsumer apply){
        ScrollView scroll=new ScrollView(activity);
        LinearLayout content=new LinearLayout(activity);
        content.setOrientation(LinearLayout.VERTICAL);
        int padding=Ui.dp(activity,20);
        content.setPadding(padding,padding,padding,padding);
        scroll.addView(content);
        swatch=new TextView(activity);
        swatch.setGravity(android.view.Gravity.CENTER);
        content.addView(swatch,new LinearLayout.LayoutParams(-1,Ui.dp(activity,56)));
        String[] channels={"Red","Green","Blue"};
        int[] values={Color.red(color),Color.green(color),Color.blue(color)};
        for(int i=0;i<channels.length;i++)addChannel(activity,content,i,channels[i],values[i]);
        AlertDialog dialog=new AlertDialog.Builder(activity).setTitle("Navigation colour")
            .setView(scroll).setNegativeButton("Cancel",null).setPositiveButton("Use colour",null).show();
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v->{
            Integer chosen=readColor();
            if(chosen==null)return;
            apply.accept(chosen);
            dialog.dismiss();
        });
        refresh();
    }

    private void addChannel(Activity activity,LinearLayout content,int channel,String name,int value){
        LinearLayout row=Ui.row(activity,content);
        TextView label=new TextView(activity);
        label.setText(name);
        row.addView(label,new LinearLayout.LayoutParams(Ui.dp(activity,48),-2));
        SeekBar slider=new SeekBar(activity);
        sliders[channel]=slider;
        slider.setMax(255);
        slider.setProgress(value);
        slider.setContentDescription(name+" intensity");
        row.addView(slider,new LinearLayout.LayoutParams(0,Ui.dp(activity,48),1));
        EditText field=new EditText(activity);
        fields[channel]=field;
        field.setSingleLine();
        field.setSelectAllOnFocus(true);
        field.setInputType(InputType.TYPE_CLASS_NUMBER);
        field.setFilters(new InputFilter[]{new InputFilter.LengthFilter(3)});
        field.setContentDescription(name+" value, 0 to 255");
        field.setText(Integer.toString(value));
        row.addView(field,new LinearLayout.LayoutParams(Ui.dp(activity,66),-2));
        slider.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
            public void onProgressChanged(SeekBar bar,int progress,boolean user){
                if(user)field.setText(Integer.toString(progress));
            }
            public void onStartTrackingTouch(SeekBar bar){}
            public void onStopTrackingTouch(SeekBar bar){}
        });
        field.addTextChangedListener(new TextWatcher(){
            public void beforeTextChanged(CharSequence s,int start,int count,int after){}
            public void onTextChanged(CharSequence s,int start,int before,int count){refresh();}
            public void afterTextChanged(Editable s){}
        });
    }

    private void refresh(){
        Integer color=readColor();
        if(color==null)return;
        swatch.setBackgroundColor(color);
        swatch.setTextColor(Color.luminance(color)>.24f?Color.BLACK:Color.WHITE);
        swatch.setText(String.format(java.util.Locale.ROOT,"#%06X",color&0xffffff));
    }

    private Integer readColor(){
        int[] values=new int[3];
        for(int i=0;i<fields.length;i++){
            EditText field=fields[i];
            try{
                int value=Integer.parseInt(field.getText().toString());
                if(value<0||value>255)throw new NumberFormatException();
                field.setError(null);
                sliders[i].setProgress(value);
                values[i]=value;
            }catch(NumberFormatException e){
                field.setError("Enter 0 to 255");
                return null;
            }
        }
        return Color.rgb(values[0],values[1],values[2]);
    }
}
