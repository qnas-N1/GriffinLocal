package local.griffin;

import com.google.gson.JsonParser;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;
import net.fabricmc.loader.api.FabricLoader;
import java.net.URI;
import java.net.http.*;
import java.time.Duration;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

/** One optional request after joining a world, or an explicit check from the menu. */
final class Updates {
    static final String RELEASES="https://github.com/qnas-N1/GriffinLocal/releases/latest";
    private static final URI API=URI.create("https://api.github.com/repos/qnas-N1/GriffinLocal/releases/latest");
    private static final String VERSION=FabricLoader.getInstance().getModContainer("griffinlocal")
            .orElseThrow().getMetadata().getVersion().getFriendlyString();
    enum Status { IDLE, CHECKING, CURRENT, NEW, ERROR }
    static volatile Status status=Status.IDLE;
    private static long lastCheck;
    private static boolean started;
    private static volatile String latest="";
    private static String notified="";

    static void tick(MinecraftClient client) {
        if(!started){
            started=true;
            if(Griffin.autoUpdates)check();
        }
        if(status!=Status.NEW || notified.equals(latest) || client.currentScreen!=null)return;
        notified=latest;
        String message=Griffin.english
                ? "Griffin Local "+latest+" is available! F12 → Glass → Open GitHub"
                : "Доступна Griffin Local "+latest+"! F12 → Стекло → Открыть GitHub";
        // Client chat only. Never send a packet or open a browser automatically.
        client.inGameHud.getChatHud().addMessage(Text.literal(message));
        client.inGameHud.setOverlayMessage(Text.literal(message),false);
    }

    static boolean newer(String version,String current) {
        String[] a=version.replaceFirst("^[vV]","").split("\\.",-1),b=current.split("\\.",-1);
        if(a.length!=3 || b.length!=3) throw new IllegalArgumentException();
        int cmp=0;
        for(int i=0;i<3;i++) {
            if(!a[i].matches("[0-9]{1,8}") || !b[i].matches("[0-9]{1,8}")) throw new IllegalArgumentException();
            if(cmp==0) cmp=Integer.compare(Integer.parseInt(a[i]),Integer.parseInt(b[i]));
        }
        return cmp>0;
    }
    static void check() {
        long now=System.nanoTime();
        if(status==Status.CHECKING || lastCheck!=0 && now-lastCheck<5_000_000_000L)return;
        lastCheck=now;
        status=Status.CHECKING;
        CompletableFuture.supplyAsync(()->{
            var request=HttpRequest.newBuilder(API).timeout(Duration.ofSeconds(8))
                    .header("User-Agent","GriffinLocal/"+VERSION).GET().build();
            try(var client=HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build()){
                var result=client.send(request,HttpResponse.BodyHandlers.ofString());
                if(result.statusCode()!=200) return Status.ERROR;
                var tag=JsonParser.parseString(result.body()).getAsJsonObject().get("tag_name").getAsString();
                if(!newer(tag,VERSION))return Status.CURRENT;
                latest=tag.replaceFirst("^[vV]","");
                return Status.NEW;
            } catch(Exception e){return Status.ERROR;}
        }).orTimeout(10,TimeUnit.SECONDS).whenComplete((result,error)->status=error==null?result:Status.ERROR);
    }
}
