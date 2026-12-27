package dev.mgu.store;

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.*;
import java.util.zip.GZIPOutputStream;

/** Exercises binary downloads against a private-address HTTP fixture, never a vehicle. */
final class PhoneApiTest {
    static void run()throws Exception{
        String name="mgu-logs-0001-20261227T120000Z.txt.gz";
        if(!PhoneApi.savedLogName(name))throw new AssertionError("Valid archive name rejected");
        for(String bad:new String[]{"../"+name,name+"?token=x",name+"/x","mgu-logs-1-20261227T120000Z.txt.gz",name+"\n"})
            if(PhoneApi.savedLogName(bad))throw new AssertionError("Unsafe archive name accepted");
        ByteArrayOutputStream zipped=new ByteArrayOutputStream();
        try(GZIPOutputStream out=new GZIPOutputStream(zipped)){out.write("fixture diagnostic log\n".getBytes(StandardCharsets.UTF_8));}
        byte[] archive=zipped.toByteArray();
        if(!Arrays.equals(archive,PhoneApi.readSavedLog(new ByteArrayInputStream(archive))))throw new AssertionError("Archive changed");
        try{PhoneApi.readSavedLog(new ByteArrayInputStream("not gzip".getBytes(StandardCharsets.UTF_8)));throw new AssertionError("Non-gzip accepted");}catch(IOException expected){}
        byte[] large=new byte[PhoneApi.MAX_SAVED_LOG+1];large[0]=31;large[1]=(byte)139;
        try{PhoneApi.readSavedLog(new ByteArrayInputStream(large));throw new AssertionError("Oversize accepted");}catch(IOException expected){}
        InetAddress local=null;
        for(NetworkInterface network:Collections.list(NetworkInterface.getNetworkInterfaces()))
            for(InetAddress addr:Collections.list(network.getInetAddresses()))
                if(addr instanceof Inet4Address&&PhoneApi.privateAddress(addr.getHostAddress()))local=addr;
        if(local==null)throw new AssertionError("Private emulator interface required for HTTP fixture");
        for(int code:new int[]{200,302,401,404})testHttp(local,name,archive,code);
    }
    private static void testHttp(InetAddress local,String name,byte[] archive,int code)throws Exception{
        String token="0123456789abcdef0123456789abcdef";
        ExecutorService worker=Executors.newSingleThreadExecutor();
        try(ServerSocket server=new ServerSocket(0,1,local)){
            server.setSoTimeout(10000);
            Future<?> served=worker.submit(()->{
                try(Socket socket=server.accept()){
                    socket.setSoTimeout(10000);BufferedReader in=new BufferedReader(new InputStreamReader(socket.getInputStream(),StandardCharsets.US_ASCII));
                    String request=in.readLine();
                    if(!("GET /api/saved?name="+name+" HTTP/1.1").equals(request))throw new AssertionError("Wrong saved-log route");
                    boolean auth=false;String line;
                    while((line=in.readLine())!=null&&!line.isEmpty())if(line.equals("Authorization: Bearer "+token))auth=true;
                    if(!auth)throw new AssertionError("Missing bearer header");
                    byte[] data=code==200?archive:"{\"error\":\"no saved log\"}".getBytes(StandardCharsets.UTF_8);
                    OutputStream out=socket.getOutputStream();
                    out.write(("HTTP/1.1 "+code+" Fixture\r\nContent-Type: "+(code==200?"application/gzip":"application/json")+"\r\nContent-Length: "+data.length+"\r\nConnection: close\r\nLocation: http://127.0.0.1:1/forbidden\r\n\r\n").getBytes(StandardCharsets.US_ASCII));out.write(data);out.flush();
                }catch(IOException e){throw new RuntimeException(e);}
            });
            PhoneApi.Access access=new PhoneApi.Access("http://"+local.getHostAddress()+":"+server.getLocalPort()+"/#t="+token);
            try{
                byte[] got=PhoneApi.savedLog(access,null,name);
                if(code!=200||!Arrays.equals(got,archive))throw new AssertionError("Unexpected HTTP result");
            }catch(IOException e){
                if(code==200)throw e;
                String expected=code==302?"HTTP 302":code==401?"token expired":"no saved log";
                if(!e.getMessage().contains(expected))throw new AssertionError("Wrong error: "+e.getMessage());
            }
            served.get(10,TimeUnit.SECONDS);
        }finally{worker.shutdownNow();}
    }
}
