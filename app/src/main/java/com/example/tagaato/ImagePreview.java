package com.example.tagaato;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager2.widget.ViewPager2;

import java.util.ArrayList;

public class ImagePreview extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_imagepreview);

        ViewPager2 viewPager = findViewById(R.id.viewPager);

        ArrayList<String> imageUrls = getIntent().getStringArrayListExtra("imageUrls");
        int startPosition = getIntent().getIntExtra("position", 0);

        ImagePreviewAdapter adapter = new ImagePreviewAdapter(this, imageUrls);
        viewPager.setAdapter(adapter);
        viewPager.setCurrentItem(startPosition, false);
    }
}
