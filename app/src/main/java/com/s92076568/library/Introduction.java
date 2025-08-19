package com.s92076568.library;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.VideoView;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class Introduction extends AppCompatActivity {

    private VideoView videoView;
    private Button btnSkip;
    private ProgressBar progressLoading;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_introduction);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        initializeViews();
        setupVideo();
        setupSkipButton();
    }

    private void initializeViews() {
        videoView = findViewById(R.id.video_introduction);
        btnSkip = findViewById(R.id.btn_skip);
        progressLoading = findViewById(R.id.progress_loading);
    }

    private void setupVideo() {
        // Set video URI from raw resources
        Uri videoUri = Uri.parse("android.resource://" + getPackageName() + "/" + R.raw.introduction);
        videoView.setVideoURI(videoUri);

        // Set up video listeners
        videoView.setOnPreparedListener(mediaPlayer -> {
            // Hide loading indicator
            progressLoading.setVisibility(View.GONE);

            // Start video automatically
            videoView.start();

            // Optional: Set video to loop
            mediaPlayer.setLooping(false);

            // Optional: Adjust video scaling
            mediaPlayer.setVideoScalingMode(android.media.MediaPlayer.VIDEO_SCALING_MODE_SCALE_TO_FIT_WITH_CROPPING);
        });

        videoView.setOnCompletionListener(mediaPlayer -> {
            // Video finished playing - navigate to sign in activity
            navigateToSignIn();
        });

        videoView.setOnErrorListener((mediaPlayer, what, extra) -> {
            // Handle video error - skip to sign in activity
            progressLoading.setVisibility(View.GONE);
            navigateToSignIn();
            return true;
        });
    }

    private void setupSkipButton() {
        btnSkip.setOnClickListener(v -> {
            // Stop video and navigate to main activity
            if (videoView.isPlaying()) {
                videoView.stopPlayback();
            }
            navigateToSignIn();
        });
    }

    private void navigateToSignIn() {
        // Navigate to SignIn activity
        Intent intent = new Intent(Introduction.this, SignIn.class);
        startActivity(intent);
        finish(); // Close introduction activity
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (videoView != null && videoView.isPlaying()) {
            videoView.pause();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (videoView != null) {
            videoView.resume();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (videoView != null) {
            videoView.stopPlayback();
        }
    }
}
