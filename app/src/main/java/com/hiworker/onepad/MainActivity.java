package com.hiworker.onepad;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.speech.RecognitionListener;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.speech.tts.TextToSpeech;
import android.view.View;
import android.view.WindowManager;
import android.webkit.JavascriptInterface;
import android.webkit.PermissionRequest;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import java.util.ArrayList;
import java.util.Locale;

public class MainActivity extends Activity {

    private WebView          webView;
    private TextToSpeech     tts;
    private SpeechRecognizer recognizer;
    private boolean          ttsReady = false;
    private final Handler    uiHandler = new Handler(Looper.getMainLooper());

    // ── 생명주기 ─────────────────────────────────────────────────────
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // 키오스크 모드: 화면 켜짐 유지
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        hideSystemUI();

        // 마이크 권한 요청 (앱 최초 실행 시 한 번만)
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO)
                != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, 100);
        }

        // ── WebView 설정 ─────────────────────────────────────────────
        webView = new WebView(this);
        WebSettings ws = webView.getSettings();
        ws.setJavaScriptEnabled(true);
        ws.setDomStorageEnabled(true);
        ws.setMediaPlaybackRequiresUserGesture(false);
        ws.setAllowFileAccessFromFileURLs(true);
        ws.setAllowUniversalAccessFromFileURLs(true);
        ws.setCacheMode(WebSettings.LOAD_DEFAULT);

        // WebView 내 권한 요청 자동 허용
        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onPermissionRequest(PermissionRequest request) {
                request.grant(request.getResources());
            }
        });
        webView.setWebViewClient(new WebViewClient());

        // JavaScript 브릿지 등록
        webView.addJavascriptInterface(new AndroidBridge(), "Android");

        // HTML 로드 (assets/index.html)
        webView.loadUrl("file:///android_asset/index.html");
        setContentView(webView);

        // ── TTS 초기화 ───────────────────────────────────────────────
        tts = new TextToSpeech(this, status -> {
            ttsReady = (status == TextToSpeech.SUCCESS);
        });

        // ── STT 초기화 ───────────────────────────────────────────────
        if (SpeechRecognizer.isRecognitionAvailable(this)) {
            recognizer = SpeechRecognizer.createSpeechRecognizer(this);
        }
    }

    @Override
    protected void onDestroy() {
        if (tts != null)        tts.shutdown();
        if (recognizer != null) recognizer.destroy();
        super.onDestroy();
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) hideSystemUI();
    }

    @Override
    public void onBackPressed() {
        // 홈 화면에서 뒤로가기 차단 (키오스크 모드)
        // HTML 내 로직으로 뒤로가기 처리
    }

    @Override
    public void onRequestPermissionsResult(int code, String[] perms, int[] results) {
        // 마이크 권한 허용 후 STT 재초기화
        if (code == 100 && results.length > 0
                && results[0] == PackageManager.PERMISSION_GRANTED) {
            if (recognizer == null) {
                recognizer = SpeechRecognizer.createSpeechRecognizer(this);
            }
        }
    }

    // ── 시스템 UI 숨기기 ──────────────────────────────────────────────
    private void hideSystemUI() {
        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_FULLSCREEN |
                View.SYSTEM_UI_FLAG_HIDE_NAVIGATION |
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY |
                View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN |
                View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
        );
    }

    // ═══════════════════════════════════════════════════════════════
    //  JavaScript ↔ Android 브릿지
    //  HTML에서 window.Android.xxx() 로 호출
    // ═══════════════════════════════════════════════════════════════
    class AndroidBridge {

        /**
         * STT 시작
         * @param langBcp  BCP-47 언어 태그 (예: "ko-KR", "th-TH")
         */
        @JavascriptInterface
        public void startSTT(final String langBcp) {
            uiHandler.post(() -> {
                if (recognizer == null) {
                    if (SpeechRecognizer.isRecognitionAvailable(MainActivity.this)) {
                        recognizer = SpeechRecognizer.createSpeechRecognizer(MainActivity.this);
                    } else {
                        callJs("window.onSTTError('not_available')");
                        return;
                    }
                }

                recognizer.setRecognitionListener(new RecognitionListener() {
                    @Override
                    public void onResults(Bundle results) {
                        ArrayList<String> matches =
                                results.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
                        if (matches != null && !matches.isEmpty()) {
                            String text    = matches.get(0);
                            String escaped = escapeJs(text);
                            callJs("window.onSTTResult('" + escaped + "')");
                        } else {
                            callJs("window.onSTTError('no_match')");
                        }
                    }

                    @Override
                    public void onError(int error) {
                        callJs("window.onSTTError('" + error + "')");
                    }

                    // 필수 오버라이드 (사용 안 함)
                    @Override public void onReadyForSpeech(Bundle p) {}
                    @Override public void onBeginningOfSpeech() {}
                    @Override public void onRmsChanged(float r) {}
                    @Override public void onBufferReceived(byte[] b) {}
                    @Override public void onEndOfSpeech() {}
                    @Override public void onPartialResults(Bundle p) {}
                    @Override public void onEvent(int t, Bundle b) {}
                });

                Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
                intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE,            langBcp);
                intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, langBcp);
                intent.putExtra(RecognizerIntent.EXTRA_ONLY_RETURN_LANGUAGE_PREFERENCE, false);
                intent.putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1);
                // 침묵 감지 후 자동 종료 (1.5초)
                intent.putExtra(
                    RecognizerIntent.EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS, 1500L);
                recognizer.startListening(intent);
            });
        }

        /** STT 수동 중지 */
        @JavascriptInterface
        public void stopSTT() {
            uiHandler.post(() -> {
                if (recognizer != null) recognizer.stopListening();
            });
        }

        /**
         * TTS 재생
         * @param text     읽을 텍스트
         * @param langBcp  BCP-47 언어 태그 (예: "ko-KR", "en-US")
         */
        @JavascriptInterface
        public void speakTTS(final String text, final String langBcp) {
            uiHandler.post(() -> {
                if (!ttsReady) return;
                tts.setLanguage(Locale.forLanguageTag(langBcp));
                tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, null);
            });
        }

        /** TTS 중지 */
        @JavascriptInterface
        public void stopTTS() {
            uiHandler.post(() -> {
                if (tts != null) tts.stop();
            });
        }

        // JavaScript 실행 헬퍼
        private void callJs(final String js) {
            uiHandler.post(() -> webView.evaluateJavascript(js, null));
        }

        // JS 문자열 이스케이프
        private String escapeJs(String s) {
            return s.replace("\\", "\\\\")
                    .replace("'",  "\\'")
                    .replace("\n", "\\n")
                    .replace("\r", "")
                    .replace("\"", "\\\"");
        }
    }
}
