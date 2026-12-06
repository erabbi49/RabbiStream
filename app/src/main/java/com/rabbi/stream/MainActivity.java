package com.rabbi.stream;

import android.app.*;
import android.os.*;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.*;
import android.view.inputmethod.InputMethodManager;
import android.content.*;
import android.net.Uri;
import android.webkit.*;
import android.widget.*;
import android.graphics.drawable.GradientDrawable;
import java.io.ByteArrayInputStream;
import java.util.Locale;

public class MainActivity extends Activity {
  private static final String HOME = "https://www.freepornvideos.xxx/";
  private static final String BASE = "https://www.freepornvideos.xxx";
  private static final int BG = 0xff08090d, PANEL = 0xff14161d, MUTED = 0xff9ca3af, WHITE = 0xfff5f6fa, ACCENT = 0xffe50935;
  private LinearLayout root, header, nav, webHolder;
  private EditText search;
  private TextView pageTitle, muteButton;
  private WebView web;
  private boolean blocking = true, mutedAutoplay = true;
  private final String[] blockedHosts = {
    "doubleclick.net","googlesyndication.com","googleadservices.com","adservice.google.com",
    "taboola.com","outbrain.com","popads.net","exoclick.com","trafficjunky.net",
    "adsterra.com","propellerads.com","onclickads.net"
  };

  private int dp(int n){ return (int)(n * getResources().getDisplayMetrics().density); }
  private GradientDrawable bg(int color,int radius){ GradientDrawable d=new GradientDrawable(); d.setColor(color); d.setCornerRadius(dp(radius)); return d; }

  @Override public void onCreate(Bundle state){
    super.onCreate(state);
    getWindow().setStatusBarColor(BG);
    getWindow().setNavigationBarColor(BG);
    getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR & 0);
    buildUi();
    configureWeb();
    web.loadUrl(HOME);
  }

  private TextView text(String value,int size,int color,boolean bold){
    TextView t=new TextView(this); t.setText(value); t.setTextSize(size); t.setTextColor(color);
    if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);
    t.setGravity(Gravity.CENTER_VERTICAL); return t;
  }
  private TextView action(String value,Runnable run){
    TextView t=text(value,12,WHITE,true); t.setGravity(Gravity.CENTER); t.setPadding(dp(11),dp(9),dp(11),dp(9));
    t.setBackground(bg(PANEL,18)); t.setOnClickListener(v->run.run()); return t;
  }

  private void buildUi(){
    root=new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL); root.setBackgroundColor(BG); setContentView(root);
    header=new LinearLayout(this); header.setGravity(Gravity.CENTER_VERTICAL); header.setPadding(dp(14),dp(10),dp(14),dp(8));
    TextView logo=text("VELORA",19,WHITE,true); logo.setLetterSpacing(.12f);
    header.addView(logo,new LinearLayout.LayoutParams(-2,dp(42)));
    TextView dot=text("  •",14,ACCENT,true); header.addView(dot);
    root.addView(header);

    LinearLayout searchRow=new LinearLayout(this); searchRow.setGravity(Gravity.CENTER_VERTICAL); searchRow.setPadding(dp(12),dp(2),dp(12),dp(10));
    search=new EditText(this); search.setSingleLine(true); search.setTextColor(WHITE); search.setHintTextColor(MUTED);
    search.setHint("Search videos, models, channels, tags"); search.setTextSize(13); search.setPadding(dp(14),0,dp(10),0);
    search.setBackground(bg(PANEL,14)); searchRow.addView(search,new LinearLayout.LayoutParams(0,dp(44),1));
    TextView go=action("SEARCH",()->submitSearch()); LinearLayout.LayoutParams gp=new LinearLayout.LayoutParams(-2,dp(42)); gp.leftMargin=dp(8); searchRow.addView(go,gp);
    root.addView(searchRow);
    search.setOnEditorActionListener((v,a,e)->{submitSearch();return true;});

    HorizontalScrollView scroll=new HorizontalScrollView(this); scroll.setHorizontalScrollBarEnabled(false);
    nav=new LinearLayout(this); nav.setGravity(Gravity.CENTER_VERTICAL); nav.setPadding(dp(12),0,dp(12),dp(10));
    addNav("Home",HOME); addNav("Latest","/latest-updates/"); addNav("Top Rated","/top-rated/");
    addNav("Most Viewed","/most-popular/"); addNav("Categories","/categories/");
    addNav("Models","/models/"); addNav("Channels","/sites/");
    scroll.addView(nav); root.addView(scroll);

    pageTitle=text("BROWSE",10,MUTED,true); pageTitle.setPadding(dp(16),dp(1),dp(16),dp(6)); root.addView(pageTitle);
    webHolder=new LinearLayout(this); webHolder.setOrientation(1); root.addView(webHolder,new LinearLayout.LayoutParams(-1,0,1));
    LinearLayout footer=new LinearLayout(this); footer.setGravity(Gravity.CENTER_VERTICAL); footer.setPadding(dp(12),dp(7),dp(12),dp(7)); footer.setBackgroundColor(0xff101219);
    TextView back=action("‹",()->{if(web.canGoBack())web.goBack();}); footer.addView(back);
    TextView forward=action("›",()->{if(web.canGoForward())web.goForward();}); LinearLayout.LayoutParams fp=new LinearLayout.LayoutParams(-2,dp(34)); fp.leftMargin=dp(6); footer.addView(forward,fp);
    TextView home=action("⌂",()->web.loadUrl(HOME)); LinearLayout.LayoutParams hp=new LinearLayout.LayoutParams(-2,dp(34)); hp.leftMargin=dp(6); footer.addView(home,hp);
    Space spacer=new Space(this); footer.addView(spacer,new LinearLayout.LayoutParams(0,1,1));
    muteButton=action("MUTE: ON",()->{mutedAutoplay=!mutedAutoplay;muteButton.setText(mutedAutoplay?"MUTE: ON":"MUTE: OFF"); injectVideoPolicy();});
    footer.addView(muteButton);
    TextView block=action("BLOCK: ON",()->{blocking=!blocking;((TextView)findViewById(0x56454c)).setText(blocking?"BLOCK: ON":"BLOCK: OFF");web.reload();});
    block.setId(0x56454c); LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(-2,dp(34)); bp.leftMargin=dp(6); footer.addView(block);
    root.addView(footer);
  }

  private void addNav(String label,String path){
    TextView t=action(label,()->{String url=path.startsWith("http")?path:BASE+path; web.loadUrl(url);});
    LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-2,dp(34)); p.rightMargin=dp(7); nav.addView(t,p);
  }

  private void configureWeb(){
    web=new WebView(this); web.setBackgroundColor(BG);
    WebSettings s=web.getSettings(); s.setJavaScriptEnabled(true); s.setDomStorageEnabled(true);
    s.setMediaPlaybackRequiresUserGesture(false); s.setSupportMultipleWindows(false);
    s.setAllowFileAccess(false); s.setAllowContentAccess(false);
    s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
    s.setLoadsImagesAutomatically(true); s.setJavaScriptCanOpenWindowsAutomatically(false);
    s.setUserAgentString(s.getUserAgentString().replace("; wv",""));
    web.setWebChromeClient(new WebChromeClient());
    web.setDownloadListener((url,ua,disposition,mime,length)->{
      try{
        DownloadManager.Request req=new DownloadManager.Request(Uri.parse(url));
        req.setTitle("Velora download"); req.setDescription("Downloading media");
        req.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
        String name=URLUtil.guessFileName(url,disposition,mime);
        req.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS,name);
        ((DownloadManager)getSystemService(DOWNLOAD_SERVICE)).enqueue(req);
        Toast.makeText(this,"Download started",Toast.LENGTH_SHORT).show();
      }catch(Exception ex){Toast.makeText(this,"This source does not expose a downloadable file.",Toast.LENGTH_LONG).show();}
    });
    web.setWebViewClient(new WebViewClient(){
      @Override public boolean shouldOverrideUrlLoading(WebView view,WebResourceRequest request){
        Uri u=request.getUrl(); String scheme=u.getScheme();
        if("http".equalsIgnoreCase(scheme)||"https".equalsIgnoreCase(scheme))return false;
        return true;
      }
      @Override public WebResourceResponse shouldInterceptRequest(WebView view,WebResourceRequest request){
        if(blocking){String host=request.getUrl().getHost(); if(host!=null)for(String d:blockedHosts)
          if(host.equals(d)||host.toLowerCase(Locale.US).endsWith("."+d))
            return new WebResourceResponse("text/plain","utf-8",new ByteArrayInputStream(new byte[0]));}
        return super.shouldInterceptRequest(view,request);
      }
      @Override public void onPageStarted(WebView view,String url,android.graphics.Bitmap icon){
        pageTitle.setText("LOADING");
      }
      @Override public void onPageFinished(WebView view,String url){
        pageTitle.setText(titleFor(url));
        injectVideoPolicy();
        // Keep the original site DOM and links intact; this only improves sizing and video defaults.
        view.evaluateJavascript("(function(){var s=document.createElement('style');s.textContent='html,body{max-width:100%!important}img,video,iframe{max-width:100%!important}';document.head.appendChild(s);})();",null);
      }
    });
    webHolder.addView(web,new LinearLayout.LayoutParams(-1,-1));
  }

  private String titleFor(String url){
    if(url==null)return "BROWSE";
    if(url.contains("/categories"))return "CATEGORIES";
    if(url.contains("/models"))return "MODELS";
    if(url.contains("/sites"))return "CHANNELS";
    if(url.contains("/latest-updates"))return "LATEST VIDEOS";
    if(url.contains("/top-rated"))return "TOP RATED";
    if(url.contains("/most-popular"))return "MOST VIEWED";
    if(url.contains("/video/"))return "NOW PLAYING";
    return "BROWSE";
  }

  private void submitSearch(){
    String query=search.getText().toString().trim(); if(query.isEmpty())return;
    String js="(function(){var q="+org.json.JSONObject.quote(query)+";var i=document.querySelector('input[type=search],input[name=q],input[name=s],input[placeholder*=Search i]');if(i){i.value=q;i.dispatchEvent(new Event('input',{bubbles:true}));var f=i.form;if(f){f.submit();return 'submitted'}var b=document.querySelector('button[type=submit],input[type=submit]');if(b){b.click();return 'clicked'}}return 'notfound'})()";
    web.evaluateJavascript(js,result->{
      if(result==null||result.contains("notfound")) {
        Toast.makeText(this,"Use the website search field if its search form is not available on this page.",Toast.LENGTH_LONG).show();
      }
    });
    ((InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(search.getWindowToken(),0);
  }

  private void injectVideoPolicy(){
    if(web==null)return;
    String js="(function(){try{var muted="+(mutedAutoplay?"true":"false")+";function tune(v){if(!v)return;v.playsInline=true;v.muted=muted;if(muted)v.setAttribute('muted','');else v.removeAttribute('muted');if(v.dataset.veloraTuned)return;v.dataset.veloraTuned='1';v.autoplay=true;var play=function(){if(!muted||!v.isConnected)return;var r=v.getBoundingClientRect();if(r.bottom>0&&r.top<innerHeight){v.muted=true;var p=v.play();if(p&&p.catch)p.catch(function(){});}};if('IntersectionObserver'in window){new IntersectionObserver(function(es){es.forEach(function(e){if(e.isIntersecting)play();});},{threshold:.35}).observe(v);}else play();}document.querySelectorAll('video').forEach(tune);new MutationObserver(function(ms){ms.forEach(function(m){m.addedNodes.forEach(function(n){if(n.nodeType===1){if(n.tagName==='VIDEO')tune(n);n.querySelectorAll&&n.querySelectorAll('video').forEach(tune);}});});}).observe(document.documentElement,{childList:true,subtree:true});}catch(e){}})();";
    web.evaluateJavascript(js,null);
  }

  @Override public void onBackPressed(){if(web!=null&&web.canGoBack())web.goBack();else super.onBackPressed();}
  @Override protected void onPause(){if(web!=null)web.onPause();super.onPause();}
  @Override protected void onResume(){super.onResume();if(web!=null)web.onResume();}
  @Override protected void onDestroy(){if(web!=null){web.stopLoading();web.destroy();}super.onDestroy();}
}
