package com.hsvoices.app;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;

/** Answers GET_SAMPLE_TEXT with a pt-BR sample sentence. */
public class SampleTextActivity extends Activity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Intent result = new Intent();
        result.putExtra(TextToSpeech.Engine.EXTRA_SAMPLE_TEXT, HsConfig.SAMPLE_TEXT);
        setResult(TextToSpeech.LANG_COUNTRY_AVAILABLE, result);
        finish();
    }
}
