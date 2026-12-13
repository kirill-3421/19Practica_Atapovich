package com.example.pz19_1_atapovich;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;

import androidx.fragment.app.Fragment;

public class AnimImageFragment extends Fragment {

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_anim_image, container, false);
        Init(view);
        return view;
    }

    private void Init(View view) {
        ImageView image = view.findViewById(R.id.imageForLoaded);
        Animation animation = AnimationUtils.loadAnimation(getContext(), R.anim.logo_rotate_animation);
        image.startAnimation(animation);
    }
}