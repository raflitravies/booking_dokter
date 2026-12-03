package com.example.medicare.ui;

import android.content.Context;
import android.widget.ImageView;

import com.example.medicare.R;
import com.example.medicare.utils.Ui;

public final class DoctorAvatar {
    private DoctorAvatar() {}

    public static int res(String gender) {
        return "P".equals(gender) ? R.drawable.doc_female : R.drawable.doc_male;
    }

    public static ImageView view(Context c, String gender, int sizeDp) {
        ImageView iv = new ImageView(c);
        iv.setImageResource(res(gender));
        iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
        iv.setLayoutParams(Ui.lp(c, sizeDp, sizeDp, 0, 0, 0, 0));
        return iv;
    }

    public static void apply(ImageView iv, String gender) {
        iv.setImageResource(res(gender));
    }
}