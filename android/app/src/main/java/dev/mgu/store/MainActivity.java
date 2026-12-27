package dev.mgu.store;

import android.Manifest;
import android.app.*;
import android.content.*;
import android.content.res.Configuration;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.net.*;
import android.os.*;
import android.provider.Settings;
import android.text.InputType;
import android.view.*;
import android.widget.*;
import org.json.*;
import java.io.*;
import java.util.concurrent.*;

public final class MainActivity extends Activity {
    int BG,CARD,INK,MUTED,BLUE,PALE,LINE,ON,AMBER;
    boolean dark; int selected; boolean updateBusy; TextView updateStatus;
    LinearLayout shell,body,nav;FrameLayout host;
    TextView status,log,verify,keyLabel,storeStatus;
    EditText address,port,pass,phoneLink;
    CheckBox renderer,uplink,legacy;
    Spinner route;
    ScrollView[] pages=new ScrollView[4];TextView[] navText=new TextView[4];FrameLayout[] navPills=new FrameLayout[4];NavIcon[] navIcons=new NavIcon[4];
    final Handler handler=new Handler(Looper.getMainLooper());
    final ExecutorService worker=Executors.newSingleThreadExecutor();
    PhoneApi.Access access;JSONObject state;boolean apiBusy;String phoneError="";
    String lastLog="";String initialTheme;byte[] pendingSavedLog;
    final Runnable refresh=new Runnable(){public void run(){status.setText(InstallService.status);if(updateStatus!=null)updateStatus.setText(AppUpdater.prefs(MainActivity.this).getString("status","Check GitHub releases for updates."));if(log!=null&&!lastLog.equals(InstallService.log())){lastLog=InstallService.log();log.setText(lastLog.isEmpty()?"No operations yet.":lastLog);}if(verify!=null){verify.setText(InstallService.pendingFingerprint.isEmpty()?"SSH host identities are verified before authentication.":InstallService.pendingHost+"\n"+InstallService.pendingFingerprint); }handler.postDelayed(this,1000);}};
    SharedPreferences prefs(){return getSharedPreferences("settings",0);}
    @Override public void onCreate(Bundle saved){
        initialTheme=prefs().getString("theme","System");dark=initialTheme.equals("Dark")||(initialTheme.equals("System")&&(getResources().getConfiguration().uiMode&Configuration.UI_MODE_NIGHT_MASK)==Configuration.UI_MODE_NIGHT_YES);
        setTheme(dark?R.style.Theme_RootCompanion_Dark:R.style.Theme_RootCompanion);super.onCreate(saved);
        BG=dark?0xFF11141C:0xFFFAF8FF;CARD=dark?0xFF1E2330:0xFFEFEDF5;INK=dark?0xFFEEF1FA:0xFF1D1C22;MUTED=dark?0xFFB1B9CA:0xFF5A5D6B;BLUE=dark?0xFFAFC3FF:0xFF30477F;PALE=dark?0xFF28385B:0xFFDFE5F6;LINE=dark?0xFF3C4558:0xFFD6D5DF;ON=dark?0xFF10254B:Color.WHITE;AMBER=dark?0xFFFFD68C:0xFF8B5700;
        if(!((getApplicationInfo().flags&android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE)!=0&&getIntent().getBooleanExtra("preview",false)))getWindow().addFlags(WindowManager.LayoutParams.FLAG_SECURE);
        getWindow().setStatusBarColor(BG);getWindow().setNavigationBarColor(CARD);getWindow().getDecorView().setSystemUiVisibility(dark?0:View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR|View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
        if(Build.VERSION.SDK_INT>=30)getWindow().setDecorFitsSystemWindows(false);
        shell=new LinearLayout(this);shell.setOrientation(LinearLayout.VERTICAL);shell.setBackgroundColor(BG);setContentView(shell);
        shell.setOnApplyWindowInsetsListener((v,insets)->{if(Build.VERSION.SDK_INT>=30){Insets b=insets.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout());shell.setPadding(b.left,b.top,b.right,b.bottom);}else shell.setPadding(insets.getSystemWindowInsetLeft(),insets.getSystemWindowInsetTop(),insets.getSystemWindowInsetRight(),insets.getSystemWindowInsetBottom());return insets;});
        LinearLayout header=new LinearLayout(this);header.setGravity(Gravity.CENTER_VERTICAL);header.setPadding(dp(16),dp(12),dp(16),dp(10));
        ImageView logo=new ImageView(this);logo.setImageResource(R.drawable.ic_mgu_store_next);header.addView(logo,new LinearLayout.LayoutParams(dp(46),dp(46)));
        TextView name=text("MGU Store Installer",21,INK);name.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));LinearLayout.LayoutParams title=new LinearLayout.LayoutParams(0,-2,1);title.leftMargin=dp(10);header.addView(name,title);shell.addView(header);
        status=text(InstallService.status,12,MUTED);status.setPadding(dp(14),dp(10),dp(14),dp(10));status.setBackground(shape(CARD,14));LinearLayout.LayoutParams sp=new LinearLayout.LayoutParams(-1,-2);sp.setMargins(dp(16),0,dp(16),dp(6));shell.addView(status,sp);
        host=new FrameLayout(this);shell.addView(host,new LinearLayout.LayoutParams(-1,0,1));
        for(int i=0;i<4;i++){pages[i]=new ScrollView(this);pages[i].setFillViewport(true);host.addView(pages[i],new FrameLayout.LayoutParams(-1,-1));}
        setup();store();monitor();settings();
        nav=new LinearLayout(this);nav.setBackgroundColor(CARD);nav.setPadding(dp(8),dp(8),dp(8),dp(8));String[] labels={"Setup","Store","Monitor","Settings"};
        for(int i=0;i<4;i++){final int n=i;LinearLayout item=new LinearLayout(this);item.setOrientation(LinearLayout.VERTICAL);item.setGravity(Gravity.CENTER);item.setMinimumHeight(dp(64));item.setContentDescription(labels[i]+" tab");item.setFocusable(true);item.setOnClickListener(v->select(n));
            FrameLayout pill=new FrameLayout(this);NavIcon icon=new NavIcon(this,i);icon.color=MUTED;pill.addView(icon,new FrameLayout.LayoutParams(dp(24),dp(24),Gravity.CENTER));item.addView(pill,new LinearLayout.LayoutParams(dp(64),dp(32)));navPills[i]=pill;navIcons[i]=icon;
            TextView t=text(labels[i],12,MUTED);t.setGravity(Gravity.CENTER);t.setPadding(0,dp(4),0,0);item.addView(t);navText[i]=t;nav.addView(item,new LinearLayout.LayoutParams(0,dp(64),1));}

        shell.addView(nav);select(getIntent().getBooleanExtra("show_app_updates",false)?3:saved==null?0:saved.getInt("tab",0));shell.requestApplyInsets();shell.setFocusableInTouchMode(true);shell.requestFocus();
        if(Build.VERSION.SDK_INT>=33&&checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)!=android.content.pm.PackageManager.PERMISSION_GRANTED)requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS},8);
    }
    int dp(float n){return Math.round(n*getResources().getDisplayMetrics().density);}
    GradientDrawable shape(int color,int radius){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));return d;}
    TextView text(String value,int size,int color){TextView t=new TextView(this);t.setText(value);t.setTextSize(size);t.setTextColor(color);t.setLineSpacing(dp(2),1);return t;}
    LinearLayout page(int n,String title,String sub){LinearLayout p=new LinearLayout(this);p.setOrientation(LinearLayout.VERTICAL);p.setPadding(dp(16),dp(14),dp(16),dp(24));pages[n].addView(p);TextView t=text(title,25,INK);t.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));p.addView(t);TextView s=text(sub,14,MUTED);s.setPadding(0,dp(6),0,dp(18));p.addView(s);return p;}
    void card(LinearLayout parent,String title){body=new LinearLayout(this);body.setOrientation(LinearLayout.VERTICAL);body.setPadding(dp(16),dp(16),dp(16),dp(12));body.setBackground(shape(CARD,22));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.bottomMargin=dp(14);parent.addView(body,lp);TextView t=text(title,18,INK);t.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));t.setPadding(0,0,0,dp(8));body.addView(t);}
    TextView label(String s){TextView t=text(s,14,MUTED);t.setPadding(0,0,0,dp(10));body.addView(t);return t;}
    EditText input(String hint,String value,boolean secret){EditText e=new EditText(this);e.setSingleLine(true);e.setTextSize(15);e.setTextColor(INK);e.setHintTextColor(MUTED);e.setHint(hint);e.setText(value);e.setPadding(dp(14),dp(12),dp(14),dp(12));GradientDrawable bg=shape(BG,13);bg.setStroke(dp(1),LINE);e.setBackground(bg);e.setImportantForAutofill(View.IMPORTANT_FOR_AUTOFILL_NO);if(secret)e.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_PASSWORD);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.bottomMargin=dp(10);body.addView(e,lp);return e;}
    void button(String s,boolean primary,Runnable action){Button b=new Button(this);b.setText(s);b.setAllCaps(false);b.setTextSize(14);b.setTextColor(primary?ON:BLUE);GradientDrawable bg=shape(primary?BLUE:Color.TRANSPARENT,24);if(!primary)bg.setStroke(dp(1),BLUE);b.setBackground(bg);b.setMinHeight(dp(48));b.setPadding(dp(14),dp(10),dp(14),dp(10));b.setStateListAnimator(null);b.setOnClickListener(v->action.run());LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.setMargins(0,dp(4),0,dp(6));body.addView(b,lp);}
    CheckBox check(String name,boolean checked){CheckBox c=new CheckBox(this);c.setText(name);c.setTextColor(INK);c.setChecked(checked);body.addView(c);return c;}
    Spinner spinner(String[] options,int selected){Spinner s=new Spinner(this);s.setAdapter(new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,options));s.setSelection(selected);s.setMinimumHeight(dp(48));body.addView(s);return s;}
    void select(int n){selected=n;for(int i=0;i<4;i++){pages[i].setVisibility(i==n?View.VISIBLE:View.GONE);if(navText[i]!=null){navText[i].setTextColor(i==n?BLUE:MUTED);navPills[i].setBackground(shape(i==n?PALE:Color.TRANSPARENT,22));navIcons[i].color=i==n?BLUE:MUTED;navIcons[i].invalidate();}}}
    void setup(){LinearLayout p=page(0,"Install the Store","iDrive 7 / 8 · root SSH required");
        card(p,"1   Connect your head unit");label("Join the car’s hotspot, or connect USB Ethernet with a working route to the head unit. Phone root is not required.");label("Head-unit SSH address");address=input("172.16.222.97",prefs().getString("host","172.16.222.97"),false);label("SSH port");port=input("SSH port",prefs().getString("port","22"),false);port.setInputType(InputType.TYPE_CLASS_NUMBER);label("Head-unit connection");route=spinner(new String[]{"Wi-Fi","Ethernet","Automatic"},prefs().getInt("route",0));button("Open connection settings",false,()->startActivity(new Intent(Settings.ACTION_WIFI_SETTINGS)));
        card(p,"2   SSH identity");keyLabel=label(new File(getFilesDir(),"root-key").isFile()?"Private key imported · stored only on this phone":"Import the root private key from your Root Companion backup.");button("Import SSH private key",false,()->{if(!InstallService.busy){Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.setType("*/*");i.addCategory(Intent.CATEGORY_OPENABLE);startActivityForResult(i,10);}else message("An operation is running.");});pass=input("Key passphrase, if encrypted","",true);legacy=check("Allow legacy RSA/SHA-1 for this operation",false);verify=label("SSH host identities are verified before authentication.");button("Read deploy status / check SSH",false,()->startOperation("status"));button("Verify pending host fingerprint",false,()->verifyHost());
        card(p,"3   Install the published release");renderer=check("Include mgu-render",true);uplink=check("Include internet uplink",true);label("Downloads the published catalog and packages over HTTPS, checks sizes and SHA-256, then runs the release’s deploy tool. Keep the phone connected and the car parked on stable power.");button("Install MGU Store",true,()->confirm("Install MGU Store?","This changes software and services on the head unit. Existing root SSH and valid vehicle coding are required. Keep both devices powered. Real-car validation of this Android port is pending.",()->startOperation("install")));
        card(p,"After installation");label("Open the Store on the car to install, update and remove apps. iDrive 8 may need a head-unit restart; upstream iDrive 8 support is not yet tested on a real car.");button("Restart head unit…",false,()->confirm("Restart head unit?","Use only while parked, after installation has finished. The connection will close while the unit restarts.",()->startOperation("restart")));}
    void saveConnection(){prefs().edit().putString("host",address.getText().toString().trim()).putString("port",port.getText().toString()).putInt("route",route.getSelectedItemPosition()).apply();}
    void startOperation(String action){if(InstallService.busy){message("An operation is already running.");return;}String h=address.getText().toString().trim();int n;try{n=Integer.parseInt(port.getText().toString());if(!PhoneApi.privateAddress(h)||n<1||n>65535)throw new Exception();}catch(Exception e){message("Enter a private IPv4 head-unit address and valid port.");return;}saveConnection();Intent i=new Intent(this,InstallService.class).putExtra("action",action).putExtra("host",h).putExtra("port",n).putExtra("pass",pass.getText().toString()).putExtra("route",route.getSelectedItem().toString()).putExtra("legacy",legacy.isChecked()).putExtra("renderer",renderer.isChecked()).putExtra("uplink",uplink.isChecked());startForegroundService(i);pass.setText("");select(2);}
    void verifyHost(){if(InstallService.pendingFingerprint.isEmpty()){message("Run the SSH check first.");return;}final String fp=InstallService.pendingFingerprint, h=InstallService.pendingHost;confirm("Verify SSH identity",h+"\n\n"+fp+"\n\nCompare this fingerprint with the head unit’s trusted SSH identity before saving. A changed fingerprint requires investigation.",()->{getSharedPreferences("pins",0).edit().putString(h,fp).apply();InstallService.pendingFingerprint="";InstallService.pendingHost="";message("Fingerprint saved. Run the operation again.");});}
    void monitor(){LinearLayout p=page(2,"Activity monitor","SSH output and installation progress.");card(p,"Session output");log=label("No operations yet.");log.setTypeface(Typeface.MONOSPACE);log.setTextSize(12);log.setTextIsSelectable(true);button("Export session log",false,()->{Intent i=new Intent(Intent.ACTION_CREATE_DOCUMENT).setType("text/plain").putExtra(Intent.EXTRA_TITLE,"mgu-store-session.txt").addCategory(Intent.CATEGORY_OPENABLE);startActivityForResult(i,11);});button("Clear completed session log",false,()->InstallService.clear());label("Logs may contain vehicle addresses and identifiers. Review before sharing. A lost phone connection can leave remote work running; read status before retrying.");}
    void store(){LinearLayout p=page(1,"Store companion","Connect to the repository’s supported Phone access API.");card(p,"Phone access");label("On the car: Store → Settings → Phone access → On. Join the car’s hotspot and paste the complete link from its QR code, including #t=. The link stays in memory only.");phoneLink=input("http://172.16.222.97:8470/#t=…","",true);button("Connect / refresh",true,()->connectPhone());button("Disconnect and forget token",false,()->{access=null;state=null;phoneLink.setText("");phoneError="";renderStore();});storeStatus=label("Disconnected");card(p,"Supported controls");label("View installed versions, component state and logs; add and remove sources and GitHub accounts. App installs, removals, updates and catalog checks are performed on the car’s Store screen.");button("Add GitHub source",false,()->sourceDialog());button("Add HTTPS catalog",false,()->catalogDialog());button("Add GitHub token",false,()->tokenDialog());button("Read updater log",false,()->phoneRequest("/api/logs?src=updater",null,r->{new AlertDialog.Builder(this).setTitle("Updater log").setMessage(r.optString("text")).setPositiveButton("Close",null).show();}));button("Download saved head-unit log",false,()->savedLogs());card(p,"Live components & sources");storeResults=body;label("Connect to load real head-unit data.");}
    LinearLayout storeResults;
    android.net.Network phoneNetwork()throws Exception{android.net.ConnectivityManager cm=(android.net.ConnectivityManager)getSystemService(CONNECTIVITY_SERVICE);for(Network n:cm.getAllNetworks()){NetworkCapabilities c=cm.getNetworkCapabilities(n);if(c!=null&&c.hasTransport(NetworkCapabilities.TRANSPORT_WIFI))return n;}throw new IOException("Join the car’s Wi-Fi hotspot first.");}
    void connectPhone(){try{access=new PhoneApi.Access(phoneLink.getText().toString());phoneRequest("/api/state",null,r->{state=r;phoneError="";renderStore();});}catch(Exception e){message(e.getMessage());}}
    interface Reply{void accept(JSONObject reply)throws Exception;}
    void phoneRequest(String path,JSONObject request,Reply reply){if(access==null){message("Connect Phone access first.");return;}if(apiBusy){message("Wait for the current request.");return;}apiBusy=true;storeStatus.setText("Connecting…");final PhoneApi.Access target=access;worker.execute(()->{try{JSONObject r=PhoneApi.request(target,phoneNetwork(),path,request);handler.post(()->{apiBusy=false;if(access!=target)return;try{reply.accept(r);storeStatus.setText("Connected · refresh to update");}catch(Exception e){message(e.getMessage());}});}catch(Exception e){handler.post(()->{apiBusy=false;if(access!=target)return;phoneError=e.getMessage();storeStatus.setText("Disconnected · "+phoneError);});}});}
    JSONObject op(String name){JSONObject j=new JSONObject();try{j.put("op",name);}catch(Exception ignored){}return j;}
    void sendOp(JSONObject request){phoneRequest("/api/op",request,r->{message("Request accepted by updater.");phoneRequest("/api/state",null,s->{state=s;renderStore();});});}
    void renderStore(){storeResults.removeAllViews();LinearLayout previous=body;body=storeResults;if(state==null){label("No live data. Connect to the head unit.");storeStatus.setText("Disconnected");}else{storeStatus.setText("Connected · updater "+(state.optJSONObject("updater")==null?"?":state.optJSONObject("updater").optString("version","?"))+" · "+(state.optBoolean("online")?"Online":"Offline"));JSONArray components=state.optJSONArray("components");if(components!=null)for(int i=0;i<components.length();i++){JSONObject c=components.optJSONObject(i);if(c==null)continue;TextView t=label(c.optString("title",c.optString("id"))+"\n"+c.optString("installed","—")+" → "+c.optString("version","—")+" · "+c.optString("status")+(c.optBoolean("pendingReboot")?" · Restart pending":"")+(c.optString("error").isEmpty()?"":"\n"+c.optString("error")));t.setTextColor(INK);}JSONArray sources=state.optJSONArray("sources");if(sources!=null)for(int i=0;i<sources.length();i++){JSONObject s=sources.optJSONObject(i);if(s==null)continue;label("Source: "+s.optString("label",s.optString("id"))+" · "+s.optString("status"));if(!s.optBoolean("builtin")&&!s.optBoolean("usb"))button("Remove "+s.optString("id"),false,()->confirm("Remove source?",s.optString("id"),()->{try{sendOp(op("source-remove").put("id",s.getString("id")));}catch(Exception e){message(e.getMessage());}}));}JSONArray tokens=state.optJSONArray("tokens");if(tokens!=null)for(int i=0;i<tokens.length();i++){JSONObject t=tokens.optJSONObject(i);if(t==null)continue;button("Remove account "+t.optString("label",t.optString("id")),false,()->confirm("Remove GitHub account?",t.optString("id"),()->{try{sendOp(op("token-remove").put("id",t.getString("id")));}catch(Exception e){message(e.getMessage());}}));}}body=previous;}
    void savedLogs(){
        phoneRequest("/api/state",null,r->{
            state=r;renderStore();JSONArray logs=r.optJSONArray("savedLogs");
            java.util.ArrayList<String> names=new java.util.ArrayList<>();
            if(logs!=null)for(int n=0;n<logs.length();n++){JSONObject item=logs.optJSONObject(n);if(item!=null&&PhoneApi.savedLogName(item.optString("name")))names.add(item.optString("name"));}
            if(names.isEmpty()){message("No saved log archives are listed. On a supported head unit, use Store → Settings → Save logs, then try again.");return;}
            new AlertDialog.Builder(this).setTitle("Saved head-unit logs").setItems(names.toArray(new String[0]),(d,n)->downloadSavedLog(names.get(n))).setNegativeButton("Cancel",null).show();
        });
    }
    void downloadSavedLog(String name){
        if(access==null){message("Connect Phone access first.");return;}
        if(apiBusy||pendingSavedLog!=null){message("Finish the current download or save first.");return;}
        apiBusy=true;storeStatus.setText("Downloading saved log…");final PhoneApi.Access target=access;
        worker.execute(()->{try{
            byte[] data=PhoneApi.savedLog(target,phoneNetwork(),name);
            handler.post(()->{apiBusy=false;if(access!=target)return;pendingSavedLog=data;storeStatus.setText("Choose where to save the log archive.");
                try{startActivityForResult(new Intent(Intent.ACTION_CREATE_DOCUMENT).setType("application/gzip").putExtra(Intent.EXTRA_TITLE,name).addCategory(Intent.CATEGORY_OPENABLE),12);}
                catch(Exception e){pendingSavedLog=null;message(e.getMessage());}
            });
        }catch(Exception e){handler.post(()->{apiBusy=false;if(access!=target)return;storeStatus.setText("Saved log download failed");message(e.getMessage());});}});
    }
    void sourceDialog(){editDialog("GitHub source","owner/repository",false,value->{
        if(!value.matches("[A-Za-z0-9-]+/[A-Za-z0-9._-]+"))throw new IOException("Enter owner/repository.");
        phoneRequest("/api/op",op("source-probe").put("repo",value),r->{
            if(!r.optString("status").equals("ok")){message("Source probe: "+r.optString("status")+" "+r.optString("error"));return;}
            java.util.ArrayList<String> labels=new java.util.ArrayList<>(),values=new java.util.ArrayList<>();
            if(r.optBoolean("releases")){labels.add("Releases");values.add("releases");}
            if(r.optBoolean("tags")){labels.add("Tags");values.add("tags");}
            JSONArray branches=r.optJSONArray("branches");
            if(branches!=null)for(int i=0;i<branches.length();i++){String branch=branches.getString(i);labels.add(branch);values.add("branch:"+branch);}
            if(values.isEmpty()){confirm("Add source?","The updater will select its default channel.",()->{try{sendOp(op("source-add").put("type","github").put("repo",value));}catch(Exception e){message(e.getMessage());}});return;}
            new AlertDialog.Builder(this).setTitle("Follow channel").setItems(labels.toArray(new String[0]),(d,n)->{try{sendOp(op("source-add").put("type","github").put("repo",value).put("channel",values.get(n)));}catch(Exception e){message(e.getMessage());}}).show();
        });
    });}
    void catalogDialog(){editDialog("HTTPS catalog","https://…/catalog.json",false,v->{if(!v.startsWith("https://"))throw new IOException("HTTPS is required.");sendOp(op("source-add").put("type","https").put("url",v));});}
    void tokenDialog(){editDialog("GitHub access token","Token is sent only to the head unit",true,v->sendOp(op("token-add").put("token",v)));}
    interface ValueAction{void run(String value)throws Exception;}
    void editDialog(String title,String hint,boolean secret,ValueAction action){EditText e=new EditText(this);e.setSingleLine(true);e.setHint(hint);e.setImportantForAutofill(View.IMPORTANT_FOR_AUTOFILL_NO);if(secret)e.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_PASSWORD);new AlertDialog.Builder(this).setTitle(title).setView(e).setPositiveButton("Continue",(d,n)->{try{action.run(e.getText().toString().trim());}catch(Exception ex){message(ex.getMessage());}e.setText("");}).setNegativeButton("Cancel",null).show();}
    void settings(){LinearLayout p=page(3,"Settings","Appearance and connection requirements.");card(p,"Appearance");String[] modes={"System","Light","Dark"};int n=0;for(int i=0;i<modes.length;i++)if(modes[i].equals(initialTheme))n=i;Spinner theme=spinner(modes,n);theme.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener(){public void onNothingSelected(android.widget.AdapterView<?> a){}public void onItemSelected(android.widget.AdapterView<?> a,View v,int p,long id){if(!modes[p].equals(initialTheme)){saveConnection();prefs().edit().putString("theme",modes[p]).apply();recreate();}}});
        AppUpdateUi.attach(this,p);
        card(p,"Requirements");label("Android 8.0 or newer, ARM64 or x86-64. Existing root SSH access and root’s private key. A reachable private IPv4 head-unit address. Internet on the phone to download public GitHub releases. Valid HU_MGU coding and stable vehicle power.");label("This app does not root, flash firmware, restore coding or bypass SSH authentication. Root Companion creates SSH access; this app installs the Store using that access.");
        card(p,"Privacy & trust");label("The SSH key is stored in private app storage and excluded from Android backup. Passphrases and Phone access tokens stay in memory. Phone access uses the upstream local HTTP protocol: use only a trusted car hotspot, and turn it off when finished.");button("Delete imported SSH key",false,()->{if(InstallService.busy){message("Wait for the current operation.");return;}confirm("Delete SSH key?","Keep a private backup before deleting this phone’s copy.",()->{new File(getFilesDir(),"root-key").delete();keyLabel.setText("No SSH key imported.");});});button("Forget saved host fingerprints",false,()->{if(InstallService.busy){message("Wait for the current operation.");return;}confirm("Forget trusted hosts?","You will need to verify each fingerprint again.",()->getSharedPreferences("pins",0).edit().clear().apply());});
        card(p,"About this preview");label("MGU Store Installer · 0.2.4\nBased on robertnisipeanu/mgu-store\nGPL-3.0 · independent companion; no BMW affiliation.\nAndroid installer port is not yet validated on a real vehicle.");button("Open-source licenses",false,()->AppLicenses.show(this));button("Open upstream project",false,()->startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse("https://github.com/robertnisipeanu/mgu-store"))));}
    void confirm(String title,String detail,Runnable run){new AlertDialog.Builder(this).setTitle(title).setMessage(detail).setNegativeButton("Cancel",null).setPositiveButton("Continue",(d,w)->run.run()).show();}
    void message(String s){new AlertDialog.Builder(this).setTitle("MGU Store Installer").setMessage(s).setPositiveButton("OK",null).show();}
    @Override protected void onActivityResult(int request,int result,Intent data){super.onActivityResult(request,result,data);if(request==12){
            final byte[] archive=pendingSavedLog;pendingSavedLog=null;
            if(result!=RESULT_OK||data==null)return;
            if(archive==null){message("The download was interrupted. Connect again and choose the saved log.");return;}
            final Uri dest=data.getData();worker.execute(()->{try(OutputStream out=getContentResolver().openOutputStream(dest)){
                if(out==null)throw new IOException("Cannot open the selected destination.");out.write(archive);
                handler.post(()->message("Saved head-unit log downloaded."));
            }catch(Exception e){handler.post(()->message(e.getMessage()));}});return;
        }if(result!=RESULT_OK||data==null)return;try{if(request==10){if(InstallService.busy)throw new IOException("Wait for the current operation.");ByteArrayOutputStream bytes=new ByteArrayOutputStream();try(InputStream in=getContentResolver().openInputStream(data.getData())){byte[] b=new byte[4096];int n;while((n=in.read(b))!=-1){if(bytes.size()+n>65536)throw new IOException("Key file too large. Select the private key, not a ZIP backup.");bytes.write(b,0,n);}}String key=bytes.toString("UTF-8");if(!key.contains("PRIVATE KEY-----"))throw new IOException("Select an OpenSSH or PEM private key file.");try(FileOutputStream out=openFileOutput("root-key",MODE_PRIVATE)){out.write(bytes.toByteArray());}keyLabel.setText("Private SSH key imported.");}else if(request==11){try(OutputStream out=getContentResolver().openOutputStream(data.getData())){out.write(InstallService.log().getBytes(java.nio.charset.StandardCharsets.UTF_8));}message("Session log exported.");}}catch(Exception e){message(e.getMessage());}}
    @Override protected void onSaveInstanceState(Bundle b){super.onSaveInstanceState(b);b.putInt("tab",selected);saveConnection();}
    @Override protected void onResume(){super.onResume();handler.post(refresh);AppUpdater.schedule(this);if(AppUpdater.prefs(this).getBoolean("automatic",true)&&System.currentTimeMillis()-AppUpdater.prefs(this).getLong("last_check",0)>24*60*60*1000L)AppUpdateUi.check(this,false);}
    @Override protected void onPause(){super.onPause();handler.removeCallbacks(refresh);saveConnection();}
}
